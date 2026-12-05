package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.core.launcher.PackageRepository
import com.example.domain.model.CustomIconOverride
import com.example.domain.model.FolderData
import com.example.domain.model.FolderStyle
import com.example.domain.model.InstalledApp
import com.example.domain.model.ThemeDnaProfile
import com.example.domain.model.shapeForIcon
import com.example.ui.theme.fontFamilyFor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NovaFolderTile(
    folder: FolderData,
    appsMap: Map<String, InstalledApp>,
    profile: ThemeDnaProfile,
    sizeDp: Dp = profile.iconSizeDp.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = shapeForIcon(profile.iconShape)
    val fontFamily = fontFamilyFor(profile.fontStyle)
    val previewApps = remember(folder.packages, appsMap) {
        folder.packages.mapNotNull { appsMap[it] }.take(4)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .widthIn(min = 52.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("folder_tile_${folder.id}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(sizeDp)
                .clip(shape)
                .background(Color(profile.cardColorHex).copy(alpha = profile.surfaceBlurAlpha))
                .border(1.dp, Color(profile.accentColorHex).copy(alpha = 0.4f), shape)
                .padding(6.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    previewApps.getOrNull(0)?.let { MiniAppIconBadge(it, sizeDp = 17.dp, monochrome = profile.monochromeIcons) }
                    previewApps.getOrNull(1)?.let { MiniAppIconBadge(it, sizeDp = 17.dp, monochrome = profile.monochromeIcons) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    previewApps.getOrNull(2)?.let { MiniAppIconBadge(it, sizeDp = 17.dp, monochrome = profile.monochromeIcons) }
                    previewApps.getOrNull(3)?.let { MiniAppIconBadge(it, sizeDp = 17.dp, monochrome = profile.monochromeIcons) }
                }
            }
        }
        if (profile.showIconLabels) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = folder.title,
                fontFamily = fontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(profile.textColorHex),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = sizeDp + 18.dp)
            )
        }
    }
}

@Composable
fun NovaFolderExpandedDialog(
    folder: FolderData,
    allApps: List<InstalledApp>,
    profile: ThemeDnaProfile,
    customIcons: Map<String, CustomIconOverride>,
    packageRepository: PackageRepository,
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onUpdateFolder: (FolderData) -> Unit,
    onDeleteFolder: (String) -> Unit
) {
    var editingTitle by remember(folder.id) { mutableStateOf(false) }
    var titleDraft by remember(folder.id, folder.title) { mutableStateOf(folder.title) }
    var showAddAppsPicker by remember { mutableStateOf(false) }

    val appsMap = remember(allApps) { allApps.associateBy { it.packageName } }
    val memberApps = remember(folder.packages, appsMap) { folder.packages.mapNotNull { appsMap[it] } }
    val fontFamily = fontFamilyFor(profile.fontStyle)
    val accent = Color(profile.accentColorHex)
    val folderStyle = runCatching { FolderStyle.valueOf(profile.folderStyle) }.getOrDefault(FolderStyle.ROUNDED_MODAL)
    val cornerRadius = when (folderStyle) {
        FolderStyle.DOT_MATRIX_FRAME -> 14.dp
        FolderStyle.ONE_UI_BOTTOM -> 30.dp
        else -> 26.dp
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = Color(profile.surfaceColorHex).copy(alpha = 0.94f),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(cornerRadius))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (editingTitle) {
                        OutlinedTextField(
                            value = titleDraft,
                            onValueChange = { titleDraft = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            onUpdateFolder(folder.copy(title = titleDraft.ifBlank { "Folder" }))
                            editingTitle = false
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Save name", tint = accent)
                        }
                    } else {
                        Text(
                            text = folder.title,
                            fontFamily = fontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(profile.textColorHex),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { editingTitle = true }
                        )
                        IconButton(onClick = { editingTitle = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Rename folder", tint = Color(profile.textColorHex).copy(alpha = 0.7f))
                        }
                        IconButton(onClick = { showAddAppsPicker = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add apps", tint = accent)
                        }
                        IconButton(onClick = {
                            onDeleteFolder(folder.id)
                            onDismiss()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete folder", tint = Color(0xFFFF5252))
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(profile.textColorHex))
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (memberApps.isEmpty()) {
                    Text(
                        text = "Folder is empty. Tap + to add installed apps.",
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        color = Color(profile.textColorHex).copy(alpha = 0.7f),
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        items(memberApps, key = { it.packageName }) { app ->
                            NovaAppIconTile(
                                app = app,
                                profile = profile,
                                customOverride = customIcons[app.packageName],
                                packageRepository = packageRepository,
                                showLabel = true,
                                sizeDp = 50.dp,
                                onClick = {
                                    onDismiss()
                                    onLaunchApp(app)
                                },
                                onLongClick = {
                                    onUpdateFolder(folder.copy(packages = folder.packages - app.packageName))
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Tip: Long-press any icon inside to remove it from this folder.",
                    fontSize = 11.sp,
                    color = Color(profile.textColorHex).copy(alpha = 0.55f)
                )
            }
        }
    }

    if (showAddAppsPicker) {
        FolderAppSelectorDialog(
            title = "Edit Apps in ${folder.title}",
            allApps = allApps,
            initialSelected = folder.packages,
            accent = accent,
            onDismiss = { showAddAppsPicker = false },
            onConfirm = { newPkgs ->
                onUpdateFolder(folder.copy(packages = newPkgs))
                showAddAppsPicker = false
            }
        )
    }
}

@Composable
fun CreateFolderDialog(
    allApps: List<InstalledApp>,
    accent: Color,
    onDismiss: () -> Unit,
    onCreate: (title: String, packages: List<String>) -> Unit
) {
    var folderName by remember { mutableStateOf("Essentials") }
    val selected = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Home Folder", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Folder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text("Select apps (${selected.size} selected):", fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                    items(allApps, key = { it.packageName }) { app ->
                        val checked = app.packageName in selected
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selected.remove(app.packageName) else selected.add(app.packageName)
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (checked) selected.remove(app.packageName) else selected.add(app.packageName)
                                }
                            )
                            MiniAppIconBadge(app, sizeDp = 24.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(folderName.ifBlank { "Folder" }, selected.toList()) },
                enabled = selected.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun FolderAppSelectorDialog(
    title: String,
    allApps: List<InstalledApp>,
    initialSelected: List<String>,
    accent: Color,
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    val selected = remember(initialSelected) { mutableStateListOf<String>().apply { addAll(initialSelected) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                items(allApps, key = { it.packageName }) { app ->
                    val checked = app.packageName in selected
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) selected.remove(app.packageName) else selected.add(app.packageName)
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = {
                                if (checked) selected.remove(app.packageName) else selected.add(app.packageName)
                            }
                        )
                        MiniAppIconBadge(app, sizeDp = 24.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selected.toList()) },
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
