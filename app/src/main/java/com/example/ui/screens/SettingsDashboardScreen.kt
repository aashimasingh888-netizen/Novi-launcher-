package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AnimationSpeed
import com.example.domain.model.DockStyle
import com.example.domain.model.DrawerLayoutMode
import com.example.domain.model.FolderStyle
import com.example.domain.model.FontStyleId
import com.example.domain.model.GestureAction
import com.example.domain.model.SearchBarStyle
import com.example.domain.model.ThemeDnaProfile
import com.example.viewmodel.NovaUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDashboardScreen(
    uiState: NovaUiState,
    initialExpandedSection: String? = null,
    onBack: () -> Unit,
    onOpenExperiences: () -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenIconStudio: () -> Unit,
    onOpenWidgetStudio: () -> Unit,
    onSetDefaultHome: () -> Unit,
    onUpdateProfile: ((ThemeDnaProfile) -> ThemeDnaProfile) -> Unit,
    onResetProfile: () -> Unit,
    onUpdatePerformance: (highRefresh: Boolean?, reduceBlur: Boolean?, warmCache: Boolean?, haptics: Boolean?) -> Unit,
    onRefreshApps: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onReplayOnboarding: () -> Unit
) {
    val profile = uiState.activeProfile
    var expandedSection by remember(initialExpandedSection) { mutableStateOf<String?>(initialExpandedSection ?: "DNA") }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Nova Dashboard", fontWeight = FontWeight.Bold)
                        Text(
                            "Editing ${profile.displayName} Theme DNA",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            // Default Home Status Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onSetDefaultHome)
                        .testTag("settings_default_home_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isDefaultHome) "Nova is Your Default Home Launcher" else "Set Nova as Default Home Launcher",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (uiState.isDefaultHome) "Pressing Home opens Nova natively" else "Tap to open Android's Default Home selection",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }

            // 1. Experiences, 3. Wallpapers, 4. Icon Studio, 5. Widget Studio Direct Launchers
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StudioGridTile(Icons.Default.AutoAwesome, "1. Experiences", "11 OS themes", onOpenExperiences, Modifier.weight(1f).testTag("dash_experiences"))
                    StudioGridTile(Icons.Default.Wallpaper, "3. Wallpapers", "Gallery & photo", onOpenWallpapers, Modifier.weight(1f).testTag("dash_wallpapers"))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StudioGridTile(Icons.Default.Brush, "4. Icon Studio", "Packs & creator", onOpenIconStudio, Modifier.weight(1f).testTag("dash_icon_studio"))
                    StudioGridTile(Icons.Default.Widgets, "5. Widget Studio", "Custom & native", onOpenWidgetStudio, Modifier.weight(1f).testTag("dash_widget_studio"))
                }
            }

            // 2. Theme DNA Engine
            item {
                ExpandableDashboardCard(
                    title = "2. Theme DNA Engine",
                    subtitle = "Accent, dark/light mode, typography, blur & widget corners",
                    icon = Icons.Default.Tune,
                    expanded = expandedSection == "DNA",
                    onToggle = { expandedSection = if (expandedSection == "DNA") null else "DNA" }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Dark Mode for ${profile.displayName}")
                            Switch(
                                checked = profile.isDarkMode,
                                onCheckedChange = { dark ->
                                    onUpdateProfile {
                                        if (dark) it.copy(isDarkMode = true, surfaceColorHex = 0xFF0E1118, cardColorHex = 0xFF1A1F2C, textColorHex = 0xFFF5F7FC)
                                        else it.copy(isDarkMode = false, surfaceColorHex = 0xFFF5F5F7, cardColorHex = 0xFFFFFFFF, textColorHex = 0xFF141821)
                                    }
                                }
                            )
                        }

                        Text("Accent Color", style = MaterialTheme.typography.labelLarge)
                        ColorSwatchRow(selectedHex = profile.accentColorHex) { hex ->
                            if (hex != 0L) onUpdateProfile { it.copy(accentColorHex = hex) }
                        }

                        Text("Typography Engine", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(FontStyleId.entries) { font ->
                                FilterChip(
                                    selected = profile.fontStyle == font.name,
                                    onClick = { onUpdateProfile { it.copy(fontStyle = font.name) } },
                                    label = { Text(font.label) }
                                )
                            }
                        }

                        Text("Surface Frosted Opacity: ${(profile.surfaceBlurAlpha * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.surfaceBlurAlpha,
                            onValueChange = { v -> onUpdateProfile { it.copy(surfaceBlurAlpha = v) } },
                            valueRange = 0.35f..0.98f
                        )

                        Text("Widget Corner Radius: ${profile.widgetCornerRadiusDp} dp", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.widgetCornerRadiusDp.toFloat(),
                            onValueChange = { v -> onUpdateProfile { it.copy(widgetCornerRadiusDp = v.toInt()) } },
                            valueRange = 4f..34f
                        )

                        OutlinedButton(onClick = onResetProfile, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reset ${profile.displayName} to Factory DNA")
                        }
                    }
                }
            }

            // 6. Home Screen Customization
            item {
                ExpandableDashboardCard(
                    title = "6. Home Screen",
                    subtitle = "${profile.gridColumns}×${profile.gridRows} grid • ${profile.homePageCount} pages • Dock & Search",
                    icon = Icons.Default.GridView,
                    expanded = expandedSection == "HOME",
                    onToggle = { expandedSection = if (expandedSection == "HOME") null else "HOME" }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Grid Columns: ${profile.gridColumns}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.gridColumns.toFloat(),
                            onValueChange = { v -> onUpdateProfile { it.copy(gridColumns = v.toInt()) } },
                            valueRange = 3f..6f,
                            steps = 2
                        )

                        Text("Grid Rows: ${profile.gridRows}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.gridRows.toFloat(),
                            onValueChange = { v -> onUpdateProfile { it.copy(gridRows = v.toInt()) } },
                            valueRange = 4f..7f,
                            steps = 2
                        )

                        Text("Home Pages: ${profile.homePageCount}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.homePageCount.toFloat(),
                            onValueChange = { v -> onUpdateProfile { it.copy(homePageCount = v.toInt()) } },
                            valueRange = 1f..5f,
                            steps = 3
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Show Dock")
                            Switch(
                                checked = profile.showDock,
                                onCheckedChange = { c -> onUpdateProfile { it.copy(showDock = c) } }
                            )
                        }

                        Text("Dock Style", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(DockStyle.entries) { ds ->
                                FilterChip(
                                    selected = profile.dockStyle == ds.name,
                                    onClick = { onUpdateProfile { it.copy(dockStyle = ds.name) } },
                                    label = { Text(ds.label) }
                                )
                            }
                        }

                        Text("Dock App Slots: ${profile.dockColumns}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.dockColumns.toFloat(),
                            onValueChange = { v -> onUpdateProfile { it.copy(dockColumns = v.toInt()) } },
                            valueRange = 3f..5f,
                            steps = 1
                        )

                        Text("Search Interface Style", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SearchBarStyle.entries) { sb ->
                                FilterChip(
                                    selected = profile.searchBarStyle == sb.name,
                                    onClick = { onUpdateProfile { it.copy(searchBarStyle = sb.name) } },
                                    label = { Text(sb.label) }
                                )
                            }
                        }

                        Text("Folder Design", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(FolderStyle.entries) { fs ->
                                FilterChip(
                                    selected = profile.folderStyle == fs.name,
                                    onClick = { onUpdateProfile { it.copy(folderStyle = fs.name) } },
                                    label = { Text(fs.label) }
                                )
                            }
                        }
                    }
                }
            }

            // 7. App Drawer Customization
            item {
                ExpandableDashboardCard(
                    title = "7. App Drawer",
                    subtitle = "Layout mode, columns & frequent apps",
                    icon = Icons.Default.Apps,
                    expanded = expandedSection == "DRAWER",
                    onToggle = { expandedSection = if (expandedSection == "DRAWER") null else "DRAWER" }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Drawer Layout Mode", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(DrawerLayoutMode.entries) { mode ->
                                FilterChip(
                                    selected = profile.drawerLayoutMode == mode.name,
                                    onClick = { onUpdateProfile { it.copy(drawerLayoutMode = mode.name) } },
                                    label = { Text(mode.label) }
                                )
                            }
                        }

                        Text("Drawer Columns: ${profile.drawerColumns}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.drawerColumns.toFloat(),
                            onValueChange = { v -> onUpdateProfile { it.copy(drawerColumns = v.toInt()) } },
                            valueRange = 3f..6f,
                            steps = 2
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Show Recent & Frequent Apps Row")
                            Switch(
                                checked = profile.showRecentApps,
                                onCheckedChange = { c -> onUpdateProfile { it.copy(showRecentApps = c) } }
                            )
                        }
                    }
                }
            }

            // 8. Animation Engine
            item {
                ExpandableDashboardCard(
                    title = "8. Animations",
                    subtitle = "Motion curve speed & custom spring timing",
                    icon = Icons.Default.Animation,
                    expanded = expandedSection == "ANIM",
                    onToggle = { expandedSection = if (expandedSection == "ANIM") null else "ANIM" }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AnimationSpeed.entries) { speed ->
                                FilterChip(
                                    selected = profile.animationSpeed == speed.name,
                                    onClick = { onUpdateProfile { it.copy(animationSpeed = speed.name) } },
                                    label = { Text(speed.label) }
                                )
                            }
                        }
                        if (profile.animationSpeed == AnimationSpeed.CUSTOM.name) {
                            Text("Custom Speed Scale: ${"%.2f".format(profile.customAnimationScale)}x", style = MaterialTheme.typography.labelLarge)
                            Slider(
                                value = profile.customAnimationScale,
                                onValueChange = { v -> onUpdateProfile { it.copy(customAnimationScale = v) } },
                                valueRange = 0.3f..2.0f
                            )
                        }
                    }
                }
            }

            // 9. Gestures & Shortcuts
            item {
                ExpandableDashboardCard(
                    title = "9. Gestures",
                    subtitle = "Swipe up/down, double tap & pinch shortcuts",
                    icon = Icons.Default.TouchApp,
                    expanded = expandedSection == "GESTURES",
                    onToggle = { expandedSection = if (expandedSection == "GESTURES") null else "GESTURES" }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        GesturePickerRow("Swipe Up", profile.gestureSwipeUp) { a -> onUpdateProfile { it.copy(gestureSwipeUp = a) } }
                        GesturePickerRow("Swipe Down", profile.gestureSwipeDown) { a -> onUpdateProfile { it.copy(gestureSwipeDown = a) } }
                        GesturePickerRow("Double Tap Home", profile.gestureDoubleTap) { a -> onUpdateProfile { it.copy(gestureDoubleTap = a) } }
                        GesturePickerRow("Pinch In", profile.gesturePinch) { a -> onUpdateProfile { it.copy(gesturePinch = a) } }
                        Text(
                            "Note: Expanding Android's notification shade uses standard system APIs where permitted by your device manufacturer.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 10. Private Backup & Restore
            item {
                ExpandableDashboardCard(
                    title = "10. Backup & Restore",
                    subtitle = "Private validated JSON theme packages (no public marketplace)",
                    icon = Icons.Default.Backup,
                    expanded = expandedSection == "BACKUP",
                    onToggle = { expandedSection = if (expandedSection == "BACKUP") null else "BACKUP" }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Export all 11 Theme DNA profiles, home layouts, folders, custom icon overrides, and custom widgets into a private validated .nova.json file to share privately or restore on another device.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = onExportBackup,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("backup_export_button")
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export")
                            }
                            OutlinedButton(
                                onClick = onImportBackup,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("backup_import_button")
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Import")
                            }
                        }
                    }
                }
            }

            // 11. Performance
            item {
                ExpandableDashboardCard(
                    title = "11. Performance",
                    subtitle = "60/90/120 FPS tuning, cache & battery optimization",
                    icon = Icons.Default.Speed,
                    expanded = expandedSection == "PERF",
                    onToggle = { expandedSection = if (expandedSection == "PERF") null else "PERF" }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingToggleRow("High Refresh Rate Display Hint (90/120 Hz)", uiState.settings.highRefreshRateHint) {
                            onUpdatePerformance(it, null, null, null)
                        }
                        SettingToggleRow("Reduce Motion Blur & Heavy Shadows", uiState.settings.reduceMotionBlur) {
                            onUpdatePerformance(null, it, null, null)
                        }
                        SettingToggleRow("Keep App Icon Bitmap Cache Warm", uiState.settings.keepIconCacheWarm) {
                            onUpdatePerformance(null, null, it, null)
                        }
                        SettingToggleRow("Tactile Haptic Feedback", uiState.settings.hapticFeedbackEnabled) {
                            onUpdatePerformance(null, null, null, it)
                        }
                        OutlinedButton(onClick = onRefreshApps, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Re-index Installed Apps (${uiState.installedApps.size})")
                        }
                    }
                }
            }

            // 12. About Nova
            item {
                ExpandableDashboardCard(
                    title = "12. About Nova",
                    subtitle = "Native Android Home Launcher • v1.0",
                    icon = Icons.Default.Info,
                    expanded = expandedSection == "ABOUT",
                    onToggle = { expandedSection = if (expandedSection == "ABOUT") null else "ABOUT" }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Nova is an original, offline-first native Android Home Launcher powered by the Theme DNA Engine, Room persistence, DataStore, and native AppWidgetHost.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Indexed Apps: ${uiState.installedApps.size}  •  Saved Widgets: ${uiState.customWidgets.size}  •  Custom Icons: ${uiState.customIcons.size}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        OutlinedButton(onClick = onReplayOnboarding, shape = RoundedCornerShape(12.dp)) {
                            Text("Replay Setup & Onboarding Guide")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioGridTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ExpandableDashboardCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(if (expanded) "−" else "+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            if (expanded) {
                Spacer(Modifier.height(14.dp))
                content()
            }
        }
    }
}

@Composable
private fun GesturePickerRow(
    label: String,
    currentAction: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GestureAction.entries) { action ->
                FilterChip(
                    selected = currentAction == action.name,
                    onClick = { onSelect(action.name) },
                    label = { Text(action.label) }
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
