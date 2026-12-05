package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.domain.model.IconPackInfo
import com.example.domain.model.IconShape
import com.example.domain.model.InstalledApp
import com.example.domain.model.ThemeDnaProfile
import com.example.ui.components.NovaAppIconTile

private val studioSwatches = listOf(
    0x00000000L, // Transparent
    0xFF141824L,
    0xFFFFFFFFL,
    0xFFE52421L,
    0xFF3E6EFFL,
    0xFF00E5FFL,
    0xFF7FA388L,
    0xFFCCFF00L,
    0xFFFF006EL,
    0xFFFFB300L
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconStudioScreen(
    initialPackageName: String?,
    profile: ThemeDnaProfile,
    installedApps: List<InstalledApp>,
    customIcons: Map<String, CustomIconOverride>,
    iconPacks: List<IconPackInfo>,
    packageRepository: PackageRepository,
    onBack: () -> Unit,
    onUpdateProfile: ((ThemeDnaProfile) -> ThemeDnaProfile) -> Unit,
    onSaveCustomIcon: (CustomIconOverride) -> Unit,
    onImportImage: (Uri, (String) -> Unit) -> Unit,
    onRestoreIcon: (String) -> Unit,
    onRestoreAllIcons: () -> Unit
) {
    var selectedPkg by remember(initialPackageName, installedApps) {
        mutableStateOf(
            initialPackageName?.takeIf { pkg -> installedApps.any { it.packageName == pkg } }
                ?: installedApps.firstOrNull()?.packageName
        )
    }

    val selectedApp = remember(selectedPkg, installedApps) {
        installedApps.firstOrNull { it.packageName == selectedPkg }
    }
    val existingOverride = selectedPkg?.let { customIcons[it] }

    var customLabel by remember(selectedPkg, existingOverride) {
        mutableStateOf(existingOverride?.customLabel.orEmpty())
    }
    var pickedImageUri by remember(selectedPkg, existingOverride) {
        mutableStateOf(existingOverride?.imageUri)
    }
    var bgHex by remember(selectedPkg, existingOverride) {
        mutableLongStateOf(existingOverride?.backgroundColorHex ?: 0L)
    }
    var gradEndHex by remember(selectedPkg, existingOverride) {
        mutableLongStateOf(existingOverride?.gradientEndHex ?: 0L)
    }
    var shapeOverride by remember(selectedPkg, existingOverride) {
        mutableStateOf(existingOverride?.iconShapeOverride)
    }
    var iconScale by remember(selectedPkg, existingOverride) {
        mutableFloatStateOf(existingOverride?.iconScale ?: 1.0f)
    }
    var tintHex by remember(selectedPkg, existingOverride) {
        mutableLongStateOf(existingOverride?.tintColorHex ?: 0L)
    }
    var collectionName by remember(selectedPkg, existingOverride) {
        mutableStateOf(existingOverride?.collectionName ?: "My Custom Pack")
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportImage(uri) { copiedUri -> pickedImageUri = copiedUri }
        }
    }

    val liveDraftOverride = selectedPkg?.let {
        CustomIconOverride(
            packageName = it,
            customLabel = customLabel.takeIf { s -> s.isNotBlank() },
            imageUri = pickedImageUri,
            backgroundColorHex = bgHex,
            gradientEndHex = gradEndHex,
            iconShapeOverride = shapeOverride,
            iconScale = iconScale,
            tintColorHex = tintHex,
            collectionName = collectionName.ifBlank { "Default" }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Icon Studio", fontWeight = FontWeight.Bold)
                        Text(
                            "Global shape, icon packs & per-app icon creator",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("icon_studio_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onRestoreAllIcons, modifier = Modifier.testTag("icon_studio_restore_all")) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restore all icons")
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
            // Section 1: Global Experience Icon Styling
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Experience Icon DNA (${profile.displayName})", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        Text("Global Icon Shape", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IconShape.entries) { shape ->
                                FilterChip(
                                    selected = profile.iconShape == shape.name,
                                    onClick = { onUpdateProfile { it.copy(iconShape = shape.name) } },
                                    label = { Text(shape.label) }
                                )
                            }
                        }

                        Text("Icon Size: ${profile.iconSizeDp} dp", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.iconSizeDp.toFloat(),
                            onValueChange = { v -> onUpdateProfile { it.copy(iconSizeDp = v.toInt()) } },
                            valueRange = 40f..68f
                        )

                        Text("Icon Spacing: ${profile.iconSpacingDp} dp", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = profile.iconSpacingDp.toFloat(),
                            onValueChange = { v -> onUpdateProfile { it.copy(iconSpacingDp = v.toInt()) } },
                            valueRange = 6f..24f
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Show Application Labels")
                            Switch(
                                checked = profile.showIconLabels,
                                onCheckedChange = { checked -> onUpdateProfile { it.copy(showIconLabels = checked) } }
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Monochrome Adaptive Filter")
                            Switch(
                                checked = profile.monochromeIcons,
                                onCheckedChange = { checked -> onUpdateProfile { it.copy(monochromeIcons = checked) } }
                            )
                        }
                    }
                }
            }

            // Section 2: Compatible Android Icon Packs
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Compatible Android Icon Packs", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = profile.activeIconPackPackage == null,
                                    onClick = { onUpdateProfile { it.copy(activeIconPackPackage = null) } },
                                    label = { Text("System Default") }
                                )
                            }
                            items(iconPacks, key = { it.packageName }) { pack ->
                                FilterChip(
                                    selected = profile.activeIconPackPackage == pack.packageName,
                                    onClick = { onUpdateProfile { it.copy(activeIconPackPackage = pack.packageName) } },
                                    label = { Text(pack.label) }
                                )
                            }
                        }
                        if (iconPacks.isEmpty()) {
                            Text(
                                "No third-party icon packs detected on this device. Install any ADW/Nova-compatible icon pack or build your own icons below.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Section 3: Individual App Icon Creator
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Custom Icon Creator", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Select an installed app to customize:", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(installedApps.take(40), key = { it.packageName }) { app ->
                                val isSel = app.packageName == selectedPkg
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                            else Color.Transparent
                                        )
                                        .border(
                                            width = if (isSel) 1.5.dp else 0.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .padding(6.dp)
                                ) {
                                    NovaAppIconTile(
                                        app = app,
                                        profile = profile,
                                        customOverride = customIcons[app.packageName],
                                        packageRepository = packageRepository,
                                        showLabel = true,
                                        sizeDp = 46.dp,
                                        onClick = { selectedPkg = app.packageName }
                                    )
                                }
                            }
                        }

                        if (selectedApp != null && liveDraftOverride != null) {
                            // Live Icon Preview Stage
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(16.dp)
                            ) {
                                NovaAppIconTile(
                                    app = selectedApp,
                                    profile = profile,
                                    customOverride = liveDraftOverride,
                                    packageRepository = packageRepository,
                                    showLabel = true,
                                    sizeDp = 72.dp,
                                    onClick = {}
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(selectedApp.label, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    OutlinedButton(
                                        onClick = {
                                            photoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("icon_studio_import_image")
                                    ) {
                                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Import PNG / JPG")
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = customLabel,
                                onValueChange = { customLabel = it },
                                label = { Text("Custom App Label (leave blank for original)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = collectionName,
                                onValueChange = { collectionName = it },
                                label = { Text("Icon Collection Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Icon Shape Override", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = shapeOverride == null,
                                        onClick = { shapeOverride = null },
                                        label = { Text("Follow Theme") }
                                    )
                                }
                                items(IconShape.entries) { s ->
                                    FilterChip(
                                        selected = shapeOverride == s.name,
                                        onClick = { shapeOverride = s.name },
                                        label = { Text(s.label) }
                                    )
                                }
                            }

                            Text("Background Start Color", style = MaterialTheme.typography.labelLarge)
                            ColorSwatchRow(selectedHex = bgHex, onSelect = { bgHex = it })

                            Text("Gradient End Color", style = MaterialTheme.typography.labelLarge)
                            ColorSwatchRow(selectedHex = gradEndHex, onSelect = { gradEndHex = it })

                            Text("Icon Tint Overlay", style = MaterialTheme.typography.labelLarge)
                            ColorSwatchRow(selectedHex = tintHex, onSelect = { tintHex = it })

                            Text("Crop / Zoom Scale: ${"%.2f".format(iconScale)}x", style = MaterialTheme.typography.labelLarge)
                            Slider(
                                value = iconScale,
                                onValueChange = { iconScale = it },
                                valueRange = 0.6f..1.35f
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        onRestoreIcon(selectedApp.packageName)
                                        pickedImageUri = null
                                        customLabel = ""
                                        bgHex = 0L
                                        gradEndHex = 0L
                                        tintHex = 0L
                                        shapeOverride = null
                                        iconScale = 1.0f
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Restore Original")
                                }
                                Button(
                                    onClick = { onSaveCustomIcon(liveDraftOverride) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("icon_studio_apply_button")
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Apply Icon", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ColorSwatchRow(
    selectedHex: Long,
    onSelect: (Long) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(studioSwatches) { hex ->
            val isSel = selectedHex == hex
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (hex == 0L) Color(0xFF262B38) else Color(hex))
                    .border(
                        width = if (isSel) 2.5.dp else 1.dp,
                        color = if (isSel) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.25f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            ) {
                if (hex == 0L) {
                    Text("Ø", fontSize = 12.sp, color = Color.White)
                } else if (isSel) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = if (hex == 0xFFFFFFFFL || hex == 0xFFCCFF00L) Color.Black else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
