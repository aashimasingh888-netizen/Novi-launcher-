package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NovaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun NovaLauncherTheme(
    darkTheme: Boolean = true,
    accentColor: Color = NovaCrimsonAccent,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = if (accentColor.red * 0.299f + accentColor.green * 0.587f + accentColor.blue * 0.114f > 0.65f) Color(0xFF0A0C12) else Color.White,
            primaryContainer = accentColor.copy(alpha = 0.20f),
            onPrimaryContainer = Color.White,
            secondary = NovaElectricCyan,
            onSecondary = NovaObsidian,
            secondaryContainer = NovaObsidianCard,
            onSecondaryContainer = NovaPlatinum,
            background = NovaObsidian,
            onBackground = NovaPlatinum,
            surface = NovaObsidianElevated,
            onSurface = NovaPlatinum,
            surfaceVariant = NovaObsidianCard,
            onSurfaceVariant = NovaSlateMuted,
            outline = NovaObsidianBorder,
            error = Color(0xFFFF5252)
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            primaryContainer = accentColor.copy(alpha = 0.14f),
            onPrimaryContainer = NovaLightInk,
            secondary = OneUiBlue,
            onSecondary = Color.White,
            secondaryContainer = NovaLightCard,
            onSecondaryContainer = NovaLightInk,
            background = NovaLightCanvas,
            onBackground = NovaLightInk,
            surface = NovaLightSurface,
            onSurface = NovaLightInk,
            surfaceVariant = NovaLightCard,
            onSurfaceVariant = NovaLightMuted,
            outline = Color(0xFFD5DCE8),
            error = Color(0xFFD32F2F)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NovaShapes,
        content = content
    )
}
