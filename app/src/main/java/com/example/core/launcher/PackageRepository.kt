package com.example.core.launcher

import android.app.ActivityOptions
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.pm.ShortcutInfo
import android.content.res.XmlResourceParser
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.example.domain.model.AppShortcutItem
import com.example.domain.model.IconPackInfo
import com.example.domain.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class PackageRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val launcherApps: LauncherApps? =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _installedIconPacks = MutableStateFlow<List<IconPackInfo>>(emptyList())
    val installedIconPacks: StateFlow<List<IconPackInfo>> = _installedIconPacks.asStateFlow()

    private val _removedPackages = MutableStateFlow<String?>(null)
    val removedPackages: StateFlow<String?> = _removedPackages.asStateFlow()

    private val iconPackCache = ConcurrentHashMap<String, Map<String, String>>()
    private var receiverRegistered = false

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            val pkg = intent.data?.schemeSpecificPart
            if (action == Intent.ACTION_PACKAGE_REMOVED &&
                !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false) &&
                pkg != null
            ) {
                _removedPackages.value = pkg
            }
            refreshSync()
        }
    }

    fun registerPackageReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(packageChangeReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(packageChangeReceiver, filter)
        }
        receiverRegistered = true
    }

    suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        refreshSync()
    }

    private fun refreshSync() {
        val seenPackages = HashSet<String>()
        val result = ArrayList<InstalledApp>()
        val ownPackage = context.packageName

        val launcherActivities = runCatching {
            launcherApps?.getActivityList(null, Process.myUserHandle())
        }.getOrNull()

        if (!launcherActivities.isNullOrEmpty()) {
            for (info in launcherActivities) {
                val pkg = info.applicationInfo.packageName
                if (pkg == ownPackage || !seenPackages.add(pkg)) continue
                val label = info.label?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                val icon = runCatching { info.getBadgedIcon(0) }.getOrNull()
                val isSystem = (info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                result.add(
                    InstalledApp(
                        packageName = pkg,
                        activityName = info.componentName.className,
                        label = label,
                        icon = icon,
                        category = resolveCategory(info.applicationInfo, pkg, label),
                        isSystemApp = isSystem
                    )
                )
            }
        } else {
            val mainIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = packageManager.queryIntentActivities(mainIntent, 0)
            for (ri in resolveInfos) {
                val pkg = ri.activityInfo?.packageName ?: continue
                if (pkg == ownPackage || !seenPackages.add(pkg)) continue
                val label = ri.loadLabel(packageManager)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                val icon = runCatching { ri.loadIcon(packageManager) }.getOrNull()
                val appInfo = ri.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                result.add(
                    InstalledApp(
                        packageName = pkg,
                        activityName = ri.activityInfo.name,
                        label = label,
                        icon = icon,
                        category = resolveCategory(appInfo, pkg, label),
                        isSystemApp = isSystem
                    )
                )
            }
        }

        _installedApps.value = result.sortedBy { it.label.lowercase() }
        _installedIconPacks.value = discoverIconPacks()
    }

    private fun resolveCategory(appInfo: ApplicationInfo, pkg: String, label: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return "Games"
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_IMAGE -> return "Media"
                ApplicationInfo.CATEGORY_SOCIAL -> return "Social"
                ApplicationInfo.CATEGORY_NEWS -> return "Reading"
                ApplicationInfo.CATEGORY_MAPS -> return "Navigation"
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return "Productivity"
            }
        }
        val lower = "$pkg $label".lowercase()
        return when {
            lower.contains("dialer") || lower.contains("phone") || lower.contains("message") ||
                lower.contains("mail") || lower.contains("chat") || lower.contains("contacts") -> "Communication"
            lower.contains("camera") || lower.contains("gallery") || lower.contains("photo") ||
                lower.contains("music") || lower.contains("youtube") || lower.contains("video") -> "Media"
            lower.contains("chrome") || lower.contains("browser") || lower.contains("maps") ||
                lower.contains("calendar") || lower.contains("docs") || lower.contains("notes") -> "Productivity"
            lower.contains("game") || lower.contains("play.games") -> "Games"
            lower.contains("settings") || lower.contains("clock") || lower.contains("calc") ||
                lower.contains("files") || lower.contains("store") || lower.contains("vending") -> "Utilities"
            else -> "Apps"
        }
    }

    fun launchApp(packageName: String, activityName: String? = null): Boolean {
        return try {
            val anim = ActivityOptions.makeCustomAnimation(
                context,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            ).toBundle()

            if (launcherApps != null && !activityName.isNullOrBlank()) {
                val component = ComponentName(packageName, activityName)
                launcherApps.startMainActivity(component, Process.myUserHandle(), null, anim)
                return true
            }
            val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            context.startActivity(intent, anim)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getAppShortcuts(packageName: String): List<AppShortcutItem> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1 || launcherApps == null) return emptyList()
        return try {
            if (!launcherApps.hasShortcutHostPermission()) return emptyList()
            val query = LauncherApps.ShortcutQuery().apply {
                setPackage(packageName)
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                )
            }
            val list: List<ShortcutInfo> = launcherApps.getShortcuts(query, Process.myUserHandle()).orEmpty()
            list.take(5).map { info ->
                AppShortcutItem(
                    id = info.id,
                    packageName = info.`package`,
                    label = (info.shortLabel ?: info.longLabel ?: info.id).toString()
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun launchShortcut(packageName: String, shortcutId: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1 || launcherApps == null) return false
        return try {
            launcherApps.startShortcut(packageName, shortcutId, null, null, Process.myUserHandle())
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun requestUninstallApp(packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun isDefaultHomeLauncher(): Boolean {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolved = packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName == context.packageName
    }

    fun buildDefaultHomeIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }

    fun expandNotificationPanel(): Boolean {
        return try {
            val service = context.getSystemService("statusbar") ?: return false
            val clazz = Class.forName("android.app.StatusBarManager")
            val method = clazz.getMethod("expandNotificationsPanel")
            method.invoke(service)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun copyPickedImageToInternal(uri: Uri, folderName: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, folderName).apply { mkdirs() }
            val outFile = File(dir, "img_${UUID.randomUUID()}.png")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return@runCatching null
            Uri.fromFile(outFile).toString()
        }.getOrNull()
    }

    private fun discoverIconPacks(): List<IconPackInfo> {
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME",
            "com.gau.go.launcherex.theme"
        )
        val packs = LinkedHashMap<String, IconPackInfo>()
        for (action in actions) {
            val resolved = runCatching {
                packageManager.queryIntentActivities(Intent(action), 0)
            }.getOrDefault(emptyList())
            for (ri in resolved) {
                val pkg = ri.activityInfo?.packageName ?: continue
                if (pkg == context.packageName) continue
                if (!packs.containsKey(pkg)) {
                    val label = ri.loadLabel(packageManager)?.toString() ?: pkg
                    packs[pkg] = IconPackInfo(packageName = pkg, label = label)
                }
            }
        }
        return packs.values.sortedBy { it.label.lowercase() }
    }

    fun loadIconFromPack(iconPackPackage: String?, targetPackage: String, targetActivity: String): Drawable? {
        if (iconPackPackage.isNullOrBlank()) return null
        return runCatching {
            val packRes = packageManager.getResourcesForApplication(iconPackPackage)
            val mapping = iconPackCache.getOrPut(iconPackPackage) {
                parseAppFilterMap(packRes, iconPackPackage)
            }
            val exactKey = "ComponentInfo{$targetPackage/$targetActivity}"
            val drawableName = mapping[exactKey] ?: mapping[targetPackage] ?: return null
            val resId = packRes.getIdentifier(drawableName, "drawable", iconPackPackage)
            if (resId != 0) packRes.getDrawable(resId, null) else null
        }.getOrNull()
    }

    private fun parseAppFilterMap(packRes: android.content.res.Resources, packPkg: String): Map<String, String> {
        val map = HashMap<String, String>()
        val xmlId = packRes.getIdentifier("appfilter", "xml", packPkg)
        if (xmlId == 0) return map
        val parser: XmlResourceParser = packRes.getXml(xmlId)
        try {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "item") {
                    val comp = parser.getAttributeValue(null, "component")
                    val drawable = parser.getAttributeValue(null, "drawable")
                    if (!comp.isNullOrBlank() && !drawable.isNullOrBlank()) {
                        map[comp] = drawable
                        val pkgMatch = comp.substringAfter("ComponentInfo{", "").substringBefore("/")
                        if (pkgMatch.isNotBlank() && !map.containsKey(pkgMatch)) {
                            map[pkgMatch] = drawable
                        }
                    }
                }
                event = parser.next()
            }
        } finally {
            parser.close()
        }
        return map
    }
}
