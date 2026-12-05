package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ThemeDnaProfile
import com.example.domain.model.WallpaperType
import com.example.ui.components.NovaWallpaperBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpapersScreen(
    profile: ThemeDnaProfile,
    onBack: () -> Unit,
    onUpdateProfile: ((ThemeDnaProfile) -> ThemeDnaProfile) -> Unit,
    onImportCustomWallpaper: (Uri) -> Unit
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportCustomWallpaper(uri)
    }

    val wallpaperOptions = WallpaperType.entries.filter { it != WallpaperType.USER_PHOTO }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Wallpapers", fontWeight = FontWeight.Bold)
                        Text(
                            "Independent wallpaper for ${profile.displayName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wallpapers_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            item {
                Button(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wallpapers_import_photo")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Import Photo from Device (Zero-Permission Picker)", fontWeight = FontWeight.Bold)
                }
            }

            // Scaling, Parallax & Dim Controls
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Wallpaper Engine Controls", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        Text("Wallpaper Zoom Scale: ${"%.2f".format(profile.wallpaperScale)}x", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.wallpaperScale,
                            onValueChange = { v -> onUpdateProfile { it.copy(wallpaperScale = v) } },
                            valueRange = 1.0f..1.6f
                        )

                        Text("Legibility Dim Scrim: ${(profile.wallpaperDim * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.wallpaperDim,
                            onValueChange = { v -> onUpdateProfile { it.copy(wallpaperDim = v) } },
                            valueRange = 0f..0.65f
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Multi-Page Parallax Scrolling")
                            Switch(
                                checked = profile.wallpaperParallax,
                                onCheckedChange = { checked -> onUpdateProfile { it.copy(wallpaperParallax = checked) } }
                            )
                        }
                    }
                }
            }

            // Curated Wallpaper Grid
            item {
                Text("Curated Studio Wallpapers", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            val rows = wallpaperOptions.chunked(2)
            rows.forEachIndexed { idx, rowItems ->
                item(key = "wall_row_$idx") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { wallType ->
                            val isSelected = profile.wallpaperType == wallType.name
                            val previewProfile = profile.copy(wallpaperType = wallType.name, wallpaperDim = 0.05f)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.68f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable {
                                        onUpdateProfile { it.copy(wallpaperType = wallType.name) }
                                    }
                            ) {
                                NovaWallpaperBackground(profile = previewProfile)
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                            .size(24.dp)
                                            .clip(CircleShape)
                                    )
                                }
                                Surface(
                                    color = Color.Black.copy(alpha = 0.62f),
                                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                                ) {
                                    Text(
                                        text = wallType.label,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
