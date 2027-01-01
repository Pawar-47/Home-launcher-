package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.NoteTask
import com.example.data.WidgetItem
import com.example.data.WidgetSize
import com.example.data.WidgetType
import com.example.ui.LauncherTimeInfo
import com.example.ui.theme.CalendarRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunGlowOrange
import com.example.ui.theme.SunYellow
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.WeatherBlueBottom
import com.example.ui.theme.WeatherBlueTop
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val photoWidgetDrawables = listOf(
    R.drawable.img_photo_mountain_lake,
    R.drawable.img_photo_coastal_cliff,
    R.drawable.img_photo_valley_sunset
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherWidgetCard(
    widget: WidgetItem,
    timeInfo: LauncherTimeInfo,
    noteTasks: List<NoteTask>,
    batteryPercent: Int,
    isEditMode: Boolean,
    canMovePrev: Boolean,
    canMoveNext: Boolean,
    cardHeight: Dp,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onResize: (WidgetSize) -> Unit,
    onMovePrev: () -> Unit,
    onMoveNext: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (isEditMode) 4.dp else 0.dp, start = if (isEditMode) 4.dp else 0.dp)
                .shadow(
                    elevation = if (isEditMode) 14.dp else 10.dp,
                    shape = shape,
                    ambientColor = Color(0x55000000),
                    spotColor = Color(0x66000000)
                )
                .clip(shape)
                .then(
                    if (isEditMode) Modifier.border(1.5.dp, Color(0x99FFFFFF), shape)
                    else Modifier
                )
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongPress
                )
                .testTag("widget_${widget.type.name.lowercase()}_${widget.size.shortLabel.lowercase()}")
        ) {
            when (widget.type) {
                WidgetType.ANALOG_CLOCK -> AnalogClockWidgetContent(widget.size, timeInfo)
                WidgetType.WEATHER -> WeatherWidgetContent(widget)
                WidgetType.CALENDAR -> CalendarWidgetContent(widget, timeInfo)
                WidgetType.PHOTOS -> PhotosWidgetContent(widget)
                WidgetType.BATTERY -> BatteryWidgetContent(widget.size, batteryPercent)
                WidgetType.QUICK_NOTES -> QuickNotesWidgetContent(widget.size, noteTasks)
                WidgetType.REMINDERS -> RemindersWidgetContent(widget.size, noteTasks)
            }
        }

        // Authentic Edit Mode controls: Remove badge + Move arrows + instant S/M/L Resize pill
        if (isEditMode) {
            // Top-left Remove badge keeping 48dp touch area without covering widget center
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-10).dp, y = (-10).dp)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onRemove)
                    .testTag("remove_widget_${widget.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xF01F2937))
                        .border(1.2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove ${widget.type.displayName} widget",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            // Bottom floating move + resize toolbar
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp, start = 6.dp, end = 6.dp)
                    .clip(CircleShape)
                    .background(Color(0xDD111827))
                    .border(1.dp, Color(0x55FFFFFF), CircleShape)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (canMovePrev) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onMovePrev)
                            .testTag("move_widget_prev_${widget.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Move widget earlier",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                WidgetSize.entries.forEach { sizeOption ->
                    val selected = widget.size == sizeOption
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (selected) SystemBlue else Color.Transparent)
                            .clickable { onResize(sizeOption) }
                            .testTag("resize_widget_${widget.id}_${sizeOption.shortLabel}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sizeOption.shortLabel,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
                if (canMoveNext) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onMoveNext)
                            .testTag("move_widget_next_${widget.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Move widget later",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalogClockWidgetContent(size: WidgetSize, timeInfo: LauncherTimeInfo) {
    if (size == WidgetSize.SMALL) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFDFEFE))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            ClockDialFace(timeInfo = timeInfo, modifier = Modifier.fillMaxSize())
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFDFEFE))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f)
            ) {
                ClockDialFace(timeInfo = timeInfo, modifier = Modifier.fillMaxSize())
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = timeInfo.clockText,
                    color = InkBlack,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (size == WidgetSize.LARGE) 40.sp else 30.sp
                )
                Text(
                    text = timeInfo.dateShort,
                    color = InkMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                if (size == WidgetSize.LARGE) {
                    Spacer(Modifier.height(14.dp))
                    Text("LOCAL TIME • ACTIVE", color = SystemBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Synced automatically with device clock", color = InkMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ClockDialFace(timeInfo: LauncherTimeInfo, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val dialSize = minOf(maxWidth, maxHeight)
        val numRadius = dialSize * 0.34f
        val boxSize = (dialSize * 0.16f).coerceIn(14.dp, 26.dp)

        Canvas(modifier = Modifier.size(dialSize)) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val radius = size.minDimension / 2f - 2f

            drawCircle(color = Color(0xFFF1F5FA), radius = radius, center = Offset(centerX, centerY))

            for (i in 0 until 12) {
                val angle = (i * 30.0 - 90.0) * PI / 180.0
                val isCardinal = i % 3 == 0
                val startR = if (isCardinal) radius * 0.85f else radius * 0.90f
                val endR = radius * 0.96f
                drawLine(
                    color = if (isCardinal) Color(0xFF1A1F2B) else Color(0xFF9CA3AF),
                    start = Offset(centerX + cos(angle).toFloat() * startR, centerY + sin(angle).toFloat() * startR),
                    end = Offset(centerX + cos(angle).toFloat() * endR, centerY + sin(angle).toFloat() * endR),
                    strokeWidth = if (isCardinal) 3.0f else 1.5f,
                    cap = StrokeCap.Round
                )
            }

            val hourDeg = ((timeInfo.hour % 12) + timeInfo.minute / 60f) * 30f - 90f
            val hourRad = hourDeg * PI / 180.0
            drawLine(
                color = Color(0xFF141821),
                start = Offset(centerX, centerY),
                end = Offset(centerX + cos(hourRad).toFloat() * radius * 0.45f, centerY + sin(hourRad).toFloat() * radius * 0.45f),
                strokeWidth = 5.0f,
                cap = StrokeCap.Round
            )

            val minDeg = (timeInfo.minute + timeInfo.second / 60f) * 6f - 90f
            val minRad = minDeg * PI / 180.0
            drawLine(
                color = Color(0xFF141821),
                start = Offset(centerX, centerY),
                end = Offset(centerX + cos(minRad).toFloat() * radius * 0.69f, centerY + sin(minRad).toFloat() * radius * 0.69f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )

            val secDeg = timeInfo.second * 6f - 90f
            val secRad = secDeg * PI / 180.0
            drawLine(
                color = Color(0xFF334155),
                start = Offset(centerX - cos(secRad).toFloat() * radius * 0.14f, centerY - sin(secRad).toFloat() * radius * 0.14f),
                end = Offset(centerX + cos(secRad).toFloat() * radius * 0.72f, centerY + sin(secRad).toFloat() * radius * 0.72f),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )

            drawCircle(color = Color(0xFF141821), radius = 5.2f, center = Offset(centerX, centerY))
            drawCircle(color = Color.White, radius = 2.0f, center = Offset(centerX, centerY))
        }

        // Numerals strictly centered relative to dial center (never skews on any size!)
        Box(modifier = Modifier.size(dialSize)) {
            val half = dialSize / 2f
            for (n in 1..12) {
                val angle = (n * 30.0 - 90.0) * PI / 180.0
                val ox = half + numRadius * cos(angle).toFloat() - boxSize / 2f
                val oy = half + numRadius * sin(angle).toFloat() - boxSize / 2f
                Box(
                    modifier = Modifier
                        .offset(x = ox, y = oy)
                        .size(boxSize),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = n.toString(),
                        color = Color(0xFF1A1E29),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = (dialSize.value * 0.088f).coerceIn(8f, 13f).sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherWidgetContent(widget: WidgetItem) {
    val parts = widget.meta.split("|")
    val temp = parts.getOrNull(0) ?: "24°"
    val highLow = parts.getOrNull(1) ?: "H:32° L:18°"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(WeatherBlueTop.copy(alpha = 0.90f), WeatherBlueBottom.copy(alpha = 0.95f)),
                    start = Offset(0f, 0f),
                    end = Offset(300f, 300f)
                )
            )
            .border(1.dp, Color(0x3DFFFFFF), RoundedCornerShape(24.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = widget.title,
                    color = Color.White,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (widget.size == WidgetSize.SMALL) 12.sp else 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = temp,
                    color = Color.White,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = if (widget.size == WidgetSize.LARGE) 44.sp else 32.sp,
                    lineHeight = if (widget.size == WidgetSize.LARGE) 46.sp else 35.sp,
                    letterSpacing = (-1).sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = "Weather condition",
                    tint = SunYellow,
                    modifier = Modifier.size(if (widget.size == WidgetSize.SMALL) 24.dp else 30.dp)
                )
                if (widget.size != WidgetSize.SMALL) {
                    Spacer(Modifier.height(4.dp))
                    Text(widget.subtitle, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(highLow, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                }
            }
        }

        if (widget.size == WidgetSize.SMALL) {
            Column {
                Text(
                    text = widget.subtitle,
                    color = Color.White.copy(alpha = 0.95f),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = highLow,
                    color = Color.White.copy(alpha = 0.80f),
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp
                )
            }
        } else {
            val hours = listOf("Now" to temp, "12PM" to "26°", "2PM" to "29°", "4PM" to "31°", "6PM" to "27°", "8PM" to "23°")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                hours.forEach { (hr, t) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(hr, color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp)
                        Spacer(Modifier.height(3.dp))
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = SunYellow, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.height(3.dp))
                        Text(t, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (widget.size == WidgetSize.LARGE) {
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Tomorrow" to "Sunny • 30° / 19°", "Fri" to "Partly Cloudy • 27° / 17°", "Sat" to "Clear • 29° / 18°").forEach { (day, desc) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(day, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                            Text(desc, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarWidgetContent(widget: WidgetItem, timeInfo: LauncherTimeInfo) {
    if (widget.size == WidgetSize.SMALL) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFCFFFFFF))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = timeInfo.weekdayShort,
                    color = CalendarRed,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
                Text(
                    text = timeInfo.dayOfMonth,
                    color = InkBlack,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 32.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.8).sp
                )
            }
            Text(
                text = widget.subtitle,
                color = InkMuted,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFCFFFFFF))
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.weight(0.9f), verticalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(timeInfo.weekdayShort.uppercase(), color = CalendarRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(timeInfo.dayOfMonth, color = InkBlack, fontFamily = PlusJakartaSansFontFamily, fontSize = 38.sp, lineHeight = 40.sp)
                }
                Text(widget.subtitle, color = InkMuted, fontSize = 11.sp, maxLines = 2)
            }
            Column(modifier = Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("UP NEXT", color = InkMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
                val events = listOf("Team Sync • 10:00 AM", "Design Review • 2:00 PM", "Focus Block • 4:30 PM")
                events.take(if (widget.size == WidgetSize.LARGE) 3 else 2).forEach { ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF3F4F6))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(3.dp, 16.dp).background(CalendarRed, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text(ev, color = InkBlack, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (widget.size == WidgetSize.LARGE) {
                    Spacer(Modifier.height(4.dp))
                    Text("Day $today of current month", color = InkMuted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun PhotosWidgetContent(widget: WidgetItem) {
    val resId = photoWidgetDrawables[widget.photoIndex.coerceIn(0, photoWidgetDrawables.lastIndex)]
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = resId,
            contentDescription = "Featured photo: ${widget.subtitle}",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0x55000000)))
                )
        )
        if (widget.size != WidgetSize.SMALL) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Text("FEATURED", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(widget.subtitle, color = Color.White, fontFamily = PlusJakartaSansFontFamily, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun BatteryWidgetContent(size: WidgetSize, batteryPercent: Int) {
    val ringColor = when {
        batteryPercent <= 20 -> CalendarRed
        batteryPercent <= 45 -> SunGlowOrange
        else -> Color(0xFF34C759)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD6182238))
            .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = "Battery", tint = ringColor, modifier = Modifier.size(22.dp))
            Text("$batteryPercent%", color = Color.White, fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp)
        }
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0x33FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((batteryPercent / 100f).coerceIn(0.05f, 1f))
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ringColor)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (size == WidgetSize.SMALL) "PadHome" else "PadHome Tablet • Ready",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun QuickNotesWidgetContent(size: WidgetSize, tasks: List<NoteTask>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF9F4))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text("Ideas", color = InkBlack, fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        val count = when (size) {
            WidgetSize.SMALL -> 3
            WidgetSize.MEDIUM -> 4
            WidgetSize.LARGE -> 6
        }
        tasks.take(count).forEach { task ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (task.isDone) SunGlowOrange else Color(0xFF9CA3AF),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(task.text, color = InkBlack, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun RemindersWidgetContent(size: WidgetSize, tasks: List<NoteTask>) {
    val openCount = tasks.count { !it.isDone }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFCFFFFFF))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(SystemBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(openCount.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Text("Reminders", color = InkMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        if (size == WidgetSize.SMALL) {
            Text(tasks.firstOrNull { !it.isDone }?.text ?: "All done", color = InkBlack, fontSize = 12.sp, maxLines = 2)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                tasks.take(if (size == WidgetSize.LARGE) 5 else 2).forEach {
                    Text("• ${it.text}", color = InkBlack, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
