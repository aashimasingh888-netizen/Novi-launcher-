package com.example.viewmodel

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NovaLauncherApp
import com.example.core.widget.NativeWidgetProviderItem
import com.example.data.local.NovaSettingsState
import com.example.domain.model.AppShortcutItem
import com.example.domain.model.CustomIconOverride
import com.example.domain.model.CustomWidgetConfig
import com.example.domain.model.ExperienceId
import com.example.domain.model.ExperiencePresetFactory
import com.example.domain.model.FolderData
import com.example.domain.model.HomeItemType
import com.example.domain.model.HomePlacement
import com.example.domain.model.IconPackInfo
import com.example.domain.model.InstalledApp
import com.example.domain.model.ThemeDnaProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class NovaUiState(
    val settings: NovaSettingsState = NovaSettingsState(),
    val activeProfile: ThemeDnaProfile = ExperiencePresetFactory.defaultProfileFor(ExperienceId.NOTHING_OS),
    val allProfiles: Map<String, ThemeDnaProfile> = ExperiencePresetFactory.allDefaultProfiles().associateBy { it.experienceId },
    val installedApps: List<InstalledApp> = emptyList(),
    val iconPacks: List<IconPackInfo> = emptyList(),
    val placements: List<HomePlacement> = emptyList(),
    val allPlacements: List<HomePlacement> = emptyList(),
    val folders: Map<String, FolderData> = emptyMap(),
    val customIcons: Map<String, CustomIconOverride> = emptyMap(),
    val customWidgets: List<CustomWidgetConfig> = emptyList(),
    val isDefaultHome: Boolean = false,
    val isLoadingApps: Boolean = true,
    val statusMessage: String? = null
)

class NovaViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NovaLauncherApp
    val repository = app.repository
    val packageRepository = app.packageRepository
    val widgetHostManager = app.widgetHostManager

    private val _isDefaultHome = MutableStateFlow(packageRepository.isDefaultHomeLauncher())
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _isLoadingApps = MutableStateFlow(true)
    private val _nativeWidgetProviders = MutableStateFlow<List<NativeWidgetProviderItem>>(emptyList())
    val nativeWidgetProviders: StateFlow<List<NativeWidgetProviderItem>> = _nativeWidgetProviders.asStateFlow()

    val uiState: StateFlow<NovaUiState> = combine(
        repository.settingsFlow,
        repository.profilesFlow,
        repository.enrichedAppsFlow,
        repository.allPlacementsFlow,
        repository.allFoldersFlow,
        repository.customIconsFlow,
        repository.customWidgetsFlow,
        packageRepository.installedIconPacks,
        _isDefaultHome,
        _isLoadingApps,
        _statusMessage
    ) { arr ->
        val settings = arr[0] as NovaSettingsState
        @Suppress("UNCHECKED_CAST")
        val profiles = arr[1] as Map<String, ThemeDnaProfile>
        @Suppress("UNCHECKED_CAST")
        val apps = arr[2] as List<InstalledApp>
        @Suppress("UNCHECKED_CAST")
        val allPlacements = arr[3] as List<HomePlacement>
        @Suppress("UNCHECKED_CAST")
        val allFolders = arr[4] as List<FolderData>
        @Suppress("UNCHECKED_CAST")
        val customIcons = arr[5] as Map<String, CustomIconOverride>
        @Suppress("UNCHECKED_CAST")
        val customWidgets = arr[6] as List<CustomWidgetConfig>
        @Suppress("UNCHECKED_CAST")
        val iconPacks = arr[7] as List<IconPackInfo>
        val isDefaultHome = arr[8] as Boolean
        val isLoading = arr[9] as Boolean
        val statusMsg = arr[10] as String?

        val activeId = settings.activeExperienceId
        val activeProfile = profiles[activeId]
            ?: ExperiencePresetFactory.defaultProfileFor(ExperienceId.NOTHING_OS)

        NovaUiState(
            settings = settings,
            activeProfile = activeProfile,
            allProfiles = profiles,
            installedApps = apps,
            iconPacks = iconPacks,
            placements = allPlacements
                .filter { it.experienceId == activeId }
                .sortedWith(compareBy<HomePlacement> { it.isInDock }.thenBy { it.pageIndex }.thenBy { it.orderIndex }),
            allPlacements = allPlacements,
            folders = allFolders.associateBy { it.id },
            customIcons = customIcons,
            customWidgets = customWidgets,
            isDefaultHome = isDefaultHome,
            isLoadingApps = isLoading,
            statusMessage = statusMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NovaUiState()
    )

    init {
        viewModelScope.launch {
            repository.initializeDefaultsIfNeeded()
            packageRepository.refreshInstalledApps()
            _isLoadingApps.value = false
            _nativeWidgetProviders.value = widgetHostManager.getInstalledWidgetProviders()
        }

        // Seed layout whenever user switches to an experience that has not been populated yet
        viewModelScope.launch {
            combine(repository.settingsFlow, packageRepository.installedApps) { settings, apps ->
                settings.activeExperienceId to apps
            }.collectLatest { (expId, apps) ->
                if (apps.isNotEmpty()) {
                    repository.ensureLayoutSeededForExperience(expId, apps)
                }
            }
        }

        // Clean up placements when an app is uninstalled from Android
        viewModelScope.launch {
            packageRepository.removedPackages.collectLatest { pkg ->
                if (!pkg.isNullOrBlank()) {
                    repository.removeUninstalledPackage(pkg)
                }
            }
        }
    }

    fun refreshDefaultHomeStatus() {
        _isDefaultHome.value = packageRepository.isDefaultHomeLauncher()
    }

    fun refreshAppsAndWidgets() {
        viewModelScope.launch {
            packageRepository.refreshInstalledApps()
            _nativeWidgetProviders.value = widgetHostManager.getInstalledWidgetProviders()
            showStatus("App index & widget registry refreshed")
        }
    }

    fun showStatus(message: String) {
        _statusMessage.value = message
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun switchExperience(experienceId: String) {
        viewModelScope.launch {
            repository.ensureLayoutSeededForExperience(experienceId, uiState.value.installedApps)
            repository.setActiveExperience(experienceId)
            val title = uiState.value.allProfiles[experienceId]?.displayName ?: experienceId
            showStatus("Switched to $title")
        }
    }

    fun cycleNextExperience() {
        val entries = ExperienceId.entries
        val currentIdx = entries.indexOfFirst { it.name == uiState.value.settings.activeExperienceId }.coerceAtLeast(0)
        val next = entries[(currentIdx + 1) % entries.size]
        switchExperience(next.name)
    }

    fun updateActiveProfile(transform: (ThemeDnaProfile) -> ThemeDnaProfile) {
        val updated = transform(uiState.value.activeProfile)
        viewModelScope.launch {
            repository.saveProfile(updated)
        }
    }

    fun updateProfile(profile: ThemeDnaProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    fun resetActiveProfile() {
        val id = uiState.value.activeProfile.experienceId
        viewModelScope.launch {
            repository.resetProfileToPreset(id)
            showStatus("Theme DNA reset to factory preset")
        }
    }

    fun launchApp(app: InstalledApp) {
        val ok = packageRepository.launchApp(app.packageName, app.activityName)
        if (ok) {
            viewModelScope.launch { repository.recordAppLaunch(app.packageName) }
        } else {
            showStatus("Unable to launch ${app.label}")
        }
    }

    fun getAppShortcuts(packageName: String): List<AppShortcutItem> =
        packageRepository.getAppShortcuts(packageName)

    fun launchShortcut(packageName: String, shortcutId: String) {
        if (!packageRepository.launchShortcut(packageName, shortcutId)) {
            showStatus("Shortcut requires Nova to be set as Default Home")
        }
    }

    fun toggleHideApp(packageName: String, currentlyHidden: Boolean) {
        viewModelScope.launch {
            repository.setAppHidden(packageName, !currentlyHidden)
            showStatus(if (!currentlyHidden) "App hidden from drawer" else "App restored to drawer")
        }
    }

    fun pinAppToHome(packageName: String, pageIndex: Int = 0, toDock: Boolean = false) {
        viewModelScope.launch {
            val activeId = uiState.value.settings.activeExperienceId
            val current = uiState.value.placements.filter { it.isInDock == toDock && (toDock || it.pageIndex == pageIndex) }
            if (current.any { it.packageName == packageName }) {
                showStatus(if (toDock) "Already in Dock" else "Already on this page")
                return@launch
            }
            if (toDock && current.size >= uiState.value.activeProfile.dockColumns) {
                showStatus("Dock is full (${uiState.value.activeProfile.dockColumns} slots)")
                return@launch
            }
            val placement = HomePlacement(
                id = "pl_${UUID.randomUUID()}",
                experienceId = activeId,
                pageIndex = if (toDock) 0 else pageIndex,
                orderIndex = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1,
                itemType = HomeItemType.APP.name,
                packageName = packageName,
                isInDock = toDock
            )
            repository.addPlacement(placement)
            showStatus(if (toDock) "Added to Dock" else "Pinned to Home Screen")
        }
    }

    fun removePlacement(placement: HomePlacement) {
        viewModelScope.launch {
            if (placement.itemType == HomeItemType.NATIVE_WIDGET.name && placement.appWidgetId >= 0) {
                widgetHostManager.deleteWidgetId(placement.appWidgetId)
            }
            repository.removePlacement(placement.id)
            showStatus("Removed from Home Screen")
        }
    }

    fun movePlacementOrder(placement: HomePlacement, delta: Int) {
        viewModelScope.launch {
            val siblings = uiState.value.placements
                .filter { it.isInDock == placement.isInDock && it.pageIndex == placement.pageIndex }
                .sortedBy { it.orderIndex }
                .toMutableList()
            val idx = siblings.indexOfFirst { it.id == placement.id }
            val targetIdx = (idx + delta).coerceIn(0, siblings.lastIndex)
            if (idx < 0 || idx == targetIdx) return@launch
            val item = siblings.removeAt(idx)
            siblings.add(targetIdx, item)
            val reindexed = siblings.mapIndexed { index, p -> p.copy(orderIndex = index) }
            repository.updatePlacementsOrder(reindexed)
        }
    }

    fun movePlacementToPage(placement: HomePlacement, targetPage: Int) {
        viewModelScope.launch {
            val maxPage = (uiState.value.activeProfile.homePageCount - 1).coerceAtLeast(0)
            val safePage = targetPage.coerceIn(0, maxPage)
            val pageCount = uiState.value.placements.count { !it.isInDock && it.pageIndex == safePage }
            repository.addPlacement(placement.copy(pageIndex = safePage, isInDock = false, orderIndex = pageCount))
            showStatus("Moved to Page ${safePage + 1}")
        }
    }

    fun resizeWidgetPlacement(placement: HomePlacement, spanX: Int, spanY: Int) {
        viewModelScope.launch {
            repository.addPlacement(
                placement.copy(
                    spanX = spanX.coerceIn(2, 4),
                    spanY = spanY.coerceIn(1, 4)
                )
            )
        }
    }

    fun createFolder(title: String, packages: List<String>, pageIndex: Int = 0) {
        viewModelScope.launch {
            val activeId = uiState.value.settings.activeExperienceId
            val order = uiState.value.placements.count { !it.isInDock && it.pageIndex == pageIndex }
            repository.createFolderOnHome(
                experienceId = activeId,
                pageIndex = pageIndex,
                title = title,
                packages = packages,
                accentColorHex = uiState.value.activeProfile.accentColorHex,
                orderIndex = order
            )
            showStatus("Folder \"$title\" created")
        }
    }

    fun updateFolder(folder: FolderData) {
        viewModelScope.launch {
            repository.saveFolder(folder)
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            val placement = uiState.value.placements.firstOrNull { it.folderId == folderId }
            repository.deleteFolder(folderId, placement?.id)
            showStatus("Folder removed")
        }
    }

    fun saveCustomWidgetAndPin(widget: CustomWidgetConfig, pinToHome: Boolean, pageIndex: Int = 0) {
        viewModelScope.launch {
            repository.saveCustomWidget(widget)
            if (pinToHome) {
                val activeId = uiState.value.settings.activeExperienceId
                val exists = uiState.value.placements.any { it.customWidgetId == widget.id }
                if (!exists) {
                    val order = uiState.value.placements.count { !it.isInDock && it.pageIndex == pageIndex }
                    repository.addPlacement(
                        HomePlacement(
                            id = "pl_${UUID.randomUUID()}",
                            experienceId = activeId,
                            pageIndex = pageIndex,
                            orderIndex = order,
                            itemType = HomeItemType.BUILTIN_WIDGET.name,
                            customWidgetId = widget.id,
                            spanX = widget.spanX,
                            spanY = widget.spanY,
                            isInDock = false
                        )
                    )
                }
            }
            showStatus(if (pinToHome) "Widget saved & added to Home" else "Widget saved to Studio")
        }
    }

    fun duplicateCustomWidget(widget: CustomWidgetConfig) {
        viewModelScope.launch {
            repository.duplicateCustomWidget(widget)
            showStatus("Duplicated \"${widget.title}\"")
        }
    }

    fun deleteCustomWidget(widgetId: String) {
        viewModelScope.launch {
            repository.deleteCustomWidget(widgetId)
            showStatus("Widget deleted")
        }
    }

    fun addNativeWidgetPlacement(appWidgetId: Int, pageIndex: Int = 0) {
        viewModelScope.launch {
            val activeId = uiState.value.settings.activeExperienceId
            val order = uiState.value.placements.count { !it.isInDock && it.pageIndex == pageIndex }
            repository.addPlacement(
                HomePlacement(
                    id = "pl_native_${UUID.randomUUID()}",
                    experienceId = activeId,
                    pageIndex = pageIndex,
                    orderIndex = order,
                    itemType = HomeItemType.NATIVE_WIDGET.name,
                    appWidgetId = appWidgetId,
                    spanX = 4,
                    spanY = 2,
                    isInDock = false
                )
            )
            showStatus("Native Android widget added to Home")
        }
    }

    fun tryBindNativeWidget(provider: ComponentName): Pair<Int, Boolean> {
        val id = widgetHostManager.allocateWidgetId()
        val bound = widgetHostManager.tryBindWidget(id, provider)
        return id to bound
    }

    fun saveCustomIcon(override: CustomIconOverride) {
        viewModelScope.launch {
            repository.saveCustomIcon(override)
            showStatus("Custom icon saved")
        }
    }

    fun importCustomIconImage(uri: Uri, onCopied: (String) -> Unit) {
        viewModelScope.launch {
            val localUri = packageRepository.copyPickedImageToInternal(uri, "custom_icons")
            if (localUri != null) {
                onCopied(localUri)
            } else {
                showStatus("Could not import image")
            }
        }
    }

    fun importCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            val localUri = packageRepository.copyPickedImageToInternal(uri, "wallpapers")
            if (localUri != null) {
                updateActiveProfile {
                    it.copy(
                        wallpaperType = com.example.domain.model.WallpaperType.USER_PHOTO.name,
                        customWallpaperUri = localUri
                    )
                }
                showStatus("Custom wallpaper applied to ${uiState.value.activeProfile.displayName}")
            } else {
                showStatus("Could not import wallpaper")
            }
        }
    }

    fun restoreOriginalIcon(packageName: String) {
        viewModelScope.launch {
            repository.restoreOriginalIcon(packageName)
            showStatus("Restored original app icon")
        }
    }

    fun restoreAllIcons() {
        viewModelScope.launch {
            repository.restoreAllOriginalIcons()
            showStatus("All custom icons restored to defaults")
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingCompleted(true)
        }
    }

    fun updatePerformance(
        highRefresh: Boolean? = null,
        reduceBlur: Boolean? = null,
        warmCache: Boolean? = null,
        haptics: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.updatePerformanceSetting(highRefresh, reduceBlur, warmCache, haptics)
        }
    }

    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            repository.exportPrivateBackup(uiState.value.settings.activeExperienceId)
                .onSuccess { json ->
                    onReady(json)
                    showStatus("Backup package generated")
                }
                .onFailure {
                    showStatus("Backup export failed: ${it.message}")
                }
        }
    }

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            repository.importPrivateBackup(rawJson)
                .onSuccess { pkg ->
                    showStatus("Restored ${pkg.profiles.size} experiences & ${pkg.customWidgets.size} widgets")
                }
                .onFailure {
                    showStatus("Import rejected: ${it.message}")
                }
        }
    }
}
