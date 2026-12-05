package com.example.domain.model

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.squareup.moshi.JsonClass

enum class ExperienceId(val title: String, val subtitle: String, val badge: String) {
    NOTHING_OS("Nothing OS", "Monochrome industrial dot-matrix precision", "INDUSTRIAL"),
    NOTHING_ONE_UI("Nothing + One UI", "Minimal dot aesthetic fused with one-handed ergonomics", "HYBRID"),
    SAMSUNG_ONE_UI("One UI", "Sculpted squircles, rich cards & bottom reachability", "FLAGSHIP"),
    GOOGLE_PIXEL("Pixel", "Organic Material You palette & At-a-Glance clarity", "ADAPTIVE"),
    IOS_INSPIRED("iOS Glass", "Frosted glass panels, App Library & crisp depth", "GLASS"),
    GAMING_MODE("Gaming HUD", "Tactical telemetry HUD & rapid-launch grid", "PERFORMANCE"),
    CYBERPUNK_MODE("Cyberpunk", "High-contrast obsidian prisms & neon edge lines", "NEON"),
    MINIMAL_MODE("Minimal", "Calm typographic space with zero visual noise", "ZEN"),
    AMOLED_MODE("AMOLED Pure", "True #000000 pixel-off contrast & crisp lines", "OLED"),
    RETRO_MODE("Retro CRT", "Phosphor terminal monospace & nostalgic chrome", "CLASSIC"),
    CUSTOM_CREATOR("Custom Creator", "Open Theme DNA sandbox built entirely by you", "SANDBOX")
}

enum class IconShape(val label: String) {
    CIRCLE("Circle"),
    SQUIRCLE("Squircle"),
    ROUNDED_SQUARE("Rounded"),
    TEARDROP("Teardrop"),
    CUT_HEX("Bevel"),
    SQUARE("Sharp")
}

fun shapeForIcon(iconShapeName: String): Shape = when (runCatching { IconShape.valueOf(iconShapeName) }.getOrNull()) {
    IconShape.CIRCLE -> CircleShape
    IconShape.SQUIRCLE -> RoundedCornerShape(32)
    IconShape.ROUNDED_SQUARE -> RoundedCornerShape(24)
    IconShape.TEARDROP -> RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomStartPercent = 50, bottomEndPercent = 12)
    IconShape.CUT_HEX -> CutCornerShape(10.dp)
    IconShape.SQUARE -> RoundedCornerShape(4.dp)
    null -> RoundedCornerShape(28)
}

enum class FontStyleId(val label: String) {
    SPACE_GROTESK("Space Grotesk"),
    JETBRAINS_MONO("Dot / Mono"),
    PLUS_JAKARTA("Jakarta Sans"),
    ORBITRON("Orbitron Sci-Fi"),
    VT323("Retro Terminal")
}

enum class DrawerLayoutMode(val label: String) {
    VERTICAL_GRID("Vertical Grid"),
    HORIZONTAL_PAGER("Horizontal Pages"),
    APP_LIBRARY_CATEGORIES("App Library"),
    ALPHABETICAL_LIST("Minimal List")
}

enum class SearchBarStyle(val label: String) {
    PILL_BOTTOM("Bottom Pill"),
    PILL_TOP("Top Pill"),
    GLASS_FLOATING("Frosted Glass"),
    DOT_MATRIX_BAR("Dot-Matrix Bar"),
    HIDDEN("Hidden")
}

enum class DockStyle(val label: String) {
    FLOATING_GLASS("Frosted Glass"),
    PILL_SOLID("Solid Capsule"),
    MINIMAL_TRANSPARENT("Transparent"),
    TACTICAL_BAR("Tactical HUD"),
    HIDDEN("No Dock")
}

enum class FolderStyle(val label: String) {
    ROUNDED_MODAL("Floating Card"),
    GLASS_EXPANDED("Frosted Glass"),
    ONE_UI_BOTTOM("Bottom Reach"),
    DOT_MATRIX_FRAME("Dot Frame"),
    MINIMAL_LIST("Clean Sheet")
}

enum class AnimationSpeed(val label: String, val durationMultiplier: Float, val dampingRatio: Float) {
    STANDARD("Standard", 1.0f, 0.78f),
    SMOOTH("Smooth", 1.35f, 0.85f),
    FAST("Fast", 0.55f, 0.72f),
    CUSTOM("Custom", 1.0f, 0.80f)
}

enum class GestureAction(val label: String) {
    NONE("Disabled"),
    OPEN_APP_DRAWER("Open App Drawer"),
    EXPAND_NOTIFICATIONS("Expand Notifications"),
    OPEN_SEARCH("Quick App Search"),
    OPEN_EXPERIENCES("Switch Experience"),
    OPEN_SETTINGS("Nova Dashboard"),
    OPEN_WIDGET_STUDIO("Widget Studio"),
    OPEN_ICON_STUDIO("Icon Studio"),
    NEXT_EXPERIENCE("Cycle Next Experience")
}

enum class WallpaperType(val label: String, val isPhotoDrawable: Boolean = false) {
    BUNDLED_NOTHING("Carbon Dot Horizon", true),
    BUNDLED_ONEUI("Iridescent Silk Wave", true),
    BUNDLED_PIXEL("Organic Ceramic Pebbles", true),
    PROCEDURAL_IOS_GLASS("Twilight Aurora Glass"),
    PROCEDURAL_HYBRID_DOT("Graphite Hybrid Mesh"),
    PROCEDURAL_GAMING_HUD("Tactical Hex Grid"),
    PROCEDURAL_CYBER_GRID("Neo-Prism Cyan/Magenta"),
    PROCEDURAL_MINIMAL_PAPER("Warm Linen Calm"),
    PROCEDURAL_AMOLED_PURE("Pure OLED Pitch Black"),
    PROCEDURAL_RETRO_CRT("Phosphor CRT Scanlines"),
    PROCEDURAL_CUSTOM_AURORA("Midnight Nebula"),
    SYSTEM_LIVE("Android System Wallpaper"),
    USER_PHOTO("Imported Photo")
}

@JsonClass(generateAdapter = true)
data class ThemeDnaProfile(
    val experienceId: String,
    val displayName: String,
    val tagline: String,
    val isDarkMode: Boolean,
    val accentColorHex: Long,
    val surfaceColorHex: Long,
    val cardColorHex: Long,
    val textColorHex: Long,
    val wallpaperType: String,
    val customWallpaperUri: String? = null,
    val wallpaperScale: Float = 1.0f,
    val wallpaperParallax: Boolean = true,
    val wallpaperDim: Float = 0.14f,
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val iconSizeDp: Int = 54,
    val iconSpacingDp: Int = 12,
    val iconShape: String = IconShape.SQUIRCLE.name,
    val showIconLabels: Boolean = true,
    val monochromeIcons: Boolean = false,
    val activeIconPackPackage: String? = null,
    val fontStyle: String = FontStyleId.SPACE_GROTESK.name,
    val dockStyle: String = DockStyle.FLOATING_GLASS.name,
    val dockColumns: Int = 4,
    val showDock: Boolean = true,
    val drawerLayoutMode: String = DrawerLayoutMode.VERTICAL_GRID.name,
    val drawerColumns: Int = 4,
    val showRecentApps: Boolean = true,
    val folderStyle: String = FolderStyle.ROUNDED_MODAL.name,
    val searchBarStyle: String = SearchBarStyle.PILL_BOTTOM.name,
    val surfaceBlurAlpha: Float = 0.72f,
    val widgetCornerRadiusDp: Int = 24,
    val animationSpeed: String = AnimationSpeed.STANDARD.name,
    val customAnimationScale: Float = 1.0f,
    val gestureSwipeUp: String = GestureAction.OPEN_APP_DRAWER.name,
    val gestureSwipeDown: String = GestureAction.EXPAND_NOTIFICATIONS.name,
    val gestureDoubleTap: String = GestureAction.OPEN_EXPERIENCES.name,
    val gesturePinch: String = GestureAction.OPEN_SETTINGS.name,
    val gestureTwoFingerSwipeUp: String = GestureAction.OPEN_WIDGET_STUDIO.name,
    val homePageCount: Int = 2
)

object ExperiencePresetFactory {

    fun allDefaultProfiles(): List<ThemeDnaProfile> = ExperienceId.entries.map { defaultProfileFor(it) }

    fun defaultProfileFor(id: ExperienceId): ThemeDnaProfile = when (id) {
        ExperienceId.NOTHING_OS -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = true,
            accentColorHex = 0xFFE52421,
            surfaceColorHex = 0xFF0A0A0A,
            cardColorHex = 0xFF161616,
            textColorHex = 0xFFF5F5F5,
            wallpaperType = WallpaperType.BUNDLED_NOTHING.name,
            wallpaperDim = 0.12f,
            gridColumns = 4,
            gridRows = 5,
            iconSizeDp = 56,
            iconSpacingDp = 14,
            iconShape = IconShape.CIRCLE.name,
            showIconLabels = false,
            monochromeIcons = true,
            fontStyle = FontStyleId.JETBRAINS_MONO.name,
            dockStyle = DockStyle.MINIMAL_TRANSPARENT.name,
            dockColumns = 4,
            drawerLayoutMode = DrawerLayoutMode.VERTICAL_GRID.name,
            drawerColumns = 4,
            folderStyle = FolderStyle.DOT_MATRIX_FRAME.name,
            searchBarStyle = SearchBarStyle.DOT_MATRIX_BAR.name,
            surfaceBlurAlpha = 0.85f,
            widgetCornerRadiusDp = 28,
            animationSpeed = AnimationSpeed.FAST.name
        )

        ExperienceId.NOTHING_ONE_UI -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = true,
            accentColorHex = 0xFFFF3B30,
            surfaceColorHex = 0xFF111318,
            cardColorHex = 0xFF1B1F27,
            textColorHex = 0xFFF2F4F8,
            wallpaperType = WallpaperType.PROCEDURAL_HYBRID_DOT.name,
            wallpaperDim = 0.08f,
            gridColumns = 4,
            gridRows = 5,
            iconSizeDp = 54,
            iconSpacingDp = 12,
            iconShape = IconShape.SQUIRCLE.name,
            showIconLabels = true,
            monochromeIcons = false,
            fontStyle = FontStyleId.SPACE_GROTESK.name,
            dockStyle = DockStyle.PILL_SOLID.name,
            dockColumns = 4,
            drawerLayoutMode = DrawerLayoutMode.HORIZONTAL_PAGER.name,
            drawerColumns = 4,
            folderStyle = FolderStyle.ONE_UI_BOTTOM.name,
            searchBarStyle = SearchBarStyle.PILL_BOTTOM.name,
            surfaceBlurAlpha = 0.78f,
            widgetCornerRadiusDp = 26,
            animationSpeed = AnimationSpeed.SMOOTH.name
        )

        ExperienceId.SAMSUNG_ONE_UI -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = true,
            accentColorHex = 0xFF5D87FF,
            surfaceColorHex = 0xFF121626,
            cardColorHex = 0xFF1E243B,
            textColorHex = 0xFFF7F9FF,
            wallpaperType = WallpaperType.BUNDLED_ONEUI.name,
            wallpaperDim = 0.10f,
            gridColumns = 4,
            gridRows = 5,
            iconSizeDp = 54,
            iconSpacingDp = 12,
            iconShape = IconShape.SQUIRCLE.name,
            showIconLabels = true,
            monochromeIcons = false,
            fontStyle = FontStyleId.PLUS_JAKARTA.name,
            dockStyle = DockStyle.FLOATING_GLASS.name,
            dockColumns = 5,
            drawerLayoutMode = DrawerLayoutMode.HORIZONTAL_PAGER.name,
            drawerColumns = 4,
            folderStyle = FolderStyle.ONE_UI_BOTTOM.name,
            searchBarStyle = SearchBarStyle.PILL_BOTTOM.name,
            surfaceBlurAlpha = 0.72f,
            widgetCornerRadiusDp = 26,
            animationSpeed = AnimationSpeed.SMOOTH.name
        )

        ExperienceId.GOOGLE_PIXEL -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = false,
            accentColorHex = 0xFF5C7C66,
            surfaceColorHex = 0xFFF5F1EB,
            cardColorHex = 0xFFEDE6DC,
            textColorHex = 0xFF1E2420,
            wallpaperType = WallpaperType.BUNDLED_PIXEL.name,
            wallpaperDim = 0.04f,
            gridColumns = 4,
            gridRows = 5,
            iconSizeDp = 54,
            iconSpacingDp = 12,
            iconShape = IconShape.CIRCLE.name,
            showIconLabels = true,
            monochromeIcons = false,
            fontStyle = FontStyleId.PLUS_JAKARTA.name,
            dockStyle = DockStyle.MINIMAL_TRANSPARENT.name,
            dockColumns = 4,
            drawerLayoutMode = DrawerLayoutMode.VERTICAL_GRID.name,
            drawerColumns = 4,
            folderStyle = FolderStyle.ROUNDED_MODAL.name,
            searchBarStyle = SearchBarStyle.PILL_BOTTOM.name,
            surfaceBlurAlpha = 0.82f,
            widgetCornerRadiusDp = 28,
            animationSpeed = AnimationSpeed.STANDARD.name
        )

        ExperienceId.IOS_INSPIRED -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = true,
            accentColorHex = 0xFF0A84FF,
            surfaceColorHex = 0xFF141B2D,
            cardColorHex = 0xFF202B42,
            textColorHex = 0xFFFFFFFF,
            wallpaperType = WallpaperType.PROCEDURAL_IOS_GLASS.name,
            wallpaperDim = 0.06f,
            gridColumns = 4,
            gridRows = 6,
            iconSizeDp = 56,
            iconSpacingDp = 12,
            iconShape = IconShape.ROUNDED_SQUARE.name,
            showIconLabels = true,
            monochromeIcons = false,
            fontStyle = FontStyleId.PLUS_JAKARTA.name,
            dockStyle = DockStyle.FLOATING_GLASS.name,
            dockColumns = 4,
            drawerLayoutMode = DrawerLayoutMode.APP_LIBRARY_CATEGORIES.name,
            drawerColumns = 4,
            folderStyle = FolderStyle.GLASS_EXPANDED.name,
            searchBarStyle = SearchBarStyle.GLASS_FLOATING.name,
            surfaceBlurAlpha = 0.62f,
            widgetCornerRadiusDp = 24,
            animationSpeed = AnimationSpeed.SMOOTH.name
        )

        ExperienceId.GAMING_MODE -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = true,
            accentColorHex = 0xFFCCFF00,
            surfaceColorHex = 0xFF0B0E11,
            cardColorHex = 0xFF151B22,
            textColorHex = 0xFFF4FFE0,
            wallpaperType = WallpaperType.PROCEDURAL_GAMING_HUD.name,
            wallpaperDim = 0.08f,
            gridColumns = 5,
            gridRows = 5,
            iconSizeDp = 50,
            iconSpacingDp = 10,
            iconShape = IconShape.CUT_HEX.name,
            showIconLabels = true,
            monochromeIcons = false,
            fontStyle = FontStyleId.ORBITRON.name,
            dockStyle = DockStyle.TACTICAL_BAR.name,
            dockColumns = 5,
            drawerLayoutMode = DrawerLayoutMode.VERTICAL_GRID.name,
            drawerColumns = 5,
            folderStyle = FolderStyle.DOT_MATRIX_FRAME.name,
            searchBarStyle = SearchBarStyle.PILL_TOP.name,
            surfaceBlurAlpha = 0.84f,
            widgetCornerRadiusDp = 12,
            animationSpeed = AnimationSpeed.FAST.name
        )

        ExperienceId.CYBERPUNK_MODE -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = true,
            accentColorHex = 0xFF00F0FF,
            surfaceColorHex = 0xFF070812,
            cardColorHex = 0xFF121428,
            textColorHex = 0xFFE9FCFF,
            wallpaperType = WallpaperType.PROCEDURAL_CYBER_GRID.name,
            wallpaperDim = 0.06f,
            gridColumns = 4,
            gridRows = 5,
            iconSizeDp = 52,
            iconSpacingDp = 12,
            iconShape = IconShape.CUT_HEX.name,
            showIconLabels = true,
            monochromeIcons = false,
            fontStyle = FontStyleId.ORBITRON.name,
            dockStyle = DockStyle.TACTICAL_BAR.name,
            dockColumns = 4,
            drawerLayoutMode = DrawerLayoutMode.VERTICAL_GRID.name,
            drawerColumns = 4,
            folderStyle = FolderStyle.DOT_MATRIX_FRAME.name,
            searchBarStyle = SearchBarStyle.DOT_MATRIX_BAR.name,
            surfaceBlurAlpha = 0.78f,
            widgetCornerRadiusDp = 10,
            animationSpeed = AnimationSpeed.FAST.name
        )

        ExperienceId.MINIMAL_MODE -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = false,
            accentColorHex = 0xFF2B2D33,
            surfaceColorHex = 0xFFF7F5F0,
            cardColorHex = 0xFFECE8DF,
            textColorHex = 0xFF18191C,
            wallpaperType = WallpaperType.PROCEDURAL_MINIMAL_PAPER.name,
            wallpaperDim = 0.0f,
            gridColumns = 4,
            gridRows = 5,
            iconSizeDp = 48,
            iconSpacingDp = 16,
            iconShape = IconShape.CIRCLE.name,
            showIconLabels = false,
            monochromeIcons = true,
            fontStyle = FontStyleId.SPACE_GROTESK.name,
            dockStyle = DockStyle.MINIMAL_TRANSPARENT.name,
            dockColumns = 4,
            showDock = true,
            drawerLayoutMode = DrawerLayoutMode.ALPHABETICAL_LIST.name,
            drawerColumns = 3,
            folderStyle = FolderStyle.MINIMAL_LIST.name,
            searchBarStyle = SearchBarStyle.HIDDEN.name,
            surfaceBlurAlpha = 0.90f,
            widgetCornerRadiusDp = 18,
            animationSpeed = AnimationSpeed.SMOOTH.name
        )

        ExperienceId.AMOLED_MODE -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = true,
            accentColorHex = 0xFFFFFFFF,
            surfaceColorHex = 0xFF000000,
            cardColorHex = 0xFF0A0A0A,
            textColorHex = 0xFFFFFFFF,
            wallpaperType = WallpaperType.PROCEDURAL_AMOLED_PURE.name,
            wallpaperDim = 0.0f,
            gridColumns = 4,
            gridRows = 5,
            iconSizeDp = 52,
            iconSpacingDp = 14,
            iconShape = IconShape.CIRCLE.name,
            showIconLabels = true,
            monochromeIcons = true,
            fontStyle = FontStyleId.SPACE_GROTESK.name,
            dockStyle = DockStyle.MINIMAL_TRANSPARENT.name,
            dockColumns = 4,
            drawerLayoutMode = DrawerLayoutMode.ALPHABETICAL_LIST.name,
            drawerColumns = 4,
            folderStyle = FolderStyle.MINIMAL_LIST.name,
            searchBarStyle = SearchBarStyle.PILL_BOTTOM.name,
            surfaceBlurAlpha = 0.95f,
            widgetCornerRadiusDp = 22,
            animationSpeed = AnimationSpeed.FAST.name
        )

        ExperienceId.RETRO_MODE -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = true,
            accentColorHex = 0xFF33FF66,
            surfaceColorHex = 0xFF06100A,
            cardColorHex = 0xFF0C1F13,
            textColorHex = 0xFF9BFFB4,
            wallpaperType = WallpaperType.PROCEDURAL_RETRO_CRT.name,
            wallpaperDim = 0.05f,
            gridColumns = 4,
            gridRows = 5,
            iconSizeDp = 50,
            iconSpacingDp = 12,
            iconShape = IconShape.SQUARE.name,
            showIconLabels = true,
            monochromeIcons = false,
            fontStyle = FontStyleId.VT323.name,
            dockStyle = DockStyle.TACTICAL_BAR.name,
            dockColumns = 4,
            drawerLayoutMode = DrawerLayoutMode.ALPHABETICAL_LIST.name,
            drawerColumns = 4,
            folderStyle = FolderStyle.DOT_MATRIX_FRAME.name,
            searchBarStyle = SearchBarStyle.DOT_MATRIX_BAR.name,
            surfaceBlurAlpha = 0.88f,
            widgetCornerRadiusDp = 6,
            animationSpeed = AnimationSpeed.FAST.name
        )

        ExperienceId.CUSTOM_CREATOR -> ThemeDnaProfile(
            experienceId = id.name,
            displayName = id.title,
            tagline = id.subtitle,
            isDarkMode = true,
            accentColorHex = 0xFFFF2E4C,
            surfaceColorHex = 0xFF0D101B,
            cardColorHex = 0xFF171C2D,
            textColorHex = 0xFFF3F5FA,
            wallpaperType = WallpaperType.PROCEDURAL_CUSTOM_AURORA.name,
            wallpaperDim = 0.10f,
            gridColumns = 4,
            gridRows = 5,
            iconSizeDp = 54,
            iconSpacingDp = 12,
            iconShape = IconShape.TEARDROP.name,
            showIconLabels = true,
            monochromeIcons = false,
            fontStyle = FontStyleId.SPACE_GROTESK.name,
            dockStyle = DockStyle.FLOATING_GLASS.name,
            dockColumns = 4,
            drawerLayoutMode = DrawerLayoutMode.VERTICAL_GRID.name,
            drawerColumns = 4,
            folderStyle = FolderStyle.GLASS_EXPANDED.name,
            searchBarStyle = SearchBarStyle.GLASS_FLOATING.name,
            surfaceBlurAlpha = 0.74f,
            widgetCornerRadiusDp = 24,
            animationSpeed = AnimationSpeed.STANDARD.name
        )
    }
}
