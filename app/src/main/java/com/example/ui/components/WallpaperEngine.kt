package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.ThemeDnaProfile
import com.example.domain.model.WallpaperType
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NovaWallpaperBackground(
    profile: ThemeDnaProfile,
    parallaxOffsetFraction: Float = 0f,
    modifier: Modifier = Modifier
) {
    val wallType = runCatching { WallpaperType.valueOf(profile.wallpaperType) }
        .getOrDefault(WallpaperType.BUNDLED_NOTHING)
    val scale = profile.wallpaperScale.coerceIn(1.0f, 1.8f)
    val parallaxX = if (profile.wallpaperParallax) parallaxOffsetFraction * -42f else 0f

    Box(modifier = modifier.fillMaxSize()) {
        when (wallType) {
            WallpaperType.SYSTEM_LIVE -> {
                // Transparent to reveal Android's real live system wallpaper (windowShowWallpaper=true)
                Box(modifier = Modifier.fillMaxSize())
            }

            WallpaperType.USER_PHOTO -> {
                if (!profile.customWallpaperUri.isNullOrBlank()) {
                    AsyncImage(
                        model = profile.customWallpaperUri,
                        contentDescription = "Custom wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = parallaxX
                            }
                    )
                } else {
                    ProceduralWallpaperCanvas(WallpaperType.PROCEDURAL_CUSTOM_AURORA, parallaxX, profile.isDarkMode)
                }
            }

            WallpaperType.BUNDLED_NOTHING,
            WallpaperType.BUNDLED_ONEUI,
            WallpaperType.BUNDLED_PIXEL -> {
                val resId = when (wallType) {
                    WallpaperType.BUNDLED_NOTHING -> R.drawable.img_wall_nothing_1796467161265
                    WallpaperType.BUNDLED_ONEUI -> R.drawable.img_wall_oneui_1796467163319
                    else -> R.drawable.img_wall_pixel_1796467162182
                }
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = wallType.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = parallaxX
                        }
                )
            }

            else -> {
                ProceduralWallpaperCanvas(
                    wallType = wallType,
                    parallaxX = parallaxX,
                    isDarkMode = profile.isDarkMode,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                )
            }
        }

        // Optional adaptive dim scrim for crisp icon legibility
        if (profile.wallpaperDim > 0.01f && wallType != WallpaperType.SYSTEM_LIVE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = profile.wallpaperDim.coerceIn(0f, 0.85f)))
            )
        }
    }
}

@Composable
private fun ProceduralWallpaperCanvas(
    wallType: WallpaperType,
    parallaxX: Float,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val shift = parallaxX * 1.4f

        when (wallType) {
            WallpaperType.PROCEDURAL_IOS_GLASS -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        if (isDarkMode) listOf(Color(0xFF0A1428), Color(0xFF15294E), Color(0xFF1E1B3A), Color(0xFF0B0E18))
                        else listOf(Color(0xFFE0EEFF), Color(0xFFF3E7FF), Color(0xFFFFEFE6))
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x8838BDF8), Color.Transparent),
                        center = Offset(w * 0.22f + shift, h * 0.25f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.22f + shift, h * 0.25f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x77A855F7), Color.Transparent),
                        center = Offset(w * 0.82f - shift, h * 0.58f),
                        radius = w * 0.75f
                    ),
                    radius = w * 0.75f,
                    center = Offset(w * 0.82f - shift, h * 0.58f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55FB7185), Color.Transparent),
                        center = Offset(w * 0.35f + shift, h * 0.82f),
                        radius = w * 0.6f
                    ),
                    radius = w * 0.6f,
                    center = Offset(w * 0.35f + shift, h * 0.82f)
                )
            }

            WallpaperType.PROCEDURAL_HYBRID_DOT -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0D0F14), Color(0xFF171B24), Color(0xFF0E1016))
                    )
                )
                val step = 36f
                var y = 24f
                while (y < h) {
                    var x = 24f + (shift % step)
                    while (x < w) {
                        val distFromCenter = kotlin.math.abs(x - w * 0.5f) / w
                        drawCircle(
                            color = Color.White.copy(alpha = (0.14f - distFromCenter * 0.10f).coerceAtLeast(0.03f)),
                            radius = 1.6f,
                            center = Offset(x, y)
                        )
                        x += step
                    }
                    y += step
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x44FF3B30), Color.Transparent),
                        center = Offset(w * 0.85f + shift, h * 0.18f),
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = Offset(w * 0.85f + shift, h * 0.18f)
                )
            }

            WallpaperType.PROCEDURAL_GAMING_HUD -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF080B0E), Color(0xFF10181F), Color(0xFF070A0D))
                    )
                )
                val hexR = 64f
                val dx = hexR * 1.65f
                val dy = hexR * 1.45f
                var row = 0
                var y = -hexR
                while (y < h + hexR) {
                    var x = (if (row % 2 == 0) 0f else dx / 2f) + shift * 0.5f
                    while (x < w + hexR) {
                        val path = Path()
                        for (i in 0..5) {
                            val angle = Math.toRadians((60 * i - 30).toDouble())
                            val px = x + hexR * 0.82f * cos(angle).toFloat()
                            val py = y + hexR * 0.82f * sin(angle).toFloat()
                            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        path.close()
                        drawPath(path, Color(0x16CCFF00), style = Stroke(width = 1.4f))
                        x += dx
                    }
                    y += dy
                    row++
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x33CCFF00), Color.Transparent),
                        center = Offset(w * 0.5f + shift, h * 0.12f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.5f + shift, h * 0.12f)
                )
            }

            WallpaperType.PROCEDURAL_CYBER_GRID -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF050610), Color(0xFF0D0D24), Color(0xFF070612))
                    )
                )
                // Diagonal geometric neon prisms (no icons!)
                val cyan = Color(0xFF00F0FF)
                val magenta = Color(0xFFFF006E)
                for (i in 0..6) {
                    val yStart = h * (0.12f + i * 0.13f)
                    drawLine(
                        color = if (i % 2 == 0) cyan.copy(alpha = 0.28f) else magenta.copy(alpha = 0.25f),
                        start = Offset(0f, yStart + shift * 0.4f),
                        end = Offset(w, yStart - w * 0.35f + shift * 0.4f),
                        strokeWidth = 2.2f
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(cyan.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(w * 0.12f + shift, h * 0.32f),
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = Offset(w * 0.12f + shift, h * 0.32f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(magenta.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(w * 0.90f - shift, h * 0.74f),
                        radius = w * 0.70f
                    ),
                    radius = w * 0.70f,
                    center = Offset(w * 0.90f - shift, h * 0.74f)
                )
            }

            WallpaperType.PROCEDURAL_MINIMAL_PAPER -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        if (isDarkMode) listOf(Color(0xFF141518), Color(0xFF1C1E22))
                        else listOf(Color(0xFFF8F6F1), Color(0xFFEDE8DF))
                    )
                )
                drawCircle(
                    color = if (isDarkMode) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.035f),
                    radius = w * 0.58f,
                    center = Offset(w * 0.82f + shift, h * 0.22f)
                )
                drawCircle(
                    color = if (isDarkMode) Color.White.copy(alpha = 0.03f) else Color.Black.copy(alpha = 0.025f),
                    radius = w * 0.48f,
                    center = Offset(w * 0.15f - shift, h * 0.78f)
                )
            }

            WallpaperType.PROCEDURAL_AMOLED_PURE -> {
                drawRect(Color.Black)
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(w * 0.15f, h * 0.5f),
                    end = Offset(w * 0.85f, h * 0.5f),
                    strokeWidth = 1f
                )
            }

            WallpaperType.PROCEDURAL_RETRO_CRT -> {
                drawRect(Color(0xFF040D07))
                var y = 0f
                while (y < h) {
                    drawLine(
                        color = Color(0x1433FF66),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                    y += 8f
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2833FF66), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.35f),
                        radius = w * 0.8f
                    ),
                    radius = w * 0.8f,
                    center = Offset(w * 0.5f, h * 0.35f)
                )
            }

            else -> {
                // PROCEDURAL_CUSTOM_AURORA
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF0A0D18), Color(0xFF141B30), Color(0xFF090B12))
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55FF2E4C), Color.Transparent),
                        center = Offset(w * 0.78f + shift, h * 0.24f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.78f + shift, h * 0.24f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x4400E5FF), Color.Transparent),
                        center = Offset(w * 0.20f - shift, h * 0.72f),
                        radius = w * 0.74f
                    ),
                    radius = w * 0.74f,
                    center = Offset(w * 0.20f - shift, h * 0.72f)
                )
            }
        }
    }
}
