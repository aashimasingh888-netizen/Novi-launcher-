package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.launcher.PackageRepository
import com.example.domain.model.CustomIconOverride
import com.example.domain.model.DrawerLayoutMode
import com.example.domain.model.InstalledApp
import com.example.domain.model.ThemeDnaProfile
import com.example.ui.components.NovaAppIconTile
import com.example.ui.theme.fontFamilyFor

@Composable
fun AppDrawerOverlay(
    profile: ThemeDnaProfile,
    installedApps: List<InstalledApp>,
    customIcons: Map<String, CustomIconOverride>,
    packageRepository: PackageRepository,
    onClose: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    onOpenExperiences: () -> Unit,
    onOpenSettings: () -> Unit
) {
    BackHandler(onBack = onClose)

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showHiddenApps by remember { mutableStateOf(false) }

    val fontFamily = fontFamilyFor(profile.fontStyle)
    val accent = Color(profile.accentColorHex)
    val surfaceColor = Color(profile.surfaceColorHex)
    val cardColor = Color(profile.cardColorHex)
    val textColor = Color(profile.textColorHex)
    val layoutMode = runCatching { DrawerLayoutMode.valueOf(profile.drawerLayoutMode) }
        .getOrDefault(DrawerLayoutMode.VERTICAL_GRID)

    val categories = remember(installedApps) {
        listOf("All") + installedApps.map { it.category }.distinct().sorted()
    }

    val filteredApps = remember(installedApps, searchQuery, selectedCategory, showHiddenApps) {
        installedApps.filter { app ->
            val hiddenMatch = if (showHiddenApps) app.isHidden else !app.isHidden
            val catMatch = selectedCategory == "All" || app.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() || app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q)
            hiddenMatch && catMatch && queryMatch
        }.sortedBy { it.label.lowercase() }
    }

    val recentAndFrequent = remember(installedApps) {
        installedApps
            .filter { !it.isHidden && (it.launchCount > 0 || it.lastLaunchedAt > 0L) }
            .sortedByDescending { it.launchCount * 1000L + (it.lastLaunchedAt / 10000L) }
            .take(5)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceColor.copy(alpha = 0.95f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("app_drawer_container")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Drag Handle + Quick Studio Shortcuts
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (showHiddenApps) "Hidden Apps" else "Applications",
                        fontFamily = fontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${filteredApps.size}",
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = { showHiddenApps = !showHiddenApps },
                        modifier = Modifier.testTag("drawer_toggle_hidden")
                    ) {
                        Icon(
                            Icons.Default.VisibilityOff,
                            contentDescription = "Toggle hidden apps",
                            tint = if (showHiddenApps) accent else textColor.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(onClick = onOpenExperiences, modifier = Modifier.testTag("drawer_open_experiences")) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Experiences", tint = accent)
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("drawer_open_settings")) {
                        Icon(Icons.Default.Settings, contentDescription = "Nova Settings", tint = textColor)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("drawer_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close Drawer", tint = textColor)
                    }
                }
            }

            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text("Search installed apps…", fontFamily = fontFamily, color = textColor.copy(alpha = 0.55f))
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = accent) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = textColor)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = cardColor,
                    unfocusedContainerColor = cardColor,
                    focusedBorderColor = accent,
                    unfocusedBorderColor = textColor.copy(alpha = 0.14f),
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("drawer_search_input")
            )

            Spacer(Modifier.height(10.dp))

            // Category Filter Chips
            if (!showHiddenApps && layoutMode != DrawerLayoutMode.APP_LIBRARY_CATEGORIES) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontFamily = fontFamily, fontSize = 12.sp) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Recent & Frequently Used Strip
            if (profile.showRecentApps && recentAndFrequent.isNotEmpty() && searchQuery.isEmpty() && !showHiddenApps) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Text(
                        text = "FREQUENT & RECENT",
                        fontFamily = fontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(cardColor.copy(alpha = 0.8f))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        items(recentAndFrequent, key = { "recent_${it.packageName}" }) { app ->
                            NovaAppIconTile(
                                app = app,
                                profile = profile,
                                customOverride = customIcons[app.packageName],
                                packageRepository = packageRepository,
                                showLabel = true,
                                sizeDp = 46.dp,
                                onClick = {
                                    onClose()
                                    onLaunchApp(app)
                                },
                                onLongClick = { onLongPressApp(app) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }

            // Main Drawer Body driven by Experience's DrawerLayoutMode
            if (filteredApps.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = if (showHiddenApps) "No hidden apps." else "No installed apps match \"$searchQuery\".",
                        fontFamily = fontFamily,
                        color = textColor.copy(alpha = 0.65f)
                    )
                }
            } else {
                when (layoutMode) {
                    DrawerLayoutMode.VERTICAL_GRID -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(profile.drawerColumns.coerceIn(3, 6)),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(filteredApps, key = { it.packageName }) { app ->
                                NovaAppIconTile(
                                    app = app,
                                    profile = profile,
                                    customOverride = customIcons[app.packageName],
                                    packageRepository = packageRepository,
                                    showLabel = true,
                                    sizeDp = profile.iconSizeDp.coerceAtMost(54).dp,
                                    onClick = {
                                        onClose()
                                        onLaunchApp(app)
                                    },
                                    onLongClick = { onLongPressApp(app) }
                                )
                            }
                        }
                    }

                    DrawerLayoutMode.HORIZONTAL_PAGER -> {
                        val pageSize = (profile.drawerColumns * 4).coerceAtLeast(12)
                        val pages = remember(filteredApps, pageSize) { filteredApps.chunked(pageSize) }
                        val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
                        Column(modifier = Modifier.weight(1f)) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.weight(1f)
                            ) { pageIdx ->
                                val pageApps = pages.getOrNull(pageIdx).orEmpty()
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(profile.drawerColumns.coerceIn(3, 5)),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(pageApps, key = { it.packageName }) { app ->
                                        NovaAppIconTile(
                                            app = app,
                                            profile = profile,
                                            customOverride = customIcons[app.packageName],
                                            packageRepository = packageRepository,
                                            showLabel = true,
                                            sizeDp = 50.dp,
                                            onClick = {
                                                onClose()
                                                onLaunchApp(app)
                                            },
                                            onLongClick = { onLongPressApp(app) }
                                        )
                                    }
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                            ) {
                                repeat(pages.size) { idx ->
                                    Box(
                                        modifier = Modifier
                                            .size(if (pagerState.currentPage == idx) 18.dp else 7.dp, 7.dp)
                                            .clip(CircleShape)
                                            .background(if (pagerState.currentPage == idx) accent else textColor.copy(alpha = 0.25f))
                                    )
                                }
                            }
                        }
                    }

                    DrawerLayoutMode.APP_LIBRARY_CATEGORIES -> {
                        val grouped = remember(filteredApps) {
                            filteredApps.groupBy { it.category }.toSortedMap()
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            grouped.forEach { (catName, catApps) ->
                                item(key = "lib_$catName") {
                                    Surface(
                                        shape = RoundedCornerShape(24.dp),
                                        color = cardColor.copy(alpha = 0.84f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, textColor.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(catName, fontFamily = fontFamily, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                                                Text("${catApps.size} apps", fontFamily = fontFamily, fontSize = 11.sp, color = accent)
                                            }
                                            Spacer(Modifier.height(12.dp))
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                                items(catApps, key = { it.packageName }) { app ->
                                                    NovaAppIconTile(
                                                        app = app,
                                                        profile = profile,
                                                        customOverride = customIcons[app.packageName],
                                                        packageRepository = packageRepository,
                                                        showLabel = true,
                                                        sizeDp = 50.dp,
                                                        onClick = {
                                                            onClose()
                                                            onLaunchApp(app)
                                                        },
                                                        onLongClick = { onLongPressApp(app) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    DrawerLayoutMode.ALPHABETICAL_LIST -> {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(filteredApps, key = { it.packageName }) { app ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(cardColor.copy(alpha = 0.55f))
                                        .clickable {
                                            onClose()
                                            onLaunchApp(app)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    NovaAppIconTile(
                                        app = app,
                                        profile = profile,
                                        customOverride = customIcons[app.packageName],
                                        packageRepository = packageRepository,
                                        showLabel = false,
                                        sizeDp = 40.dp,
                                        onClick = {
                                            onClose()
                                            onLaunchApp(app)
                                        },
                                        onLongClick = { onLongPressApp(app) }
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = customIcons[app.packageName]?.customLabel ?: app.label,
                                            fontFamily = fontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.category,
                                            fontFamily = fontFamily,
                                            fontSize = 11.sp,
                                            color = textColor.copy(alpha = 0.55f)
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
