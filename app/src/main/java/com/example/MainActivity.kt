package com.example

import android.appwidget.AppWidgetManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.ExperienceId
import com.example.domain.model.ExperiencePresetFactory
import com.example.ui.screens.ExperiencesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IconStudioScreen
import com.example.ui.screens.LiveThemePreviewScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsDashboardScreen
import com.example.ui.screens.WallpapersScreen
import com.example.ui.screens.WidgetStudioScreen
import com.example.ui.theme.NovaLauncherTheme
import com.example.viewmodel.NovaViewModel

private object NovaRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val EXPERIENCES = "experiences"
    const val PREVIEW = "preview/{experienceId}"
    const val SETTINGS = "settings?section={section}"
    const val WALLPAPERS = "wallpapers"
    const val ICON_STUDIO = "icon_studio?pkg={pkg}"
    const val WIDGET_STUDIO = "widget_studio?widgetId={widgetId}"

    fun preview(experienceId: String) = "preview/$experienceId"
    fun settings(section: String? = null) = if (section != null) "settings?section=$section" else "settings"
    fun iconStudio(pkg: String? = null) = if (pkg != null) "icon_studio?pkg=$pkg" else "icon_studio"
    fun widgetStudio(widgetId: String? = null) = if (widgetId != null) "widget_studio?widgetId=$widgetId" else "widget_studio"
}

class MainActivity : ComponentActivity() {

    private val viewModel: NovaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NovaLauncherRoot(
                viewModel = viewModel,
                activity = this
            )
        }
    }

    override fun onStart() {
        super.onStart()
        (application as NovaLauncherApp).widgetHostManager.startListening()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDefaultHomeStatus()
    }

    override fun onStop() {
        super.onStop()
        (application as NovaLauncherApp).widgetHostManager.stopListening()
    }
}

@Composable
private fun NovaLauncherRoot(
    viewModel: NovaViewModel,
    activity: ComponentActivity
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val nativeProviders by viewModel.nativeWidgetProviders.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingBindWidgetId by remember { mutableIntStateOf(-1) }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    // Default Home Selection Launcher
    val defaultHomeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDefaultHomeStatus()
    }

    // Native Android AppWidget Bind Permission Launcher
    val bindWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val widgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingBindWidgetId)
            ?: pendingBindWidgetId
        if (result.resultCode == android.app.Activity.RESULT_OK && widgetId >= 0) {
            viewModel.addNativeWidgetPlacement(widgetId)
        } else if (widgetId >= 0) {
            viewModel.widgetHostManager.deleteWidgetId(widgetId)
            viewModel.showStatus("Widget binding cancelled")
        }
        pendingBindWidgetId = -1
    }

    // SAF Private Backup Export Launcher
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        if (uri != null && !json.isNullOrBlank()) {
            runCatching {
                activity.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                viewModel.showStatus("Nova theme package exported")
            }.onFailure {
                viewModel.showStatus("Could not write backup file")
            }
        }
        pendingExportJson = null
    }

    // SAF Private Backup Import Launcher
    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                activity.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.onSuccess { content ->
                if (content != null) viewModel.importBackupJson(content)
            }.onFailure {
                viewModel.showStatus("Could not read backup file")
            }
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatus()
        }
    }

    val startDestination = remember(uiState.settings.onboardingCompleted) {
        if (uiState.settings.onboardingCompleted) NovaRoutes.HOME else NovaRoutes.ONBOARDING
    }

    NovaLauncherTheme(
        darkTheme = uiState.activeProfile.isDarkMode,
        accentColor = Color(uiState.activeProfile.accentColorHex)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable(NovaRoutes.ONBOARDING) {
                    OnboardingScreen(
                        activeProfile = uiState.activeProfile,
                        isDefaultHome = uiState.isDefaultHome,
                        onSelectExperience = { viewModel.switchExperience(it) },
                        onUpdateProfile = { viewModel.updateActiveProfile(it) },
                        onRequestDefaultHome = {
                            defaultHomeLauncher.launch(viewModel.packageRepository.buildDefaultHomeIntent())
                        },
                        onFinish = {
                            viewModel.completeOnboarding()
                            navController.navigate(NovaRoutes.HOME) {
                                popUpTo(NovaRoutes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(NovaRoutes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        packageRepository = viewModel.packageRepository,
                        widgetHostManager = viewModel.widgetHostManager,
                        onLaunchApp = { viewModel.launchApp(it) },
                        onLaunchShortcut = { pkg, id -> viewModel.launchShortcut(pkg, id) },
                        onGetShortcuts = { pkg -> viewModel.getAppShortcuts(pkg) },
                        onPinToHome = { pkg, page, dock -> viewModel.pinAppToHome(pkg, page, dock) },
                        onRemovePlacement = { viewModel.removePlacement(it) },
                        onMovePlacementOrder = { pl, delta -> viewModel.movePlacementOrder(pl, delta) },
                        onMovePlacementToPage = { pl, page -> viewModel.movePlacementToPage(pl, page) },
                        onResizeWidget = { pl, sx, sy -> viewModel.resizeWidgetPlacement(pl, sx, sy) },
                        onCreateFolder = { title, pkgs, page -> viewModel.createFolder(title, pkgs, page) },
                        onUpdateFolder = { viewModel.updateFolder(it) },
                        onDeleteFolder = { viewModel.deleteFolder(it) },
                        onToggleHideApp = { pkg, hidden -> viewModel.toggleHideApp(pkg, hidden) },
                        onSetDefaultHome = {
                            defaultHomeLauncher.launch(viewModel.packageRepository.buildDefaultHomeIntent())
                        },
                        onOpenExperiences = { navController.navigate(NovaRoutes.EXPERIENCES) },
                        onOpenSettings = { navController.navigate(NovaRoutes.settings()) },
                        onOpenWidgetStudio = { widgetId -> navController.navigate(NovaRoutes.widgetStudio(widgetId)) },
                        onOpenIconStudio = { pkg -> navController.navigate(NovaRoutes.iconStudio(pkg)) },
                        onOpenWallpapers = { navController.navigate(NovaRoutes.WALLPAPERS) },
                        onCycleNextExperience = { viewModel.cycleNextExperience() }
                    )
                }

                composable(NovaRoutes.EXPERIENCES) {
                    ExperiencesScreen(
                        activeExperienceId = uiState.settings.activeExperienceId,
                        profiles = uiState.allProfiles,
                        onBack = { navController.popBackStack() },
                        onPreviewExperience = { expId -> navController.navigate(NovaRoutes.preview(expId)) },
                        onApplyExperience = { expId ->
                            viewModel.switchExperience(expId)
                            navController.popBackStack(NovaRoutes.HOME, inclusive = false)
                        },
                        onCustomizeDna = { expId ->
                            viewModel.switchExperience(expId)
                            navController.navigate(NovaRoutes.settings("DNA"))
                        }
                    )
                }

                composable(
                    route = NovaRoutes.PREVIEW,
                    arguments = listOf(navArgument("experienceId") { type = NavType.StringType })
                ) { entry ->
                    val expId = entry.arguments?.getString("experienceId") ?: ExperienceId.NOTHING_OS.name
                    val profile = uiState.allProfiles[expId]
                        ?: ExperiencePresetFactory.defaultProfileFor(
                            runCatching { ExperienceId.valueOf(expId) }.getOrDefault(ExperienceId.NOTHING_OS)
                        )
                    LiveThemePreviewScreen(
                        baseProfile = profile,
                        installedApps = uiState.installedApps,
                        customIcons = uiState.customIcons,
                        packageRepository = viewModel.packageRepository,
                        onBack = { navController.popBackStack() },
                        onApplyProfile = { updated ->
                            viewModel.updateProfile(updated)
                            viewModel.switchExperience(updated.experienceId)
                            navController.popBackStack(NovaRoutes.HOME, inclusive = false)
                        }
                    )
                }

                composable(
                    route = NovaRoutes.SETTINGS,
                    arguments = listOf(navArgument("section") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { entry ->
                    val section = entry.arguments?.getString("section")
                    SettingsDashboardScreen(
                        uiState = uiState,
                        initialExpandedSection = section,
                        onBack = { navController.popBackStack() },
                        onOpenExperiences = { navController.navigate(NovaRoutes.EXPERIENCES) },
                        onOpenWallpapers = { navController.navigate(NovaRoutes.WALLPAPERS) },
                        onOpenIconStudio = { navController.navigate(NovaRoutes.iconStudio()) },
                        onOpenWidgetStudio = { navController.navigate(NovaRoutes.widgetStudio()) },
                        onSetDefaultHome = {
                            defaultHomeLauncher.launch(viewModel.packageRepository.buildDefaultHomeIntent())
                        },
                        onUpdateProfile = { viewModel.updateActiveProfile(it) },
                        onResetProfile = { viewModel.resetActiveProfile() },
                        onUpdatePerformance = { hr, blur, cache, haptics ->
                            viewModel.updatePerformance(hr, blur, cache, haptics)
                        },
                        onRefreshApps = { viewModel.refreshAppsAndWidgets() },
                        onExportBackup = {
                            viewModel.exportBackupJson { json ->
                                pendingExportJson = json
                                exportBackupLauncher.launch("nova_theme_backup.json")
                            }
                        },
                        onImportBackup = {
                            importBackupLauncher.launch(arrayOf("application/json", "text/plain"))
                        },
                        onReplayOnboarding = {
                            navController.navigate(NovaRoutes.ONBOARDING)
                        }
                    )
                }

                composable(NovaRoutes.WALLPAPERS) {
                    WallpapersScreen(
                        profile = uiState.activeProfile,
                        onBack = { navController.popBackStack() },
                        onUpdateProfile = { viewModel.updateActiveProfile(it) },
                        onImportCustomWallpaper = { uri -> viewModel.importCustomWallpaper(uri) }
                    )
                }

                composable(
                    route = NovaRoutes.ICON_STUDIO,
                    arguments = listOf(navArgument("pkg") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { entry ->
                    val pkg = entry.arguments?.getString("pkg")
                    IconStudioScreen(
                        initialPackageName = pkg,
                        profile = uiState.activeProfile,
                        installedApps = uiState.installedApps,
                        customIcons = uiState.customIcons,
                        iconPacks = uiState.iconPacks,
                        packageRepository = viewModel.packageRepository,
                        onBack = { navController.popBackStack() },
                        onUpdateProfile = { viewModel.updateActiveProfile(it) },
                        onSaveCustomIcon = { viewModel.saveCustomIcon(it) },
                        onImportImage = { uri, cb -> viewModel.importCustomIconImage(uri, cb) },
                        onRestoreIcon = { viewModel.restoreOriginalIcon(it) },
                        onRestoreAllIcons = { viewModel.restoreAllIcons() }
                    )
                }

                composable(
                    route = NovaRoutes.WIDGET_STUDIO,
                    arguments = listOf(navArgument("widgetId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { entry ->
                    val widgetId = entry.arguments?.getString("widgetId")
                    WidgetStudioScreen(
                        initialWidgetId = widgetId,
                        activeProfile = uiState.activeProfile,
                        savedWidgets = uiState.customWidgets,
                        nativeProviders = nativeProviders,
                        onBack = { navController.popBackStack() },
                        onSaveAndPinWidget = { widget, pin ->
                            viewModel.saveCustomWidgetAndPin(widget, pin)
                            if (pin) navController.popBackStack(NovaRoutes.HOME, inclusive = false)
                        },
                        onDuplicateWidget = { viewModel.duplicateCustomWidget(it) },
                        onDeleteWidget = { viewModel.deleteCustomWidget(it) },
                        onPickPhoto = { uri, cb -> viewModel.importCustomIconImage(uri, cb) },
                        onRequestAddNativeWidget = { provider ->
                            val (widgetAllocId, bound) = viewModel.tryBindNativeWidget(provider.providerInfo.provider)
                            if (bound) {
                                viewModel.addNativeWidgetPlacement(widgetAllocId)
                                navController.popBackStack(NovaRoutes.HOME, inclusive = false)
                            } else {
                                pendingBindWidgetId = widgetAllocId
                                bindWidgetLauncher.launch(
                                    viewModel.widgetHostManager.buildBindPermissionIntent(
                                        widgetAllocId,
                                        provider.providerInfo.provider
                                    )
                                )
                            }
                        }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            )
        }
    }
}
