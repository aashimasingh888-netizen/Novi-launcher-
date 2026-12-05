package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.launcher.PackageRepository
import com.example.core.widget.NativeWidgetHostManager
import com.example.domain.model.CustomIconOverride
import com.example.domain.model.CustomWidgetConfig
import com.example.domain.model.DockStyle
import com.example.domain.model.FolderData
import com.example.domain.model.GestureAction
import com.example.domain.model.HomeItemType
import com.example.domain.model.HomePlacement
import com.example.domain.model.InstalledApp
import com.example.domain.model.SearchBarStyle
import com.example.domain.model.ThemeDnaProfile
import com.example.ui.components.AppContextActionSheet
import com.example.ui.components.CreateFolderDialog
import com.example.ui.components.NativeAndroidWidgetCard
import com.example.ui.components.NovaAppIconTile
import com.example.ui.components.NovaCustomWidgetCard
import com.example.ui.components.NovaFolderExpandedDialog
import com.example.ui.components.NovaFolderTile
import com.example.ui.components.NovaWallpaperBackground
import com.example.ui.components.WidgetOptionsBottomSheet
import com.example.ui.theme.fontFamilyFor
import com.example.viewmodel.NovaUiState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    uiState: NovaUiState,
    packageRepository: PackageRepository,
    widgetHostManager: NativeWidgetHostManager,
    onLaunchApp: (InstalledApp) -> Unit,
    onLaunchShortcut: (String, String) -> Unit,
    onGetShortcuts: (String) -> List<com.example.domain.model.AppShortcutItem>,
    onPinToHome: (String, Int, Boolean) -> Unit,
    onRemovePlacement: (HomePlacement) -> Unit,
    onMovePlacementOrder: (HomePlacement, Int) -> Unit,
    onMovePlacementToPage: (HomePlacement, Int) -> Unit,
    onResizeWidget: (HomePlacement, Int, Int) -> Unit,
    onCreateFolder: (String, List<String>, Int) -> Unit,
    onUpdateFolder: (FolderData) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onToggleHideApp: (String, Boolean) -> Unit,
    onSetDefaultHome: () -> Unit,
    onOpenExperiences: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWidgetStudio: (String?) -> Unit,
    onOpenIconStudio: (String?) -> Unit,
    onOpenWallpapers: () -> Unit,
    onCycleNextExperience: () -> Unit
) {
    val profile = uiState.activeProfile
    val appsMap = remember(uiState.installedApps) { uiState.installedApps.associateBy { it.packageName } }
    val widgetsMap = remember(uiState.customWidgets) { uiState.customWidgets.associateBy { it.id } }

    var drawerVisible by remember { mutableStateOf(false) }
    var quickCustomizeBarVisible by remember { mutableStateOf(false) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var contextMenuTarget by remember { mutableStateOf<Pair<InstalledApp, HomePlacement?>?>(null) }
    var widgetMenuTarget by remember { mutableStateOf<HomePlacement?>(null) }
    var dismissDefaultBanner by remember { mutableStateOf(false) }

    val pageCount = profile.homePageCount.coerceIn(1, 5)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val parallaxFraction = if (pageCount > 1) {
        (pagerState.currentPage + pagerState.currentPageOffsetFraction) / (pageCount - 1).toFloat()
    } else 0f

    val dockItems = remember(uiState.placements, profile.dockColumns) {
        uiState.placements.filter { it.isInDock }.take(profile.dockColumns)
    }

    fun triggerGesture(actionName: String) {
        when (runCatching { GestureAction.valueOf(actionName) }.getOrDefault(GestureAction.NONE)) {
            GestureAction.OPEN_APP_DRAWER -> drawerVisible = true
            GestureAction.EXPAND_NOTIFICATIONS -> packageRepository.expandNotificationPanel()
            GestureAction.OPEN_SEARCH -> drawerVisible = true
            GestureAction.OPEN_EXPERIENCES -> onOpenExperiences()
            GestureAction.OPEN_SETTINGS -> onOpenSettings()
            GestureAction.OPEN_WIDGET_STUDIO -> onOpenWidgetStudio(null)
            GestureAction.OPEN_ICON_STUDIO -> onOpenIconStudio(null)
            GestureAction.NEXT_EXPERIENCE -> onCycleNextExperience()
            GestureAction.NONE -> Unit
        }
    }

    val fontFamily = fontFamilyFor(profile.fontStyle)
    val accent = Color(profile.accentColorHex)
    val textColor = Color(profile.textColorHex)
    val cardColor = Color(profile.cardColorHex)
    val searchStyle = runCatching { SearchBarStyle.valueOf(profile.searchBarStyle) }.getOrDefault(SearchBarStyle.PILL_BOTTOM)
    val dockStyle = runCatching { DockStyle.valueOf(profile.dockStyle) }.getOrDefault(DockStyle.FLOATING_GLASS)

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(profile.gestureDoubleTap) {
                detectTapGestures(
                    onDoubleTap = { triggerGesture(profile.gestureDoubleTap) },
                    onLongPress = { quickCustomizeBarVisible = !quickCustomizeBarVisible }
                )
            }
            .pointerInput(profile.gestureSwipeUp, profile.gestureSwipeDown) {
                detectVerticalDragGestures(
                    onDragStart = { verticalDragAccum = 0f },
                    onVerticalDrag = { _, dragAmount -> verticalDragAccum += dragAmount },
                    onDragEnd = {
                        if (verticalDragAccum < -90f) {
                            triggerGesture(profile.gestureSwipeUp)
                        } else if (verticalDragAccum > 90f) {
                            triggerGesture(profile.gestureSwipeDown)
                        }
                        verticalDragAccum = 0f
                    }
                )
            }
            .pointerInput(profile.gesturePinch) {
                detectTransformGestures { _, _, zoom, _ ->
                    if (zoom < 0.85f) {
                        triggerGesture(profile.gesturePinch)
                    }
                }
            }
            .testTag("home_screen_root")
    ) {
        // Experience-driven live wallpaper with horizontal page parallax
        NovaWallpaperBackground(
            profile = profile,
            parallaxOffsetFraction = parallaxFraction
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Subtle Default Home Prompt Pill (only shown if Nova isn't default yet)
            if (!uiState.isDefaultHome && !dismissDefaultBanner) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardColor.copy(alpha = 0.84f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .clickable(onClick = onSetDefaultHome)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("set_default_home_banner")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Tap to set Nova as Default Home Launcher",
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textColor
                        )
                    }
                    Text(
                        text = "Dismiss",
                        fontSize = 10.sp,
                        color = textColor.copy(alpha = 0.65f),
                        modifier = Modifier
                            .clickable { dismissDefaultBanner = true }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Optional Top Search Bar
            if (searchStyle == SearchBarStyle.PILL_TOP || searchStyle == SearchBarStyle.DOT_MATRIX_BAR) {
                NovaSearchBar(
                    profile = profile,
                    onSearchClick = { drawerVisible = true },
                    onExperienceClick = onOpenExperiences,
                    onSettingsClick = onOpenSettings,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Multi-Page Home Canvas
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIdx ->
                val pageItems = remember(uiState.placements, pageIdx) {
                    uiState.placements.filter { !it.isInDock && it.pageIndex == pageIdx }
                }
                val pageWidgets = remember(pageItems) {
                    pageItems.filter {
                        it.itemType == HomeItemType.BUILTIN_WIDGET.name || it.itemType == HomeItemType.NATIVE_WIDGET.name
                    }
                }
                val pageTiles = remember(pageItems) {
                    pageItems.filter {
                        it.itemType == HomeItemType.APP.name || it.itemType == HomeItemType.FOLDER.name
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Widgets Section on Page
                    pageWidgets.forEach { placement ->
                        item(key = placement.id) {
                            if (placement.itemType == HomeItemType.BUILTIN_WIDGET.name) {
                                val widgetCfg = widgetsMap[placement.customWidgetId]
                                if (widgetCfg != null) {
                                    NovaCustomWidgetCard(
                                        widget = widgetCfg.copy(spanY = placement.spanY),
                                        onClick = { widgetMenuTarget = placement },
                                        modifier = Modifier.testTag("home_widget_${placement.id}")
                                    )
                                }
                            } else if (placement.itemType == HomeItemType.NATIVE_WIDGET.name) {
                                Box(modifier = Modifier.clickable { widgetMenuTarget = placement }) {
                                    NativeAndroidWidgetCard(
                                        appWidgetId = placement.appWidgetId,
                                        spanY = placement.spanY,
                                        cornerRadiusDp = profile.widgetCornerRadiusDp,
                                        widgetHostManager = widgetHostManager
                                    )
                                }
                            }
                        }
                    }

                    // App & Folder Grid Section on Page
                    val cols = profile.gridColumns.coerceIn(3, 6)
                    val rows = pageTiles.chunked(cols)
                    rows.forEachIndexed { rowIdx, rowItems ->
                        item(key = "page_${pageIdx}_row_$rowIdx") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = (profile.iconSpacingDp / 4).dp)
                            ) {
                                for (col in 0 until cols) {
                                    val pl = rowItems.getOrNull(col)
                                    Box(
                                        contentAlignment = Alignment.TopCenter,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (pl != null) {
                                            when (pl.itemType) {
                                                HomeItemType.APP.name -> {
                                                    val app = appsMap[pl.packageName]
                                                    if (app != null) {
                                                        NovaAppIconTile(
                                                            app = app,
                                                            profile = profile,
                                                            customOverride = uiState.customIcons[app.packageName],
                                                            packageRepository = packageRepository,
                                                            onClick = { onLaunchApp(app) },
                                                            onLongClick = { contextMenuTarget = app to pl }
                                                        )
                                                    }
                                                }

                                                HomeItemType.FOLDER.name -> {
                                                    val folder = uiState.folders[pl.folderId]
                                                    if (folder != null) {
                                                        NovaFolderTile(
                                                            folder = folder,
                                                            appsMap = appsMap,
                                                            profile = profile,
                                                            onClick = { openFolderId = folder.id },
                                                            onLongClick = { openFolderId = folder.id }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Page Indicator Dots + Quick Experiences Switch Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(cardColor.copy(alpha = 0.55f))
                        .clickable { quickCustomizeBarVisible = !quickCustomizeBarVisible }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    repeat(pageCount) { idx ->
                        Box(
                            modifier = Modifier
                                .size(if (pagerState.currentPage == idx) 16.dp else 6.dp, 6.dp)
                                .clip(CircleShape)
                                .background(if (pagerState.currentPage == idx) accent else textColor.copy(alpha = 0.38f))
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = profile.displayName.uppercase(),
                        fontFamily = fontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = textColor.copy(alpha = 0.85f)
                    )
                }
            }

            // Bottom Search Bar (Pixel / One UI / iOS / AMOLED)
            if (searchStyle == SearchBarStyle.PILL_BOTTOM || searchStyle == SearchBarStyle.GLASS_FLOATING) {
                NovaSearchBar(
                    profile = profile,
                    onSearchClick = { drawerVisible = true },
                    onExperienceClick = onOpenExperiences,
                    onSettingsClick = onOpenSettings,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Customizable Dock
            if (profile.showDock && dockStyle != DockStyle.HIDDEN) {
                NovaDockBar(
                    profile = profile,
                    dockStyle = dockStyle,
                    dockItems = dockItems,
                    appsMap = appsMap,
                    customIcons = uiState.customIcons,
                    packageRepository = packageRepository,
                    onLaunchApp = onLaunchApp,
                    onLongPressApp = { app, pl -> contextMenuTarget = app to pl },
                    onOpenDrawer = { drawerVisible = true },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            } else {
                // Minimal Drawer Trigger Pill when Dock is hidden
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(cardColor.copy(alpha = 0.72f))
                            .clickable { drawerVisible = true }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("home_open_drawer_pill")
                    ) {
                        Icon(Icons.Default.Apps, contentDescription = "All Apps", tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Apps", fontFamily = fontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textColor)
                    }
                }
            }
        }

        // Long-Press Quick Home Customization Dock
        AnimatedVisibility(
            visible = quickCustomizeBarVisible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF10141F).copy(alpha = 0.96f),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Nova Home Editor", fontFamily = fontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            "Done",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier
                                .clickable { quickCustomizeBarVisible = false }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        EditorShortcutChip(Icons.Default.AutoAwesome, "Experiences", accent) {
                            quickCustomizeBarVisible = false; onOpenExperiences()
                        }
                        EditorShortcutChip(Icons.Default.Widgets, "Widgets", accent) {
                            quickCustomizeBarVisible = false; onOpenWidgetStudio(null)
                        }
                        EditorShortcutChip(Icons.Default.Brush, "Icons", accent) {
                            quickCustomizeBarVisible = false; onOpenIconStudio(null)
                        }
                        EditorShortcutChip(Icons.Default.CreateNewFolder, "Folder", accent) {
                            quickCustomizeBarVisible = false; showCreateFolderDialog = true
                        }
                        EditorShortcutChip(Icons.Default.Wallpaper, "Wallpapers", accent) {
                            quickCustomizeBarVisible = false; onOpenWallpapers()
                        }
                        EditorShortcutChip(Icons.Default.Settings, "Settings", accent) {
                            quickCustomizeBarVisible = false; onOpenSettings()
                        }
                    }
                }
            }
        }

        // Full-Screen App Drawer Overlay
        AnimatedVisibility(
            visible = drawerVisible,
            enter = fadeIn() + slideInVertically { it / 4 },
            exit = fadeOut() + slideOutVertically { it / 4 }
        ) {
            AppDrawerOverlay(
                profile = profile,
                installedApps = uiState.installedApps,
                customIcons = uiState.customIcons,
                packageRepository = packageRepository,
                onClose = { drawerVisible = false },
                onLaunchApp = onLaunchApp,
                onLongPressApp = { app -> contextMenuTarget = app to null },
                onOpenExperiences = { drawerVisible = false; onOpenExperiences() },
                onOpenSettings = { drawerVisible = false; onOpenSettings() }
            )
        }
    }

    // Expanded Folder Modal
    val activeFolder = openFolderId?.let { uiState.folders[it] }
    if (activeFolder != null) {
        NovaFolderExpandedDialog(
            folder = activeFolder,
            allApps = uiState.installedApps,
            profile = profile,
            customIcons = uiState.customIcons,
            packageRepository = packageRepository,
            onDismiss = { openFolderId = null },
            onLaunchApp = onLaunchApp,
            onUpdateFolder = onUpdateFolder,
            onDeleteFolder = onDeleteFolder
        )
    }

    // Create Folder Dialog
    if (showCreateFolderDialog) {
        CreateFolderDialog(
            allApps = uiState.installedApps.filter { !it.isHidden },
            accent = accent,
            onDismiss = { showCreateFolderDialog = false },
            onCreate = { title, pkgs ->
                onCreateFolder(title, pkgs, pagerState.currentPage)
                showCreateFolderDialog = false
            }
        )
    }

    // App Long-Press Context Sheet
    contextMenuTarget?.let { (app, placement) ->
        val shortcuts = remember(app.packageName) { onGetShortcuts(app.packageName) }
        AppContextActionSheet(
            app = app,
            shortcuts = shortcuts,
            placement = placement,
            totalPages = pageCount,
            onDismiss = { contextMenuTarget = null },
            onLaunchShortcut = { id -> onLaunchShortcut(app.packageName, id) },
            onPinToHome = { onPinToHome(app.packageName, pagerState.currentPage, false) },
            onPinToDock = { onPinToHome(app.packageName, 0, true) },
            onRemovePlacement = placement?.let { pl -> { onRemovePlacement(pl) } },
            onMoveOrder = placement?.let { pl -> { delta -> onMovePlacementOrder(pl, delta) } },
            onMoveToNextPage = placement?.let { pl ->
                { onMovePlacementToPage(pl, (pl.pageIndex + 1) % pageCount) }
            },
            onCustomizeIcon = { onOpenIconStudio(app.packageName) },
            onToggleHidden = { onToggleHideApp(app.packageName, app.isHidden) },
            onOpenAppInfo = { packageRepository.openAppInfo(app.packageName) },
            onUninstall = { packageRepository.requestUninstallApp(app.packageName) }
        )
    }

    // Widget Options Sheet
    widgetMenuTarget?.let { pl ->
        val isCustom = pl.itemType == HomeItemType.BUILTIN_WIDGET.name
        WidgetOptionsBottomSheet(
            placement = pl,
            isCustomWidget = isCustom,
            totalPages = pageCount,
            onDismiss = { widgetMenuTarget = null },
            onResize = { sx, sy -> onResizeWidget(pl, sx, sy) },
            onEditInStudio = if (isCustom) ({ onOpenWidgetStudio(pl.customWidgetId) }) else null,
            onMoveOrder = { delta -> onMovePlacementOrder(pl, delta) },
            onMoveToNextPage = { onMovePlacementToPage(pl, (pl.pageIndex + 1) % pageCount) },
            onRemove = { onRemovePlacement(pl) }
        )
    }
}

@Composable
private fun NovaSearchBar(
    profile: ThemeDnaProfile,
    onSearchClick: () -> Unit,
    onExperienceClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = fontFamilyFor(profile.fontStyle)
    val accent = Color(profile.accentColorHex)
    val cardColor = Color(profile.cardColorHex)
    val textColor = Color(profile.textColorHex)
    val shape = when (runCatching { SearchBarStyle.valueOf(profile.searchBarStyle) }.getOrNull()) {
        SearchBarStyle.DOT_MATRIX_BAR -> RoundedCornerShape(12.dp)
        else -> RoundedCornerShape(28.dp)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(cardColor.copy(alpha = profile.surfaceBlurAlpha))
            .border(1.dp, textColor.copy(alpha = 0.14f), shape)
            .clickable(onClick = onSearchClick)
            .padding(horizontal = 14.dp)
            .testTag("home_search_bar")
    ) {
        Icon(Icons.Default.Search, contentDescription = "Search", tint = accent, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = "Search apps…",
            fontFamily = fontFamily,
            fontSize = 13.sp,
            color = textColor.copy(alpha = 0.65f),
            modifier = Modifier.weight(1f)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f))
                .clickable(onClick = onExperienceClick)
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .testTag("home_quick_experiences_button")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "Experiences", tint = accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("OS", fontFamily = fontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
            }
        }
        Spacer(Modifier.width(6.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable(onClick = onSettingsClick)
                .testTag("home_quick_settings_button")
        ) {
            Icon(Icons.Default.Settings, contentDescription = "Nova Dashboard", tint = textColor.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun NovaDockBar(
    profile: ThemeDnaProfile,
    dockStyle: DockStyle,
    dockItems: List<HomePlacement>,
    appsMap: Map<String, InstalledApp>,
    customIcons: Map<String, CustomIconOverride>,
    packageRepository: PackageRepository,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp, HomePlacement) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(profile.accentColorHex)
    val cardColor = Color(profile.cardColorHex)
    val textColor = Color(profile.textColorHex)

    val dockShape = when (dockStyle) {
        DockStyle.TACTICAL_BAR -> RoundedCornerShape(14.dp)
        else -> RoundedCornerShape(28.dp)
    }
    val dockBg = when (dockStyle) {
        DockStyle.MINIMAL_TRANSPARENT -> Color.Transparent
        DockStyle.PILL_SOLID -> cardColor.copy(alpha = 0.94f)
        DockStyle.TACTICAL_BAR -> cardColor.copy(alpha = 0.88f)
        else -> cardColor.copy(alpha = profile.surfaceBlurAlpha.coerceIn(0.45f, 0.88f))
    }
    val dockBorder = when (dockStyle) {
        DockStyle.MINIMAL_TRANSPARENT -> Color.Transparent
        DockStyle.TACTICAL_BAR -> accent.copy(alpha = 0.48f)
        else -> textColor.copy(alpha = 0.14f)
    }

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(dockBg)
            .border(1.dp, dockBorder, dockShape)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("home_dock_bar")
    ) {
        dockItems.forEach { pl ->
            val app = appsMap[pl.packageName]
            if (app != null) {
                NovaAppIconTile(
                    app = app,
                    profile = profile,
                    customOverride = customIcons[app.packageName],
                    packageRepository = packageRepository,
                    showLabel = false,
                    sizeDp = (profile.iconSizeDp - 2).coerceIn(44, 58).dp,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onLongPressApp(app, pl) }
                )
            }
        }
        // Dedicated App Drawer launcher trigger inside dock
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f))
                .border(1.dp, accent.copy(alpha = 0.45f), CircleShape)
                .clickable(onClick = onOpenDrawer)
                .testTag("dock_app_drawer_button")
        ) {
            Icon(Icons.Default.Apps, contentDescription = "Open App Drawer", tint = accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun EditorShortcutChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f))
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Medium)
    }
}
