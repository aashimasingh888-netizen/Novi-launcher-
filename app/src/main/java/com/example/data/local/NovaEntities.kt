package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.CustomIconOverride
import com.example.domain.model.CustomWidgetConfig
import com.example.domain.model.FolderData
import com.example.domain.model.HomePlacement
import com.example.domain.model.ThemeDnaProfile

@Entity(tableName = "theme_dna_profiles")
data class ThemeDnaEntity(
    @PrimaryKey val experienceId: String,
    val displayName: String,
    val tagline: String,
    val isDarkMode: Boolean,
    val accentColorHex: Long,
    val surfaceColorHex: Long,
    val cardColorHex: Long,
    val textColorHex: Long,
    val wallpaperType: String,
    val customWallpaperUri: String?,
    val wallpaperScale: Float,
    val wallpaperParallax: Boolean,
    val wallpaperDim: Float,
    val gridColumns: Int,
    val gridRows: Int,
    val iconSizeDp: Int,
    val iconSpacingDp: Int,
    val iconShape: String,
    val showIconLabels: Boolean,
    val monochromeIcons: Boolean,
    val activeIconPackPackage: String?,
    val fontStyle: String,
    val dockStyle: String,
    val dockColumns: Int,
    val showDock: Boolean,
    val drawerLayoutMode: String,
    val drawerColumns: Int,
    val showRecentApps: Boolean,
    val folderStyle: String,
    val searchBarStyle: String,
    val surfaceBlurAlpha: Float,
    val widgetCornerRadiusDp: Int,
    val animationSpeed: String,
    val customAnimationScale: Float,
    val gestureSwipeUp: String,
    val gestureSwipeDown: String,
    val gestureDoubleTap: String,
    val gesturePinch: String,
    val gestureTwoFingerSwipeUp: String,
    val homePageCount: Int
)

fun ThemeDnaEntity.toModel() = ThemeDnaProfile(
    experienceId = experienceId,
    displayName = displayName,
    tagline = tagline,
    isDarkMode = isDarkMode,
    accentColorHex = accentColorHex,
    surfaceColorHex = surfaceColorHex,
    cardColorHex = cardColorHex,
    textColorHex = textColorHex,
    wallpaperType = wallpaperType,
    customWallpaperUri = customWallpaperUri,
    wallpaperScale = wallpaperScale,
    wallpaperParallax = wallpaperParallax,
    wallpaperDim = wallpaperDim,
    gridColumns = gridColumns,
    gridRows = gridRows,
    iconSizeDp = iconSizeDp,
    iconSpacingDp = iconSpacingDp,
    iconShape = iconShape,
    showIconLabels = showIconLabels,
    monochromeIcons = monochromeIcons,
    activeIconPackPackage = activeIconPackPackage,
    fontStyle = fontStyle,
    dockStyle = dockStyle,
    dockColumns = dockColumns,
    showDock = showDock,
    drawerLayoutMode = drawerLayoutMode,
    drawerColumns = drawerColumns,
    showRecentApps = showRecentApps,
    folderStyle = folderStyle,
    searchBarStyle = searchBarStyle,
    surfaceBlurAlpha = surfaceBlurAlpha,
    widgetCornerRadiusDp = widgetCornerRadiusDp,
    animationSpeed = animationSpeed,
    customAnimationScale = customAnimationScale,
    gestureSwipeUp = gestureSwipeUp,
    gestureSwipeDown = gestureSwipeDown,
    gestureDoubleTap = gestureDoubleTap,
    gesturePinch = gesturePinch,
    gestureTwoFingerSwipeUp = gestureTwoFingerSwipeUp,
    homePageCount = homePageCount
)

fun ThemeDnaProfile.toEntity() = ThemeDnaEntity(
    experienceId = experienceId,
    displayName = displayName,
    tagline = tagline,
    isDarkMode = isDarkMode,
    accentColorHex = accentColorHex,
    surfaceColorHex = surfaceColorHex,
    cardColorHex = cardColorHex,
    textColorHex = textColorHex,
    wallpaperType = wallpaperType,
    customWallpaperUri = customWallpaperUri,
    wallpaperScale = wallpaperScale,
    wallpaperParallax = wallpaperParallax,
    wallpaperDim = wallpaperDim,
    gridColumns = gridColumns,
    gridRows = gridRows,
    iconSizeDp = iconSizeDp,
    iconSpacingDp = iconSpacingDp,
    iconShape = iconShape,
    showIconLabels = showIconLabels,
    monochromeIcons = monochromeIcons,
    activeIconPackPackage = activeIconPackPackage,
    fontStyle = fontStyle,
    dockStyle = dockStyle,
    dockColumns = dockColumns,
    showDock = showDock,
    drawerLayoutMode = drawerLayoutMode,
    drawerColumns = drawerColumns,
    showRecentApps = showRecentApps,
    folderStyle = folderStyle,
    searchBarStyle = searchBarStyle,
    surfaceBlurAlpha = surfaceBlurAlpha,
    widgetCornerRadiusDp = widgetCornerRadiusDp,
    animationSpeed = animationSpeed,
    customAnimationScale = customAnimationScale,
    gestureSwipeUp = gestureSwipeUp,
    gestureSwipeDown = gestureSwipeDown,
    gestureDoubleTap = gestureDoubleTap,
    gesturePinch = gesturePinch,
    gestureTwoFingerSwipeUp = gestureTwoFingerSwipeUp,
    homePageCount = homePageCount
)

@Entity(tableName = "home_placements")
data class HomePlacementEntity(
    @PrimaryKey val id: String,
    val experienceId: String,
    val pageIndex: Int,
    val orderIndex: Int,
    val itemType: String,
    val packageName: String?,
    val folderId: String?,
    val customWidgetId: String?,
    val appWidgetId: Int,
    val spanX: Int,
    val spanY: Int,
    val isInDock: Boolean
)

fun HomePlacementEntity.toModel() = HomePlacement(
    id = id,
    experienceId = experienceId,
    pageIndex = pageIndex,
    orderIndex = orderIndex,
    itemType = itemType,
    packageName = packageName,
    folderId = folderId,
    customWidgetId = customWidgetId,
    appWidgetId = appWidgetId,
    spanX = spanX,
    spanY = spanY,
    isInDock = isInDock
)

fun HomePlacement.toEntity() = HomePlacementEntity(
    id = id,
    experienceId = experienceId,
    pageIndex = pageIndex,
    orderIndex = orderIndex,
    itemType = itemType,
    packageName = packageName,
    folderId = folderId,
    customWidgetId = customWidgetId,
    appWidgetId = appWidgetId,
    spanX = spanX,
    spanY = spanY,
    isInDock = isInDock
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val experienceId: String,
    val title: String,
    val accentColorHex: Long,
    val packagesCsv: String
)

fun FolderEntity.toModel() = FolderData(
    id = id,
    experienceId = experienceId,
    title = title,
    accentColorHex = accentColorHex,
    packages = packagesCsv.split("|").filter { it.isNotBlank() }
)

fun FolderData.toEntity() = FolderEntity(
    id = id,
    experienceId = experienceId,
    title = title,
    accentColorHex = accentColorHex,
    packagesCsv = packages.distinct().joinToString("|")
)

@Entity(tableName = "custom_icons")
data class CustomIconEntity(
    @PrimaryKey val packageName: String,
    val customLabel: String?,
    val imageUri: String?,
    val backgroundColorHex: Long,
    val gradientEndHex: Long,
    val iconShapeOverride: String?,
    val cornerRadiusDp: Int,
    val iconScale: Float,
    val tintColorHex: Long,
    val collectionName: String
)

fun CustomIconEntity.toModel() = CustomIconOverride(
    packageName = packageName,
    customLabel = customLabel,
    imageUri = imageUri,
    backgroundColorHex = backgroundColorHex,
    gradientEndHex = gradientEndHex,
    iconShapeOverride = iconShapeOverride,
    cornerRadiusDp = cornerRadiusDp,
    iconScale = iconScale,
    tintColorHex = tintColorHex,
    collectionName = collectionName
)

fun CustomIconOverride.toEntity() = CustomIconEntity(
    packageName = packageName,
    customLabel = customLabel,
    imageUri = imageUri,
    backgroundColorHex = backgroundColorHex,
    gradientEndHex = gradientEndHex,
    iconShapeOverride = iconShapeOverride,
    cornerRadiusDp = cornerRadiusDp,
    iconScale = iconScale,
    tintColorHex = tintColorHex,
    collectionName = collectionName
)

@Entity(tableName = "custom_widgets")
data class CustomWidgetEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val clockStyle: String,
    val customText: String,
    val noteContent: String,
    val photoUri: String?,
    val bgColorHex: Long,
    val gradientEndHex: Long,
    val bgAlpha: Float,
    val cornerRadiusDp: Int,
    val borderWidthDp: Float,
    val borderColorHex: Long,
    val hasShadow: Boolean,
    val fontStyle: String,
    val fontSizeSp: Int,
    val textColorHex: Long,
    val accentColorHex: Long,
    val textAlign: String,
    val spanX: Int,
    val spanY: Int,
    val showSeconds: Boolean,
    val paddingDp: Int
)

fun CustomWidgetEntity.toModel() = CustomWidgetConfig(
    id = id,
    title = title,
    category = category,
    clockStyle = clockStyle,
    customText = customText,
    noteContent = noteContent,
    photoUri = photoUri,
    bgColorHex = bgColorHex,
    gradientEndHex = gradientEndHex,
    bgAlpha = bgAlpha,
    cornerRadiusDp = cornerRadiusDp,
    borderWidthDp = borderWidthDp,
    borderColorHex = borderColorHex,
    hasShadow = hasShadow,
    fontStyle = fontStyle,
    fontSizeSp = fontSizeSp,
    textColorHex = textColorHex,
    accentColorHex = accentColorHex,
    textAlign = textAlign,
    spanX = spanX,
    spanY = spanY,
    showSeconds = showSeconds,
    paddingDp = paddingDp
)

fun CustomWidgetConfig.toEntity() = CustomWidgetEntity(
    id = id,
    title = title,
    category = category,
    clockStyle = clockStyle,
    customText = customText,
    noteContent = noteContent,
    photoUri = photoUri,
    bgColorHex = bgColorHex,
    gradientEndHex = gradientEndHex,
    bgAlpha = bgAlpha,
    cornerRadiusDp = cornerRadiusDp,
    borderWidthDp = borderWidthDp,
    borderColorHex = borderColorHex,
    hasShadow = hasShadow,
    fontStyle = fontStyle,
    fontSizeSp = fontSizeSp,
    textColorHex = textColorHex,
    accentColorHex = accentColorHex,
    textAlign = textAlign,
    spanX = spanX,
    spanY = spanY,
    showSeconds = showSeconds,
    paddingDp = paddingDp
)

@Entity(tableName = "app_usage")
data class AppUsageEntity(
    @PrimaryKey val packageName: String,
    val isHidden: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L,
    val customCategory: String? = null
)
