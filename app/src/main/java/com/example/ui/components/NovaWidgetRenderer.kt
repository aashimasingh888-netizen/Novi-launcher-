package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.view.ViewGroup
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.core.widget.NativeWidgetHostManager
import com.example.domain.model.ClockWidgetStyle
import com.example.domain.model.CustomWidgetConfig
import com.example.domain.model.WidgetCategory
import com.example.ui.theme.fontFamilyFor
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

data class DeviceTelemetry(
    val batteryPct: Int,
    val isCharging: Boolean,
    val ramUsedPct: Float,
    val ramFreeMb: Long,
    val ramTotalMb: Long,
    val androidVersion: String,
    val deviceModel: String
)

@Composable
fun rememberDeviceTelemetry(): DeviceTelemetry {
    val context = LocalContext.current
    var telemetry by remember { mutableStateOf(readTelemetry(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            telemetry = readTelemetry(context)
            delay(15_000L)
        }
    }
    return telemetry
}

private fun readTelemetry(context: Context): DeviceTelemetry {
    val batteryIntent = runCatching {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }.getOrNull()
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 82) ?: 82
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val pct = ((level * 100f) / scale.coerceAtLeast(1)).toInt().coerceIn(0, 100)
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    am?.getMemoryInfo(memInfo)
    val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
    val freeMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
    val usedPct = ((totalMb - freeMb).toFloat() / totalMb.toFloat()).coerceIn(0.05f, 0.99f)

    return DeviceTelemetry(
        batteryPct = pct,
        isCharging = charging,
        ramUsedPct = usedPct,
        ramFreeMb = freeMb,
        ramTotalMb = totalMb,
        androidVersion = "Android ${Build.VERSION.RELEASE}",
        deviceModel = Build.MODEL ?: "Android"
    )
}

@Composable
fun NovaCustomWidgetCard(
    widget: CustomWidgetConfig,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(widget.showSeconds) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(if (widget.showSeconds) 1000L else 10_000L)
        }
    }

    val telemetry = rememberDeviceTelemetry()
    val shape = RoundedCornerShape(widget.cornerRadiusDp.dp)
    val fontFamily = fontFamilyFor(widget.fontStyle)
    val textColor = Color(widget.textColorHex)
    val accentColor = Color(widget.accentColorHex)
    val bgStart = Color(widget.bgColorHex).copy(alpha = widget.bgAlpha.coerceIn(0f, 1f))
    val bgEnd = Color(widget.gradientEndHex).copy(alpha = widget.bgAlpha.coerceIn(0f, 1f))
    val borderColor = Color(widget.borderColorHex)
    val category = runCatching { WidgetCategory.valueOf(widget.category) }.getOrDefault(WidgetCategory.CLOCK)
    val clockStyle = runCatching { ClockWidgetStyle.valueOf(widget.clockStyle) }.getOrDefault(ClockWidgetStyle.DOT_MATRIX)
    val align = when (widget.textAlign) {
        "CENTER" -> TextAlign.Center
        "END" -> TextAlign.End
        else -> TextAlign.Start
    }

    val heightDp = (widget.spanY.coerceIn(1, 4) * 74).dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp)
            .then(if (widget.hasShadow && widget.bgAlpha > 0.1f) Modifier.shadow(8.dp, shape, clip = false) else Modifier)
            .clip(shape)
            .background(Brush.linearGradient(listOf(bgStart, bgEnd)))
            .then(
                if (widget.borderWidthDp > 0f) Modifier.border(widget.borderWidthDp.dp, borderColor, shape)
                else Modifier
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(widget.paddingDp.coerceIn(8, 28).dp)
    ) {
        when (category) {
            WidgetCategory.CLOCK -> ClockWidgetContent(nowMs, clockStyle, widget, fontFamily, textColor, accentColor, telemetry)
            WidgetCategory.DATE -> DateAtGlanceContent(nowMs, fontFamily, textColor, accentColor, telemetry)
            WidgetCategory.WEATHER -> WeatherBriefContent(nowMs, fontFamily, textColor, accentColor)
            WidgetCategory.CALENDAR -> CalendarWidgetContent(nowMs, fontFamily, textColor, accentColor)
            WidgetCategory.BATTERY -> BatteryWidgetContent(telemetry, fontFamily, textColor, accentColor)
            WidgetCategory.MUSIC -> MusicWidgetContent(fontFamily, textColor, accentColor)
            WidgetCategory.PHOTOS -> PhotoWidgetContent(widget, fontFamily, textColor, accentColor)
            WidgetCategory.NOTES -> NotesWidgetContent(widget, fontFamily, textColor, accentColor)
            WidgetCategory.SYSTEM_INFO -> SystemInfoWidgetContent(telemetry, fontFamily, textColor, accentColor)
            WidgetCategory.PRODUCTIVITY -> ProductivityWidgetContent(widget, fontFamily, textColor, accentColor)
            WidgetCategory.GAMING -> GamingHudWidgetContent(nowMs, telemetry, fontFamily, textColor, accentColor)
            WidgetCategory.CUSTOM_TEXT -> CustomTextWidgetContent(widget, fontFamily, textColor, accentColor, align)
        }
    }
}

@Composable
private fun ClockWidgetContent(
    nowMs: Long,
    style: ClockWidgetStyle,
    widget: CustomWidgetConfig,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color,
    telemetry: DeviceTelemetry
) {
    val timePattern = if (widget.showSeconds) "HH:mm:ss" else "HH:mm"
    val timeStr = remember(nowMs, widget.showSeconds) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(nowMs))
    }
    val dateStr = remember(nowMs) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMs)).uppercase()
    }

    when (style) {
        ClockWidgetStyle.ANALOG_MINIMAL -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize()
            ) {
                AnalogClockDial(nowMs = nowMs, textColor = textColor, accentColor = accentColor, modifier = Modifier.size(86.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(timeStr, fontFamily = fontFamily, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = textColor)
                    Text(dateStr, fontFamily = fontFamily, fontSize = 11.sp, color = textColor.copy(alpha = 0.72f))
                    Spacer(Modifier.height(4.dp))
                    Text("BAT ${telemetry.batteryPct}%", fontFamily = fontFamily, fontSize = 10.sp, color = accentColor, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        ClockWidgetStyle.RETRO_TERMINAL -> {
            Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                Text("NOVA_OS // SYS.CLK", fontFamily = fontFamily, fontSize = 14.sp, color = accentColor)
                Text("> $timeStr", fontFamily = fontFamily, fontSize = 42.sp, color = textColor)
                Text("DATE: $dateStr   PWR: ${telemetry.batteryPct}%", fontFamily = fontFamily, fontSize = 14.sp, color = textColor.copy(alpha = 0.78f))
            }
        }

        else -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(verticalArrangement = Arrangement.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accentColor))
                        Spacer(Modifier.width(6.dp))
                        Text(dateStr, fontFamily = fontFamily, fontSize = 11.sp, letterSpacing = 1.4.sp, color = textColor.copy(alpha = 0.72f))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = timeStr,
                        fontFamily = fontFamily,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        letterSpacing = 1.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${telemetry.batteryPct}%", fontFamily = fontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = accentColor)
                    Text(if (telemetry.isCharging) "CHARGING" else "BATTERY", fontFamily = fontFamily, fontSize = 9.sp, letterSpacing = 1.sp, color = textColor.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun AnalogClockDial(nowMs: Long, textColor: Color, accentColor: Color, modifier: Modifier = Modifier) {
    val cal = remember(nowMs) { Calendar.getInstance().apply { timeInMillis = nowMs } }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)

    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = textColor.copy(alpha = 0.22f), radius = r - 2f, center = center, style = Stroke(width = 2.5f))
        for (i in 0..11) {
            val a = Math.toRadians((i * 30 - 90).toDouble())
            val inner = r - if (i % 3 == 0) 12f else 7f
            drawLine(
                color = if (i % 3 == 0) accentColor else textColor.copy(alpha = 0.45f),
                start = Offset(center.x + inner * cos(a).toFloat(), center.y + inner * sin(a).toFloat()),
                end = Offset(center.x + (r - 4f) * cos(a).toFloat(), center.y + (r - 4f) * sin(a).toFloat()),
                strokeWidth = if (i % 3 == 0) 3f else 1.5f
            )
        }
        val hourAngle = Math.toRadians(((hour + minute / 60.0) * 30.0 - 90.0))
        val minAngle = Math.toRadians((minute * 6.0 - 90.0))
        drawLine(
            color = textColor,
            start = center,
            end = Offset(center.x + r * 0.48f * cos(hourAngle).toFloat(), center.y + r * 0.48f * sin(hourAngle).toFloat()),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accentColor,
            start = center,
            end = Offset(center.x + r * 0.72f * cos(minAngle).toFloat(), center.y + r * 0.72f * sin(minAngle).toFloat()),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawCircle(color = accentColor, radius = 4.5f, center = center)
    }
}

@Composable
private fun DateAtGlanceContent(
    nowMs: Long,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color,
    telemetry: DeviceTelemetry
) {
    val dayStr = remember(nowMs) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(nowMs)) }
    val timeStr = remember(nowMs) { SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(nowMs)) }
    Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
        Text(dayStr, fontFamily = fontFamily, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, color = textColor)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.WbSunny, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("$timeStr  •  Battery ${telemetry.batteryPct}%", fontFamily = fontFamily, fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun WeatherBriefContent(
    nowMs: Long,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    val timeStr = remember(nowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs)) }
    val dateStr = remember(nowMs) { SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(nowMs)) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxSize()
    ) {
        Column {
            Text(timeStr, fontFamily = fontFamily, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text(dateStr, fontFamily = fontFamily, fontSize = 13.sp, color = textColor.copy(alpha = 0.72f))
        }
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WbSunny, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(6.dp))
                Text("22°", fontFamily = fontFamily, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = textColor)
            }
            Text("Clear Sky • Local", fontFamily = fontFamily, fontSize = 11.sp, color = textColor.copy(alpha = 0.68f))
        }
    }
}

@Composable
private fun CalendarWidgetContent(
    nowMs: Long,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    val monthStr = remember(nowMs) { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(nowMs)).uppercase() }
    val dayNum = remember(nowMs) { SimpleDateFormat("dd", Locale.getDefault()).format(Date(nowMs)) }
    val dayName = remember(nowMs) { SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(nowMs)) }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(accentColor.copy(alpha = 0.22f))
        ) {
            Text(dayNum, fontFamily = fontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = accentColor)
            Text(dayName.take(3).uppercase(), fontFamily = fontFamily, fontSize = 10.sp, color = textColor)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(monthStr, fontFamily = fontFamily, fontSize = 11.sp, color = accentColor, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(4.dp))
            Text(dayName, fontFamily = fontFamily, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = textColor)
            Text("Your schedule is clear today", fontFamily = fontFamily, fontSize = 12.sp, color = textColor.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun BatteryWidgetContent(
    telemetry: DeviceTelemetry,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (telemetry.isCharging) "Charging" else "Device Power",
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )
            }
            Text("${telemetry.batteryPct}%", fontFamily = fontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = accentColor)
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { telemetry.batteryPct / 100f },
            color = accentColor,
            trackColor = textColor.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
        )
    }
}

@Composable
private fun MusicWidgetContent(
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    var playing by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxSize()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(accentColor.copy(alpha = 0.22f))
            ) {
                Icon(
                    if (playing) Icons.Default.GraphicEq else Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = accentColor
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Media Deck", fontFamily = fontFamily, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = textColor, maxLines = 1)
                Text(if (playing) "Ambient Focus • Playing" else "Tap play for quick deck", fontFamily = fontFamily, fontSize = 11.sp, color = textColor.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = textColor.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentColor)
                    .clickable { playing = !playing }
            ) {
                Text(if (playing) "II" else "▶", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = textColor.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun PhotoWidgetContent(
    widget: CustomWidgetConfig,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    if (!widget.photoUri.isNullOrBlank()) {
        AsyncImage(
            model = widget.photoUri,
            contentDescription = widget.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape((widget.cornerRadiusDp - 4).coerceAtLeast(4).dp))
        )
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(Icons.Default.Photo, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text(widget.title, fontFamily = fontFamily, fontSize = 13.sp, color = textColor, fontWeight = FontWeight.Medium)
            Text("Edit in Widget Studio to pick photo", fontFamily = fontFamily, fontSize = 11.sp, color = textColor.copy(alpha = 0.65f))
        }
    }
}

@Composable
private fun NotesWidgetContent(
    widget: CustomWidgetConfig,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    Column(verticalArrangement = Arrangement.Top, modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.StickyNote2, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(widget.title, fontFamily = fontFamily, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = accentColor)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = widget.noteContent,
            fontFamily = fontFamily,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = textColor.copy(alpha = 0.9f),
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SystemInfoWidgetContent(
    telemetry: DeviceTelemetry,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Memory, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(telemetry.deviceModel.uppercase(), fontFamily = fontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accentColor)
            }
            Text(telemetry.androidVersion, fontFamily = fontFamily, fontSize = 11.sp, color = textColor.copy(alpha = 0.72f))
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("RAM FREE", fontFamily = fontFamily, fontSize = 9.sp, color = textColor.copy(alpha = 0.6f))
                Text("${telemetry.ramFreeMb} MB", fontFamily = fontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("BATTERY", fontFamily = fontFamily, fontSize = 9.sp, color = textColor.copy(alpha = 0.6f))
                Text("${telemetry.batteryPct}%", fontFamily = fontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = accentColor)
            }
        }
        LinearProgressIndicator(
            progress = { telemetry.ramUsedPct },
            color = accentColor,
            trackColor = textColor.copy(alpha = 0.14f),
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
        )
    }
}

@Composable
private fun ProductivityWidgetContent(
    widget: CustomWidgetConfig,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    var doneCount by remember { mutableIntStateOf(1) }
    val lines = remember(widget.noteContent) {
        widget.noteContent.lines().filter { it.isNotBlank() }.take(3)
    }
    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(widget.title, fontFamily = fontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text("$doneCount/${lines.size.coerceAtLeast(1)} DONE", fontFamily = fontFamily, fontSize = 10.sp, color = accentColor, fontWeight = FontWeight.Bold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            lines.forEachIndexed { idx, line ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { doneCount = ((idx + 1) % (lines.size + 1)) }
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (idx < doneCount) accentColor else textColor.copy(alpha = 0.3f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = line.trimStart('•', '-', ' '),
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                        color = textColor.copy(alpha = if (idx < doneCount) 0.55f else 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GamingHudWidgetContent(
    nowMs: Long,
    telemetry: DeviceTelemetry,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    val timeStr = remember(nowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs)) }
    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Speed, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("NOVA // PERFORMANCE HUD", fontFamily = fontFamily, fontSize = 10.sp, color = accentColor, fontWeight = FontWeight.Bold)
            }
            Text(timeStr, fontFamily = fontFamily, fontSize = 14.sp, color = textColor, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            HudMetricChip("PWR", "${telemetry.batteryPct}%", fontFamily, textColor, accentColor)
            HudMetricChip("RAM", "${(telemetry.ramUsedPct * 100).toInt()}%", fontFamily, textColor, accentColor)
            HudMetricChip("MODE", "BOOST", fontFamily, textColor, accentColor)
        }
    }
}

@Composable
private fun HudMetricChip(
    label: String,
    value: String,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, fontFamily = fontFamily, fontSize = 9.sp, color = accentColor)
        Text(value, fontFamily = fontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}

@Composable
private fun CustomTextWidgetContent(
    widget: CustomWidgetConfig,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color,
    accentColor: Color,
    align: TextAlign
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = when (align) {
            TextAlign.Center -> Alignment.CenterHorizontally
            TextAlign.End -> Alignment.End
            else -> Alignment.Start
        },
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = widget.title.uppercase(),
            fontFamily = fontFamily,
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
            color = accentColor,
            textAlign = align
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = widget.customText,
            fontFamily = fontFamily,
            fontSize = widget.fontSizeSp.coerceIn(12, 34).sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            textAlign = align,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun NativeAndroidWidgetCard(
    appWidgetId: Int,
    spanY: Int,
    cornerRadiusDp: Int,
    widgetHostManager: NativeWidgetHostManager,
    modifier: Modifier = Modifier
) {
    val heightDp = (spanY.coerceIn(1, 4) * 84).dp
    val shape = RoundedCornerShape(cornerRadiusDp.dp)
    val providerInfo = remember(appWidgetId) { widgetHostManager.getProviderInfo(appWidgetId) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.18f))
    ) {
        if (providerInfo != null) {
            AndroidView(
                factory = { ctx ->
                    widgetHostManager.createHostView(ctx, appWidgetId, 320, heightDp.value.toInt())?.apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    } ?: android.widget.TextView(ctx).apply {
                        text = "Widget unavailable"
                        setTextColor(android.graphics.Color.WHITE)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Native Widget Slot (#$appWidgetId)",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }
    }
}
