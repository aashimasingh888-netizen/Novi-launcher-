package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Widgets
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.widget.NativeWidgetProviderItem
import com.example.domain.model.ClockWidgetStyle
import com.example.domain.model.CustomWidgetConfig
import com.example.domain.model.FontStyleId
import com.example.domain.model.ThemeDnaProfile
import com.example.domain.model.WidgetCategory
import com.example.ui.components.NovaCustomWidgetCard
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetStudioScreen(
    initialWidgetId: String?,
    activeProfile: ThemeDnaProfile,
    savedWidgets: List<CustomWidgetConfig>,
    nativeProviders: List<NativeWidgetProviderItem>,
    onBack: () -> Unit,
    onSaveAndPinWidget: (CustomWidgetConfig, Boolean) -> Unit,
    onDuplicateWidget: (CustomWidgetConfig) -> Unit,
    onDeleteWidget: (String) -> Unit,
    onPickPhoto: (Uri, (String) -> Unit) -> Unit,
    onRequestAddNativeWidget: (NativeWidgetProviderItem) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Studio Maker, 1 = Native Android Widgets
    var nativeSearch by remember { mutableStateOf("") }

    var draft by remember(initialWidgetId) {
        val existing = savedWidgets.firstOrNull { it.id == initialWidgetId }
        mutableStateOf(
            existing ?: CustomWidgetConfig(
                id = "widget_${UUID.randomUUID()}",
                title = "Nova Custom Widget",
                category = WidgetCategory.CLOCK.name,
                bgColorHex = activeProfile.cardColorHex,
                gradientEndHex = activeProfile.surfaceColorHex,
                textColorHex = activeProfile.textColorHex,
                accentColorHex = activeProfile.accentColorHex,
                fontStyle = activeProfile.fontStyle,
                cornerRadiusDp = activeProfile.widgetCornerRadiusDp
            )
        )
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickPhoto(uri) { localUri -> draft = draft.copy(photoUri = localUri) }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Widget Studio", fontWeight = FontWeight.Bold)
                        Text(
                            "No-code widget creator & native Android AppWidgets",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("widget_studio_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            TabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Widget Maker (${savedWidgets.size})") }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Android Widgets (${nativeProviders.size})") }
                )
            }

            if (activeTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Live Real-Time Preview Stage
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("LIVE WIDGET PREVIEW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                OutlinedButton(
                                    onClick = {
                                        draft = CustomWidgetConfig(
                                            id = "widget_${UUID.randomUUID()}",
                                            title = "New Widget",
                                            bgColorHex = activeProfile.cardColorHex,
                                            gradientEndHex = activeProfile.surfaceColorHex,
                                            textColorHex = activeProfile.textColorHex,
                                            accentColorHex = activeProfile.accentColorHex,
                                            fontStyle = activeProfile.fontStyle,
                                            cornerRadiusDp = activeProfile.widgetCornerRadiusDp
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("New Blank")
                                }
                            }
                            NovaCustomWidgetCard(widget = draft)
                        }
                    }

                    // Action Buttons
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onSaveAndPinWidget(draft, false) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save")
                            }
                            Button(
                                onClick = { onSaveAndPinWidget(draft, true) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("widget_studio_pin_button")
                            ) {
                                Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pin to Home", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Category & Content Controls
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Widget Category & Content", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(WidgetCategory.entries) { cat ->
                                        FilterChip(
                                            selected = draft.category == cat.name,
                                            onClick = { draft = draft.copy(category = cat.name) },
                                            label = { Text(cat.label) }
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = draft.title,
                                    onValueChange = { draft = draft.copy(title = it) },
                                    label = { Text("Widget Title") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (draft.category == WidgetCategory.CLOCK.name) {
                                    Text("Clock Style", style = MaterialTheme.typography.labelLarge)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(ClockWidgetStyle.entries) { cs ->
                                            FilterChip(
                                                selected = draft.clockStyle == cs.name,
                                                onClick = { draft = draft.copy(clockStyle = cs.name) },
                                                label = { Text(cs.label) }
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Show Live Seconds")
                                        Switch(
                                            checked = draft.showSeconds,
                                            onCheckedChange = { draft = draft.copy(showSeconds = it) }
                                        )
                                    }
                                }

                                if (draft.category == WidgetCategory.CUSTOM_TEXT.name) {
                                    OutlinedTextField(
                                        value = draft.customText,
                                        onValueChange = { draft = draft.copy(customText = it) },
                                        label = { Text("Custom Display Text") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("START", "CENTER", "END").forEach { align ->
                                            FilterChip(
                                                selected = draft.textAlign == align,
                                                onClick = { draft = draft.copy(textAlign = align) },
                                                label = { Text(align) }
                                            )
                                        }
                                    }
                                }

                                if (draft.category == WidgetCategory.NOTES.name || draft.category == WidgetCategory.PRODUCTIVITY.name) {
                                    OutlinedTextField(
                                        value = draft.noteContent,
                                        onValueChange = { draft = draft.copy(noteContent = it) },
                                        label = { Text("Notes / Checklist Lines") },
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (draft.category == WidgetCategory.PHOTOS.name) {
                                    OutlinedButton(
                                        onClick = {
                                            photoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Pick Photo for Widget")
                                    }
                                }
                            }
                        }
                    }

                    // Visual Styling Controls
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Design, Colors & Geometry", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                                Text("Background Start Color", style = MaterialTheme.typography.labelLarge)
                                ColorSwatchRow(selectedHex = draft.bgColorHex) { draft = draft.copy(bgColorHex = it) }

                                Text("Gradient End Color", style = MaterialTheme.typography.labelLarge)
                                ColorSwatchRow(selectedHex = draft.gradientEndHex) { draft = draft.copy(gradientEndHex = it) }

                                Text("Accent Color", style = MaterialTheme.typography.labelLarge)
                                ColorSwatchRow(selectedHex = draft.accentColorHex) { draft = draft.copy(accentColorHex = it) }

                                Text("Typography", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(FontStyleId.entries) { f ->
                                        FilterChip(
                                            selected = draft.fontStyle == f.name,
                                            onClick = { draft = draft.copy(fontStyle = f.name) },
                                            label = { Text(f.label) }
                                        )
                                    }
                                }

                                Text("Opacity: ${(draft.bgAlpha * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                                Slider(
                                    value = draft.bgAlpha,
                                    onValueChange = { draft = draft.copy(bgAlpha = it) },
                                    valueRange = 0f..1f
                                )

                                Text("Corner Radius: ${draft.cornerRadiusDp} dp", style = MaterialTheme.typography.labelLarge)
                                Slider(
                                    value = draft.cornerRadiusDp.toFloat(),
                                    onValueChange = { draft = draft.copy(cornerRadiusDp = it.toInt()) },
                                    valueRange = 0f..36f
                                )

                                Text("Widget Height: ${draft.spanY} rows", style = MaterialTheme.typography.labelLarge)
                                Slider(
                                    value = draft.spanY.toFloat(),
                                    onValueChange = { draft = draft.copy(spanY = it.toInt()) },
                                    valueRange = 1f..4f,
                                    steps = 2
                                )

                                Text("Font Size: ${draft.fontSizeSp} sp", style = MaterialTheme.typography.labelLarge)
                                Slider(
                                    value = draft.fontSizeSp.toFloat(),
                                    onValueChange = { draft = draft.copy(fontSizeSp = it.toInt()) },
                                    valueRange = 12f..32f
                                )

                                Text("Inner Padding: ${draft.paddingDp} dp", style = MaterialTheme.typography.labelLarge)
                                Slider(
                                    value = draft.paddingDp.toFloat(),
                                    onValueChange = { draft = draft.copy(paddingDp = it.toInt()) },
                                    valueRange = 8f..26f
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Drop Shadow")
                                    Switch(
                                        checked = draft.hasShadow,
                                        onCheckedChange = { draft = draft.copy(hasShadow = it) }
                                    )
                                }
                            }
                        }
                    }

                    // Saved Widget Library
                    item {
                        Text("Saved Widgets Library", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    items(savedWidgets, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { draft = item }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${item.category} • ${item.spanX}×${item.spanY}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = { onSaveAndPinWidget(item, true) }) {
                                        Icon(Icons.Default.PushPin, contentDescription = "Pin to home")
                                    }
                                    IconButton(onClick = { onDuplicateWidget(item) }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate widget")
                                    }
                                    IconButton(onClick = { onDeleteWidget(item.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete widget", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Native Android AppWidgets Tab
                val filtered = remember(nativeProviders, nativeSearch) {
                    val q = nativeSearch.trim().lowercase()
                    if (q.isEmpty()) nativeProviders
                    else nativeProviders.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
                }

                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    OutlinedTextField(
                        value = nativeSearch,
                        onValueChange = { nativeSearch = it },
                        label = { Text("Search Android system widgets…") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                        items(filtered, key = { "${it.packageName}_${it.providerInfo.provider.className}" }) { provider ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onRequestAddNativeWidget(provider) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Widgets,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(provider.label, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${provider.packageName} • ${provider.minWidthDp}×${provider.minHeightDp}dp",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.Default.Add, contentDescription = "Add native widget", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
