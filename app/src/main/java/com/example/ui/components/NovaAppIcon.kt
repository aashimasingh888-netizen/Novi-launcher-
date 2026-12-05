package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.launcher.PackageRepository
import com.example.domain.model.CustomIconOverride
import com.example.domain.model.InstalledApp
import com.example.domain.model.ThemeDnaProfile
import com.example.domain.model.shapeForIcon
import com.example.ui.theme.fontFamilyFor
import java.util.concurrent.ConcurrentHashMap

private object IconBitmapCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun getOrConvert(key: String, drawable: Drawable?, sizePx: Int = 144): ImageBitmap? {
        if (drawable == null) return null
        cache[key]?.let { return it }
        val bmp = drawableToBitmap(drawable, sizePx) ?: return null
        val imageBmp = bmp.asImageBitmap()
        if (cache.size > 240) cache.clear()
        cache[key] = imageBmp
        return imageBmp
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap? {
        return runCatching {
            if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
                return drawable.bitmap
            }
            val w = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(sizePx) ?: sizePx
            val h = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(sizePx) ?: sizePx
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        }.getOrNull()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NovaAppIconTile(
    app: InstalledApp,
    profile: ThemeDnaProfile,
    customOverride: CustomIconOverride?,
    packageRepository: PackageRepository?,
    showLabel: Boolean = profile.showIconLabels,
    sizeDp: Dp = profile.iconSizeDp.dp,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleAnim by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 520f),
        label = "icon_press"
    )

    val label = customOverride?.customLabel?.takeIf { it.isNotBlank() } ?: app.label
    val iconShape = shapeForIcon(customOverride?.iconShapeOverride ?: profile.iconShape)
    val fontFamily = fontFamilyFor(profile.fontStyle)
    val textColor = Color(profile.textColorHex)
    val accentColor = Color(profile.accentColorHex)

    val resolvedBitmap = remember(app.packageName, profile.activeIconPackPackage, app.icon) {
        val packDrawable = if (!profile.activeIconPackPackage.isNullOrBlank() && packageRepository != null) {
            packageRepository.loadIconFromPack(profile.activeIconPackPackage, app.packageName, app.activityName)
        } else null
        val targetDrawable = packDrawable ?: app.icon
        val key = "${app.packageName}_${profile.activeIconPackPackage ?: "sys"}"
        IconBitmapCache.getOrConvert(key, targetDrawable)
    }

    val colorFilter = remember(profile.monochromeIcons, customOverride?.tintColorHex) {
        val tint = customOverride?.tintColorHex ?: 0L
        when {
            tint != 0L -> ColorFilter.tint(Color(tint))
            profile.monochromeIcons -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            else -> null
        }
    }

    val hasCustomBg = (customOverride?.backgroundColorHex ?: 0L) != 0L
    val bgModifier = when {
        hasCustomBg -> {
            val start = Color(customOverride!!.backgroundColorHex)
            val end = if (customOverride.gradientEndHex != 0L) Color(customOverride.gradientEndHex) else start
            Modifier.background(Brush.linearGradient(listOf(start, end)), iconShape)
        }
        profile.monochromeIcons -> Modifier.background(Color(profile.cardColorHex).copy(alpha = 0.88f), iconShape)
        else -> Modifier.background(Color.White.copy(alpha = if (profile.isDarkMode) 0.10f else 0.55f), iconShape)
    }

    val borderColor = if (profile.monochromeIcons) {
        accentColor.copy(alpha = 0.28f)
    } else {
        Color.White.copy(alpha = if (profile.isDarkMode) 0.16f else 0.45f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .widthIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scaleAnim
                scaleY = scaleAnim
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("app_tile_${app.packageName}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(sizeDp)
                .clip(iconShape)
                .then(bgModifier)
                .border(width = 0.8.dp, color = borderColor, shape = iconShape)
        ) {
            val iconScale = customOverride?.iconScale?.coerceIn(0.55f, 1.35f) ?: 1.0f
            if (!customOverride?.imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = customOverride?.imageUri,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                )
            } else if (resolvedBitmap != null) {
                Image(
                    bitmap = resolvedBitmap,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (hasCustomBg || profile.monochromeIcons) 6.dp else 0.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                )
            } else {
                Text(
                    text = label.take(2).uppercase(),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = accentColor
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = label,
                fontFamily = fontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = sizeDp + 18.dp)
            )
        }
    }
}

@Composable
fun MiniAppIconBadge(
    app: InstalledApp,
    sizeDp: Dp = 20.dp,
    monochrome: Boolean = false
) {
    val bmp = remember(app.packageName, app.icon) {
        IconBitmapCache.getOrConvert("mini_${app.packageName}", app.icon, 72)
    }
    val filter = remember(monochrome) {
        if (monochrome) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
    }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = app.label,
            contentScale = ContentScale.Crop,
            colorFilter = filter,
            modifier = Modifier
                .size(sizeDp)
                .clip(shapeForIcon("ROUNDED_SQUARE"))
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(sizeDp)
                .clip(shapeForIcon("CIRCLE"))
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            Text(text = app.label.take(1).uppercase(), fontSize = 9.sp, color = Color.White)
        }
    }
}
