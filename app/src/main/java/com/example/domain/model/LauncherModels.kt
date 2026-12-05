package com.example.domain.model

import android.graphics.drawable.Drawable
import com.squareup.moshi.JsonClass

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable?,
    val category: String,
    val isSystemApp: Boolean = false,
    val isHidden: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L
)

data class AppShortcutItem(
    val id: String,
    val packageName: String,
    val label: String
)

data class IconPackInfo(
    val packageName: String,
    val label: String
)

enum class HomeItemType {
    APP,
    FOLDER,
    BUILTIN_WIDGET,
    NATIVE_WIDGET
}

enum class WidgetCategory(val label: String) {
    CLOCK("Clock"),
    WEATHER("Weather"),
    CALENDAR("Calendar"),
    BATTERY("Battery"),
    MUSIC("Music"),
    DATE("Date"),
    PHOTOS("Photos"),
    NOTES("Notes"),
    SYSTEM_INFO("System Info"),
    PRODUCTIVITY("Productivity"),
    GAMING("Gaming HUD"),
    CUSTOM_TEXT("Custom Text")
}

enum class ClockWidgetStyle(val label: String) {
    DOT_MATRIX("Dot Matrix"),
    ANALOG_MINIMAL("Minimal Analog"),
    EDITORIAL_SPLIT("Editorial Split"),
    PIXEL_AT_GLANCE("At a Glance"),
    NEON_DIGITAL("Neon Digital"),
    RETRO_TERMINAL("CRT Terminal")
}

@JsonClass(generateAdapter = true)
data class CustomIconOverride(
    val packageName: String,
    val customLabel: String? = null,
    val imageUri: String? = null,
    val backgroundColorHex: Long = 0x00000000,
    val gradientEndHex: Long = 0x00000000,
    val iconShapeOverride: String? = null,
    val cornerRadiusDp: Int = 16,
    val iconScale: Float = 1.0f,
    val tintColorHex: Long = 0x00000000,
    val collectionName: String = "Default"
)

@JsonClass(generateAdapter = true)
data class CustomWidgetConfig(
    val id: String,
    val title: String,
    val category: String = WidgetCategory.CLOCK.name,
    val clockStyle: String = ClockWidgetStyle.DOT_MATRIX.name,
    val customText: String = "Stay focused. Build great things.",
    val noteContent: String = "• Review launch goals\n• Sync design system\n• Evening run at 6 PM",
    val photoUri: String? = null,
    val bgColorHex: Long = 0xFF161616,
    val gradientEndHex: Long = 0xFF0E0E10,
    val bgAlpha: Float = 0.84f,
    val cornerRadiusDp: Int = 24,
    val borderWidthDp: Float = 1f,
    val borderColorHex: Long = 0x33FFFFFF,
    val hasShadow: Boolean = true,
    val fontStyle: String = FontStyleId.SPACE_GROTESK.name,
    val fontSizeSp: Int = 18,
    val textColorHex: Long = 0xFFF5F5F5,
    val accentColorHex: Long = 0xFFE52421,
    val textAlign: String = "START",
    val spanX: Int = 4,
    val spanY: Int = 2,
    val showSeconds: Boolean = false,
    val paddingDp: Int = 16
)

@JsonClass(generateAdapter = true)
data class HomePlacement(
    val id: String,
    val experienceId: String,
    val pageIndex: Int = 0,
    val orderIndex: Int = 0,
    val itemType: String = HomeItemType.APP.name,
    val packageName: String? = null,
    val folderId: String? = null,
    val customWidgetId: String? = null,
    val appWidgetId: Int = -1,
    val spanX: Int = 1,
    val spanY: Int = 1,
    val isInDock: Boolean = false
)

@JsonClass(generateAdapter = true)
data class FolderData(
    val id: String,
    val experienceId: String,
    val title: String,
    val accentColorHex: Long = 0xFFE52421,
    val packages: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class NovaBackupPackage(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val packageName: String = "Nova Launcher",
    val activeExperienceId: String,
    val profiles: List<ThemeDnaProfile>,
    val placements: List<HomePlacement>,
    val folders: List<FolderData>,
    val customIcons: List<CustomIconOverride>,
    val customWidgets: List<CustomWidgetConfig>
)

object DefaultWidgetFactory {
    fun builtInWidgetsFor(experienceId: ExperienceId): List<CustomWidgetConfig> {
        val profile = ExperiencePresetFactory.defaultProfileFor(experienceId)
        val primaryWidget = when (experienceId) {
            ExperienceId.NOTHING_OS -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_clock",
                title = "Nothing Dot Clock",
                category = WidgetCategory.CLOCK.name,
                clockStyle = ClockWidgetStyle.DOT_MATRIX.name,
                bgColorHex = 0xFF141414,
                gradientEndHex = 0xFF0A0A0A,
                bgAlpha = 0.88f,
                cornerRadiusDp = 28,
                borderWidthDp = 1f,
                borderColorHex = 0x33FFFFFF,
                fontStyle = FontStyleId.JETBRAINS_MONO.name,
                textColorHex = 0xFFF5F5F5,
                accentColorHex = 0xFFE52421,
                spanX = 4,
                spanY = 2
            )
            ExperienceId.NOTHING_ONE_UI -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_hybrid",
                title = "Hybrid Brief",
                category = WidgetCategory.WEATHER.name,
                clockStyle = ClockWidgetStyle.EDITORIAL_SPLIT.name,
                bgColorHex = 0xFF1B1F27,
                gradientEndHex = 0xFF13161D,
                bgAlpha = 0.84f,
                cornerRadiusDp = 26,
                fontStyle = FontStyleId.SPACE_GROTESK.name,
                textColorHex = 0xFFF2F4F8,
                accentColorHex = 0xFFFF3B30,
                spanX = 4,
                spanY = 2
            )
            ExperienceId.SAMSUNG_ONE_UI -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_weather",
                title = "One UI Weather & Clock",
                category = WidgetCategory.WEATHER.name,
                clockStyle = ClockWidgetStyle.EDITORIAL_SPLIT.name,
                bgColorHex = 0xFF212945,
                gradientEndHex = 0xFF161C31,
                bgAlpha = 0.78f,
                cornerRadiusDp = 26,
                fontStyle = FontStyleId.PLUS_JAKARTA.name,
                textColorHex = 0xFFFFFFFF,
                accentColorHex = 0xFF5D87FF,
                spanX = 4,
                spanY = 2
            )
            ExperienceId.GOOGLE_PIXEL -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_glance",
                title = "At a Glance",
                category = WidgetCategory.DATE.name,
                clockStyle = ClockWidgetStyle.PIXEL_AT_GLANCE.name,
                bgColorHex = 0x00000000,
                gradientEndHex = 0x00000000,
                bgAlpha = 0.0f,
                cornerRadiusDp = 24,
                borderWidthDp = 0f,
                hasShadow = false,
                fontStyle = FontStyleId.PLUS_JAKARTA.name,
                textColorHex = 0xFF1E2420,
                accentColorHex = 0xFF5C7C66,
                spanX = 4,
                spanY = 1
            )
            ExperienceId.IOS_INSPIRED -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_glass",
                title = "Glass Smart Stack",
                category = WidgetCategory.CALENDAR.name,
                clockStyle = ClockWidgetStyle.ANALOG_MINIMAL.name,
                bgColorHex = 0xFF263554,
                gradientEndHex = 0xFF1A253D,
                bgAlpha = 0.62f,
                cornerRadiusDp = 24,
                fontStyle = FontStyleId.PLUS_JAKARTA.name,
                textColorHex = 0xFFFFFFFF,
                accentColorHex = 0xFF0A84FF,
                spanX = 4,
                spanY = 2
            )
            ExperienceId.GAMING_MODE -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_hud",
                title = "Tactical Telemetry HUD",
                category = WidgetCategory.GAMING.name,
                clockStyle = ClockWidgetStyle.NEON_DIGITAL.name,
                bgColorHex = 0xFF131920,
                gradientEndHex = 0xFF0A0E13,
                bgAlpha = 0.88f,
                cornerRadiusDp = 12,
                borderWidthDp = 1.5f,
                borderColorHex = 0x66CCFF00,
                fontStyle = FontStyleId.ORBITRON.name,
                textColorHex = 0xFFF4FFE0,
                accentColorHex = 0xFFCCFF00,
                spanX = 4,
                spanY = 2
            )
            ExperienceId.CYBERPUNK_MODE -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_cyber",
                title = "Neo-Chrono Matrix",
                category = WidgetCategory.SYSTEM_INFO.name,
                clockStyle = ClockWidgetStyle.NEON_DIGITAL.name,
                bgColorHex = 0xFF101226,
                gradientEndHex = 0xFF090A17,
                bgAlpha = 0.82f,
                cornerRadiusDp = 10,
                borderWidthDp = 1.5f,
                borderColorHex = 0x8800F0FF,
                fontStyle = FontStyleId.ORBITRON.name,
                textColorHex = 0xFFE9FCFF,
                accentColorHex = 0xFF00F0FF,
                spanX = 4,
                spanY = 2
            )
            ExperienceId.MINIMAL_MODE -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_zen",
                title = "Minimal Focus",
                category = WidgetCategory.CLOCK.name,
                clockStyle = ClockWidgetStyle.ANALOG_MINIMAL.name,
                bgColorHex = 0xFFECE8DF,
                gradientEndHex = 0xFFE6E1D6,
                bgAlpha = 0.72f,
                cornerRadiusDp = 18,
                borderWidthDp = 0.5f,
                borderColorHex = 0x22000000,
                hasShadow = false,
                fontStyle = FontStyleId.SPACE_GROTESK.name,
                textColorHex = 0xFF18191C,
                accentColorHex = 0xFF2B2D33,
                spanX = 4,
                spanY = 2
            )
            ExperienceId.AMOLED_MODE -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_oled",
                title = "OLED Pulse Clock",
                category = WidgetCategory.BATTERY.name,
                clockStyle = ClockWidgetStyle.DOT_MATRIX.name,
                bgColorHex = 0xFF000000,
                gradientEndHex = 0xFF050505,
                bgAlpha = 0.96f,
                cornerRadiusDp = 22,
                borderWidthDp = 1f,
                borderColorHex = 0x33FFFFFF,
                fontStyle = FontStyleId.SPACE_GROTESK.name,
                textColorHex = 0xFFFFFFFF,
                accentColorHex = 0xFFFFFFFF,
                spanX = 4,
                spanY = 2
            )
            ExperienceId.RETRO_MODE -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_crt",
                title = "CRT Terminal Clock",
                category = WidgetCategory.CLOCK.name,
                clockStyle = ClockWidgetStyle.RETRO_TERMINAL.name,
                bgColorHex = 0xFF0A1B10,
                gradientEndHex = 0xFF051008,
                bgAlpha = 0.90f,
                cornerRadiusDp = 6,
                borderWidthDp = 1.5f,
                borderColorHex = 0x9933FF66,
                fontStyle = FontStyleId.VT323.name,
                textColorHex = 0xFF9BFFB4,
                accentColorHex = 0xFF33FF66,
                spanX = 4,
                spanY = 2
            )
            ExperienceId.CUSTOM_CREATOR -> CustomWidgetConfig(
                id = "widget_${experienceId.name}_creator",
                title = "Creator Focus Board",
                category = WidgetCategory.PRODUCTIVITY.name,
                clockStyle = ClockWidgetStyle.EDITORIAL_SPLIT.name,
                bgColorHex = profile.cardColorHex,
                gradientEndHex = profile.surfaceColorHex,
                bgAlpha = 0.80f,
                cornerRadiusDp = 24,
                fontStyle = FontStyleId.SPACE_GROTESK.name,
                textColorHex = profile.textColorHex,
                accentColorHex = profile.accentColorHex,
                spanX = 4,
                spanY = 2
            )
        }

        val secondaryWidget = CustomWidgetConfig(
            id = "widget_${experienceId.name}_secondary",
            title = "Quick Notes & Media",
            category = if (experienceId == ExperienceId.IOS_INSPIRED || experienceId == ExperienceId.SAMSUNG_ONE_UI) WidgetCategory.MUSIC.name else WidgetCategory.BATTERY.name,
            clockStyle = ClockWidgetStyle.EDITORIAL_SPLIT.name,
            bgColorHex = profile.cardColorHex,
            gradientEndHex = profile.surfaceColorHex,
            bgAlpha = 0.78f,
            cornerRadiusDp = profile.widgetCornerRadiusDp,
            fontStyle = profile.fontStyle,
            textColorHex = profile.textColorHex,
            accentColorHex = profile.accentColorHex,
            spanX = 4,
            spanY = 1
        )
        return listOf(primaryWidget, secondaryWidget)
    }
}
