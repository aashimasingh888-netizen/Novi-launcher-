package com.example.data.repository

import com.example.core.backup.ThemeBackupManager
import com.example.core.launcher.PackageRepository
import com.example.data.local.AppUsageEntity
import com.example.data.local.NovaDao
import com.example.data.local.NovaPreferences
import com.example.data.local.NovaSettingsState
import com.example.data.local.toEntity
import com.example.data.local.toModel
import com.example.domain.model.CustomIconOverride
import com.example.domain.model.CustomWidgetConfig
import com.example.domain.model.DefaultWidgetFactory
import com.example.domain.model.ExperienceId
import com.example.domain.model.ExperiencePresetFactory
import com.example.domain.model.FolderData
import com.example.domain.model.HomeItemType
import com.example.domain.model.HomePlacement
import com.example.domain.model.InstalledApp
import com.example.domain.model.NovaBackupPackage
import com.example.domain.model.ThemeDnaProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class NovaRepository(
    private val dao: NovaDao,
    private val preferences: NovaPreferences,
    private val packageRepository: PackageRepository,
    private val backupManager: ThemeBackupManager
) {
    val settingsFlow: Flow<NovaSettingsState> = preferences.settingsFlow

    val profilesFlow: Flow<Map<String, ThemeDnaProfile>> = dao.observeAllProfiles().map { list ->
        val map = LinkedHashMap<String, ThemeDnaProfile>()
        for (preset in ExperiencePresetFactory.allDefaultProfiles()) {
            map[preset.experienceId] = preset
        }
        for (entity in list) {
            map[entity.experienceId] = entity.toModel()
        }
        map
    }

    val allPlacementsFlow: Flow<List<HomePlacement>> = dao.observeAllPlacements().map { list ->
        list.map { it.toModel() }
    }

    val allFoldersFlow: Flow<List<FolderData>> = dao.observeAllFolders().map { list ->
        list.map { it.toModel() }
    }

    val customIconsFlow: Flow<Map<String, CustomIconOverride>> = dao.observeCustomIcons().map { list ->
        list.associate { it.packageName to it.toModel() }
    }

    val customWidgetsFlow: Flow<List<CustomWidgetConfig>> = dao.observeCustomWidgets().map { list ->
        list.map { it.toModel() }
    }

    val enrichedAppsFlow: Flow<List<InstalledApp>> = combine(
        packageRepository.installedApps,
        dao.observeAppUsage()
    ) { installed, usageList ->
        val usageMap = usageList.associateBy { it.packageName }
        installed.map { app ->
            val u = usageMap[app.packageName]
            app.copy(
                isHidden = u?.isHidden ?: false,
                launchCount = u?.launchCount ?: 0,
                lastLaunchedAt = u?.lastLaunchedAt ?: 0L,
                category = u?.customCategory ?: app.category
            )
        }
    }

    suspend fun initializeDefaultsIfNeeded() = withContext(Dispatchers.IO) {
        val existingProfiles = dao.getAllProfilesOnce().map { it.experienceId }.toSet()
        val missingProfiles = ExperiencePresetFactory.allDefaultProfiles()
            .filter { it.experienceId !in existingProfiles }
            .map { it.toEntity() }
        if (missingProfiles.isNotEmpty()) {
            dao.upsertProfiles(missingProfiles)
        }

        val existingWidgets = dao.getAllCustomWidgetsOnce().map { it.id }.toSet()
        val seedWidgets = ExperienceId.entries.flatMap { DefaultWidgetFactory.builtInWidgetsFor(it) }
            .filter { it.id !in existingWidgets }
            .map { it.toEntity() }
        if (seedWidgets.isNotEmpty()) {
            dao.upsertCustomWidgets(seedWidgets)
        }
    }

    suspend fun ensureLayoutSeededForExperience(experienceId: String, apps: List<InstalledApp>) =
        withContext(Dispatchers.IO) {
            if (apps.isEmpty()) return@withContext
            val existingCount = dao.countPlacementsForExperience(experienceId)
            if (existingCount > 0) return@withContext

            val expEnum = runCatching { ExperienceId.valueOf(experienceId) }.getOrDefault(ExperienceId.NOTHING_OS)
            val defaultWidgets = DefaultWidgetFactory.builtInWidgetsFor(expEnum)
            val placements = ArrayList<HomePlacement>()

            // Primary signature widget on page 0
            defaultWidgets.firstOrNull()?.let { primary ->
                placements.add(
                    HomePlacement(
                        id = "pl_${experienceId}_w0",
                        experienceId = experienceId,
                        pageIndex = 0,
                        orderIndex = 0,
                        itemType = HomeItemType.BUILTIN_WIDGET.name,
                        customWidgetId = primary.id,
                        spanX = primary.spanX,
                        spanY = primary.spanY,
                        isInDock = false
                    )
                )
            }

            // Secondary widget on page 1
            defaultWidgets.getOrNull(1)?.let { secondary ->
                placements.add(
                    HomePlacement(
                        id = "pl_${experienceId}_w1",
                        experienceId = experienceId,
                        pageIndex = 1,
                        orderIndex = 0,
                        itemType = HomeItemType.BUILTIN_WIDGET.name,
                        customWidgetId = secondary.id,
                        spanX = secondary.spanX,
                        spanY = secondary.spanY,
                        isInDock = false
                    )
                )
            }

            // Pick real installed apps for dock (prefer phone, messages, browser, camera, settings)
            val dockPriorityKeywords = listOf("dialer", "phone", "messaging", "mms", "chrome", "browser", "camera", "settings", "contacts")
            val dockApps = ArrayList<InstalledApp>()
            for (kw in dockPriorityKeywords) {
                val match = apps.firstOrNull { app ->
                    (app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw)) &&
                        dockApps.none { it.packageName == app.packageName }
                }
                if (match != null && dockApps.size < 4) {
                    dockApps.add(match)
                }
            }
            for (app in apps) {
                if (dockApps.size >= 4) break
                if (dockApps.none { it.packageName == app.packageName }) {
                    dockApps.add(app)
                }
            }

            dockApps.forEachIndexed { idx, app ->
                placements.add(
                    HomePlacement(
                        id = "pl_${experienceId}_dock_$idx",
                        experienceId = experienceId,
                        pageIndex = 0,
                        orderIndex = idx,
                        itemType = HomeItemType.APP.name,
                        packageName = app.packageName,
                        isInDock = true
                    )
                )
            }

            // Remaining real apps for page 0 grid & a starter folder
            val remaining = apps.filter { app -> dockApps.none { it.packageName == app.packageName } }
            val page0Apps = remaining.take(7)
            page0Apps.forEachIndexed { idx, app ->
                placements.add(
                    HomePlacement(
                        id = "pl_${experienceId}_app_$idx",
                        experienceId = experienceId,
                        pageIndex = 0,
                        orderIndex = idx + 1,
                        itemType = HomeItemType.APP.name,
                        packageName = app.packageName,
                        isInDock = false
                    )
                )
            }

            val folderApps = remaining.drop(7).take(4)
            if (folderApps.size >= 2) {
                val folderId = "folder_${experienceId}_essentials"
                val profile = ExperiencePresetFactory.defaultProfileFor(expEnum)
                dao.upsertFolder(
                    FolderData(
                        id = folderId,
                        experienceId = experienceId,
                        title = "Essentials",
                        accentColorHex = profile.accentColorHex,
                        packages = folderApps.map { it.packageName }
                    ).toEntity()
                )
                placements.add(
                    HomePlacement(
                        id = "pl_${experienceId}_folder_0",
                        experienceId = experienceId,
                        pageIndex = 0,
                        orderIndex = page0Apps.size + 1,
                        itemType = HomeItemType.FOLDER.name,
                        folderId = folderId,
                        isInDock = false
                    )
                )
            }

            // Page 1 apps
            val page1Apps = remaining.drop(11).take(8)
            page1Apps.forEachIndexed { idx, app ->
                placements.add(
                    HomePlacement(
                        id = "pl_${experienceId}_p1_app_$idx",
                        experienceId = experienceId,
                        pageIndex = 1,
                        orderIndex = idx + 1,
                        itemType = HomeItemType.APP.name,
                        packageName = app.packageName,
                        isInDock = false
                    )
                )
            }

            dao.upsertPlacements(placements.map { it.toEntity() })
        }

    suspend fun setActiveExperience(experienceId: String) {
        preferences.setActiveExperience(experienceId)
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        preferences.setOnboardingCompleted(completed)
    }

    suspend fun updatePerformanceSetting(
        highRefresh: Boolean? = null,
        reduceBlur: Boolean? = null,
        warmCache: Boolean? = null,
        haptics: Boolean? = null
    ) {
        highRefresh?.let { preferences.setHighRefreshRateHint(it) }
        reduceBlur?.let { preferences.setReduceMotionBlur(it) }
        warmCache?.let { preferences.setKeepIconCacheWarm(it) }
        haptics?.let { preferences.setHapticFeedbackEnabled(it) }
    }

    suspend fun saveProfile(profile: ThemeDnaProfile) {
        dao.upsertProfile(profile.toEntity())
    }

    suspend fun resetProfileToPreset(experienceId: String) {
        val enumVal = runCatching { ExperienceId.valueOf(experienceId) }.getOrDefault(ExperienceId.NOTHING_OS)
        dao.upsertProfile(ExperiencePresetFactory.defaultProfileFor(enumVal).toEntity())
    }

    suspend fun recordAppLaunch(packageName: String) {
        val current = dao.getAppUsageOnce(packageName) ?: AppUsageEntity(packageName = packageName)
        dao.upsertAppUsage(
            current.copy(
                launchCount = current.launchCount + 1,
                lastLaunchedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setAppHidden(packageName: String, hidden: Boolean) {
        val current = dao.getAppUsageOnce(packageName) ?: AppUsageEntity(packageName = packageName)
        dao.upsertAppUsage(current.copy(isHidden = hidden))
    }

    suspend fun setAppCustomCategory(packageName: String, category: String?) {
        val current = dao.getAppUsageOnce(packageName) ?: AppUsageEntity(packageName = packageName)
        dao.upsertAppUsage(current.copy(customCategory = category?.takeIf { it.isNotBlank() }))
    }

    suspend fun addPlacement(placement: HomePlacement) {
        dao.upsertPlacement(placement.toEntity())
    }

    suspend fun updatePlacementsOrder(placements: List<HomePlacement>) {
        dao.upsertPlacements(placements.map { it.toEntity() })
    }

    suspend fun removePlacement(id: String) {
        dao.deletePlacement(id)
    }

    suspend fun removeUninstalledPackage(packageName: String) {
        dao.deletePlacementsByPackage(packageName)
        val folders = dao.getAllFoldersOnce()
        folders.forEach { folder ->
            val model = folder.toModel()
            if (packageName in model.packages) {
                dao.upsertFolder(model.copy(packages = model.packages - packageName).toEntity())
            }
        }
    }

    suspend fun saveFolder(folder: FolderData) {
        dao.upsertFolder(folder.toEntity())
    }

    suspend fun deleteFolder(folderId: String, placementId: String?) {
        dao.deleteFolder(folderId)
        placementId?.let { dao.deletePlacement(it) }
    }

    suspend fun createFolderOnHome(
        experienceId: String,
        pageIndex: Int,
        title: String,
        packages: List<String>,
        accentColorHex: Long,
        orderIndex: Int
    ) {
        val folderId = "folder_${UUID.randomUUID()}"
        dao.upsertFolder(
            FolderData(
                id = folderId,
                experienceId = experienceId,
                title = title.ifBlank { "Folder" },
                accentColorHex = accentColorHex,
                packages = packages.distinct()
            ).toEntity()
        )
        dao.upsertPlacement(
            HomePlacement(
                id = "pl_${UUID.randomUUID()}",
                experienceId = experienceId,
                pageIndex = pageIndex,
                orderIndex = orderIndex,
                itemType = HomeItemType.FOLDER.name,
                folderId = folderId,
                isInDock = false
            ).toEntity()
        )
    }

    suspend fun saveCustomIcon(override: CustomIconOverride) {
        dao.upsertCustomIcon(override.toEntity())
    }

    suspend fun restoreOriginalIcon(packageName: String) {
        dao.deleteCustomIcon(packageName)
    }

    suspend fun restoreAllOriginalIcons() {
        dao.clearAllCustomIcons()
    }

    suspend fun saveCustomWidget(widget: CustomWidgetConfig) {
        dao.upsertCustomWidget(widget.toEntity())
    }

    suspend fun duplicateCustomWidget(widget: CustomWidgetConfig): CustomWidgetConfig {
        val copy = widget.copy(
            id = "widget_${UUID.randomUUID()}",
            title = "${widget.title} Copy"
        )
        dao.upsertCustomWidget(copy.toEntity())
        return copy
    }

    suspend fun deleteCustomWidget(widgetId: String) {
        dao.deleteCustomWidget(widgetId)
        val all = dao.getAllPlacementsOnce()
        all.filter { it.customWidgetId == widgetId }.forEach { dao.deletePlacement(it.id) }
    }

    suspend fun exportPrivateBackup(activeExperienceId: String): Result<String> = withContext(Dispatchers.IO) {
        val pkg = NovaBackupPackage(
            schemaVersion = 1,
            exportedAtEpochMs = System.currentTimeMillis(),
            activeExperienceId = activeExperienceId,
            profiles = dao.getAllProfilesOnce().map { it.toModel() },
            placements = dao.getAllPlacementsOnce().map { it.toModel() },
            folders = dao.getAllFoldersOnce().map { it.toModel() },
            customIcons = dao.getAllCustomIconsOnce().map { it.toModel() },
            customWidgets = dao.getAllCustomWidgetsOnce().map { it.toModel() }
        )
        backupManager.serialize(pkg)
    }

    suspend fun importPrivateBackup(rawJson: String): Result<NovaBackupPackage> = withContext(Dispatchers.IO) {
        val parsedResult = backupManager.parseAndValidate(rawJson)
        parsedResult.onSuccess { pkg ->
            dao.upsertProfiles(pkg.profiles.map { it.toEntity() })
            if (pkg.customWidgets.isNotEmpty()) {
                dao.upsertCustomWidgets(pkg.customWidgets.map { it.toEntity() })
            }
            if (pkg.customIcons.isNotEmpty()) {
                dao.upsertCustomIcons(pkg.customIcons.map { it.toEntity() })
            }
            if (pkg.folders.isNotEmpty()) {
                dao.upsertFolders(pkg.folders.map { it.toEntity() })
            }
            if (pkg.placements.isNotEmpty()) {
                val touchedExperiences = pkg.placements.map { it.experienceId }.toSet()
                touchedExperiences.forEach { dao.deletePlacementsForExperience(it) }
                dao.upsertPlacements(pkg.placements.map { it.toEntity() })
            }
            preferences.setActiveExperience(pkg.activeExperienceId)
        }
        parsedResult
    }
}
