package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Dock
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppShortcutItem
import com.example.domain.model.HomePlacement
import com.example.domain.model.InstalledApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContextActionSheet(
    app: InstalledApp,
    shortcuts: List<AppShortcutItem>,
    placement: HomePlacement?,
    totalPages: Int,
    onDismiss: () -> Unit,
    onLaunchShortcut: (String) -> Unit,
    onPinToHome: () -> Unit,
    onPinToDock: () -> Unit,
    onRemovePlacement: (() -> Unit)?,
    onMoveOrder: ((Int) -> Unit)?,
    onMoveToNextPage: (() -> Unit)?,
    onCustomizeIcon: () -> Unit,
    onToggleHidden: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiniAppIconBadge(app = app, sizeDp = 38.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(app.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (shortcuts.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    "APP SHORTCUTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                shortcuts.forEach { sc ->
                    ActionSheetRow(
                        icon = Icons.Default.Bolt,
                        label = sc.label,
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = {
                            onDismiss()
                            onLaunchShortcut(sc.id)
                        }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(Modifier.height(8.dp))

            if (placement != null) {
                if (onMoveOrder != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        QuickPillAction(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            label = "Move Earlier",
                            onClick = { onMoveOrder(-1); onDismiss() },
                            modifier = Modifier.weight(1f)
                        )
                        QuickPillAction(
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            label = "Move Later",
                            onClick = { onMoveOrder(1); onDismiss() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (totalPages > 1 && onMoveToNextPage != null && !placement.isInDock) {
                    ActionSheetRow(
                        icon = Icons.Default.AddToHomeScreen,
                        label = "Move to Next Home Page",
                        onClick = { onMoveToNextPage(); onDismiss() }
                    )
                }
                if (onRemovePlacement != null) {
                    ActionSheetRow(
                        icon = Icons.Default.DeleteOutline,
                        label = if (placement.isInDock) "Remove from Dock" else "Remove from Home Screen",
                        tint = Color(0xFFFF6B6B),
                        onClick = { onRemovePlacement(); onDismiss() }
                    )
                }
            } else {
                ActionSheetRow(
                    icon = Icons.Default.PushPin,
                    label = "Pin to Home Screen",
                    onClick = { onPinToHome(); onDismiss() }
                )
                ActionSheetRow(
                    icon = Icons.Default.Dock,
                    label = "Add to Dock",
                    onClick = { onPinToDock(); onDismiss() }
                )
            }

            ActionSheetRow(
                icon = Icons.Default.Brush,
                label = "Customize in Icon Studio",
                tint = MaterialTheme.colorScheme.primary,
                onClick = { onDismiss(); onCustomizeIcon() }
            )
            ActionSheetRow(
                icon = if (app.isHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                label = if (app.isHidden) "Unhide App in Drawer" else "Hide App from Drawer",
                onClick = { onToggleHidden(); onDismiss() }
            )
            ActionSheetRow(
                icon = Icons.Default.Info,
                label = "App Info",
                onClick = { onDismiss(); onOpenAppInfo() }
            )
            if (!app.isSystemApp) {
                ActionSheetRow(
                    icon = Icons.Default.DeleteOutline,
                    label = "Uninstall App",
                    tint = Color(0xFFFF5252),
                    onClick = { onDismiss(); onUninstall() }
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetOptionsBottomSheet(
    placement: HomePlacement,
    isCustomWidget: Boolean,
    totalPages: Int,
    onDismiss: () -> Unit,
    onResize: (spanX: Int, spanY: Int) -> Unit,
    onEditInStudio: (() -> Unit)?,
    onMoveOrder: (Int) -> Unit,
    onMoveToNextPage: () -> Unit,
    onRemove: () -> Unit
) {
    var heightRows by remember(placement.id) { mutableFloatStateOf(placement.spanY.toFloat()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text("Widget Controls", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.UnfoldMore, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Widget Height: ${heightRows.toInt()} rows", fontWeight = FontWeight.SemiBold)
                }
            }
            Slider(
                value = heightRows,
                onValueChange = {
                    heightRows = it
                    onResize(placement.spanX, it.toInt())
                },
                valueRange = 1f..4f,
                steps = 2
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuickPillAction(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    label = "Move Up",
                    onClick = { onMoveOrder(-1); onDismiss() },
                    modifier = Modifier.weight(1f)
                )
                QuickPillAction(
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    label = "Move Down",
                    onClick = { onMoveOrder(1); onDismiss() },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))

            if (isCustomWidget && onEditInStudio != null) {
                ActionSheetRow(
                    icon = Icons.Default.Edit,
                    label = "Edit in Widget Studio",
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { onDismiss(); onEditInStudio() }
                )
            }
            if (totalPages > 1) {
                ActionSheetRow(
                    icon = Icons.Default.AddToHomeScreen,
                    label = "Move to Next Home Page",
                    onClick = { onMoveToNextPage(); onDismiss() }
                )
            }
            ActionSheetRow(
                icon = Icons.Default.DeleteOutline,
                label = "Remove Widget",
                tint = Color(0xFFFF5252),
                onClick = { onRemove(); onDismiss() }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickPillAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ActionSheetRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = tint)
    }
}
