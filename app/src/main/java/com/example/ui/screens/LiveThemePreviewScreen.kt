package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.launcher.PackageRepository
import com.example.domain.model.CustomIconOverride
import com.example.domain.model.DefaultWidgetFactory
import com.example.domain.model.ExperienceId
import com.example.domain.model.InstalledApp
import com.example.domain.model.ThemeDnaProfile
import com.example.ui.components.NovaAppIconTile
import com.example.ui.components.NovaCustomWidgetCard
import com.example.ui.components.NovaWallpaperBackground
import com.example.ui.theme.fontFamilyFor
import kotlinx.coroutines.delay

@Composable
fun LiveThemePreviewScreen(
    baseProfile: ThemeDnaProfile,
    installedApps: List<InstalledApp>,
    customIcons: Map<String, CustomIconOverride>,
    packageRepository: PackageRepository,
    onBack: () -> Unit,
    onApplyProfile: (ThemeDnaProfile) -> Unit
) {
    var previewTab by remember { mutableIntStateOf(0) } // 0 = Home, 1 = Drawer, 2 = Widgets
    var previewDarkMode by remember(baseProfile.experienceId) { mutableStateOf(baseProfile.isDarkMode) }
    var animKey by remember { mutableIntStateOf(0) }
    var revealVisible by remember { mutableStateOf(true) }

    LaunchedEffect(animKey) {
        if (animKey > 0) {
            revealVisible = false
            delay(120)
            revealVisible = true
        }
    }

    val liveProfile = remember(baseProfile, previewDarkMode) {
        if (previewDarkMode == baseProfile.isDarkMode) baseProfile
        else if (previewDarkMode) {
            baseProfile.copy(
                isDarkMode = true,
                surfaceColorHex = 0xFF0E1118,
                cardColorHex = 0xFF1A1F2C,
                textColorHex = 0xFFF5F7FC
            )
        } else {
            baseProfile.copy(
                isDarkMode = false,
                surfaceColorHex = 0xFFF5F5F7,
                cardColorHex = 0xFFFFFFFF,
                textColorHex = 0xFF141821
            )
        }
    }

    val expEnum = runCatching { ExperienceId.valueOf(liveProfile.experienceId) }.getOrDefault(ExperienceId.NOTHING_OS)
    val previewWidgets = remember(liveProfile.experienceId, previewDarkMode) {
        DefaultWidgetFactory.builtInWidgetsFor(expEnum).map {
            it.copy(
                bgColorHex = liveProfile.cardColorHex,
                gradientEndHex = liveProfile.surfaceColorHex,
                textColorHex = liveProfile.textColorHex,
                accentColorHex = liveProfile.accentColorHex
            )
        }
    }

    val accent = Color(liveProfile.accentColorHex)
    val fontFamily = fontFamilyFor(liveProfile.fontStyle)
    val visibleApps = remember(installedApps) { installedApps.filter { !it.isHidden } }
    val dockApps = remember(visibleApps, liveProfile.dockColumns) { visibleApps.take(liveProfile.dockColumns) }
    val gridApps = remember(visibleApps, liveProfile.gridColumns) {
        visibleApps.drop(4).take(liveProfile.gridColumns * 2)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Real full-screen wallpaper rendered live
        NovaWallpaperBackground(profile = liveProfile)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Floating Preview Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("preview_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column {
                        Text(
                            text = "LIVE PREVIEW",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = liveProfile.displayName,
                            fontFamily = fontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { previewDarkMode = !previewDarkMode },
                        modifier = Modifier.testTag("preview_toggle_theme_mode")
                    ) {
                        Icon(
                            if (previewDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Light/Dark Mode",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { animKey++ },
                        modifier = Modifier.testTag("preview_replay_animation")
                    ) {
                        Icon(Icons.Default.Animation, contentDescription = "Preview Animation", tint = accent)
                    }
                }
            }

            // Mode switcher pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                FilterChip(
                    selected = previewTab == 0,
                    onClick = { previewTab = 0 },
                    label = { Text("Home") },
                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = previewTab == 1,
                    onClick = { previewTab = 1 },
                    label = { Text("Drawer") },
                    leadingIcon = { Icon(Icons.Default.Apps, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = previewTab == 2,
                    onClick = { previewTab = 2 },
                    label = { Text("Widgets") },
                    leadingIcon = { Icon(Icons.Default.Widgets, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            // Live Interactive Stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = revealVisible,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.78f))
                ) {
                    when (previewTab) {
                        0 -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                // Signature experience widget
                                previewWidgets.firstOrNull()?.let { w ->
                                    NovaCustomWidgetCard(widget = w)
                                }

                                // Real user installed apps grid
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(liveProfile.gridColumns),
                                    verticalArrangement = Arrangement.spacedBy(liveProfile.iconSpacingDp.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 14.dp)
                                ) {
                                    items(gridApps, key = { it.packageName }) { app ->
                                        NovaAppIconTile(
                                            app = app,
                                            profile = liveProfile,
                                            customOverride = customIcons[app.packageName],
                                            packageRepository = packageRepository,
                                            onClick = {}
                                        )
                                    }
                                }

                                // Real styled Dock preview
                                if (liveProfile.showDock) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(26.dp))
                                            .background(Color(liveProfile.cardColorHex).copy(alpha = liveProfile.surfaceBlurAlpha))
                                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        dockApps.forEach { app ->
                                            NovaAppIconTile(
                                                app = app,
                                                profile = liveProfile,
                                                customOverride = customIcons[app.packageName],
                                                packageRepository = packageRepository,
                                                showLabel = false,
                                                sizeDp = 48.dp,
                                                onClick = {}
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            // Live App Drawer Preview
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(Color(liveProfile.surfaceColorHex).copy(alpha = 0.92f))
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color(liveProfile.cardColorHex))
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = accent)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "Drawer Mode: ${liveProfile.drawerLayoutMode.replace('_', ' ')}",
                                        fontFamily = fontFamily,
                                        fontSize = 13.sp,
                                        color = Color(liveProfile.textColorHex).copy(alpha = 0.72f)
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(liveProfile.drawerColumns),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(visibleApps.take(16), key = { it.packageName }) { app ->
                                        NovaAppIconTile(
                                            app = app,
                                            profile = liveProfile,
                                            customOverride = customIcons[app.packageName],
                                            packageRepository = packageRepository,
                                            showLabel = true,
                                            sizeDp = 48.dp,
                                            onClick = {}
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            // Live Widgets Showcase Preview
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                previewWidgets.forEach { w ->
                                    NovaCustomWidgetCard(widget = w)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Apply Experience Bar
            Surface(
                color = Color.Black.copy(alpha = 0.72f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = liveProfile.displayName,
                            fontFamily = fontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (previewDarkMode) "Dark Mode • Ready to apply" else "Light Mode • Ready to apply",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    Button(
                        onClick = { onApplyProfile(liveProfile) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("preview_apply_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Apply Theme", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
