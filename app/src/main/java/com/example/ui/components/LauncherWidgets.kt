package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.NoteTask
import com.example.data.WidgetItem
import com.example.data.WidgetType
import com.example.ui.LauncherTimeInfo
import com.example.ui.theme.CalendarRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunGlowOrange
import com.example.ui.theme.SunYellow
import com.example.ui.theme.WeatherBlueBottom
import com.example.ui.theme.WeatherBlueTop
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
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.06f)
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    ambientColor = Color(0x55000000),
                    spotColor = Color(0x66000000)
                )
                .clip(shape)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongPress
                )
                .testTag("widget_${widget.type.name.lowercase()}")
        ) {
            when (widget.type) {
                WidgetType.ANALOG_CLOCK -> AnalogClockWidgetContent(timeInfo)
                WidgetType.WEATHER -> WeatherWidgetContent(widget)
                WidgetType.CALENDAR -> CalendarWidgetContent(widget, timeInfo)
                WidgetType.PHOTOS -> PhotosWidgetContent(widget)
                WidgetType.BATTERY -> BatteryWidgetContent(batteryPercent)
                WidgetType.QUICK_NOTES -> QuickNotesWidgetContent(noteTasks)
                WidgetType.REMINDERS -> RemindersWidgetContent()
            }
        }

        if (isEditMode) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .testTag("remove_widget_${widget.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xEE1F2937))
                        .border(1.dp, Color(0x88FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove ${widget.type.displayName} widget",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalogClockWidgetContent(timeInfo: LauncherTimeInfo) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFEFE))
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight
            val dialSize = minOf(w, h)
            val numRadius = dialSize * 0.34f
            val cx = w / 2f
            val cy = h / 2f

            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerX = size.width / 2f
                val centerY = size.height / 2f
                val radius = size.minDimension / 2f - 2f

                // Soft inner circular clock face matching screenshot
                drawCircle(
                    color = Color(0xFFF1F5FA),
                    radius = radius,
                    center = Offset(centerX, centerY)
                )

                // Clean subtle 12-hour tick marks
                for (i in 0 until 12) {
                    val angle = (i * 30.0 - 90.0) * PI / 180.0
                    val isCardinal = i % 3 == 0
                    val startR = if (isCardinal) radius * 0.86f else radius * 0.90f
                    val endR = radius * 0.96f
                    drawLine(
                        color = if (isCardinal) Color(0xFF1A1F2B) else Color(0xFF9CA3AF),
                        start = Offset(centerX + cos(angle).toFloat() * startR, centerY + sin(angle).toFloat() * startR),
                        end = Offset(centerX + cos(angle).toFloat() * endR, centerY + sin(angle).toFloat() * endR),
                        strokeWidth = if (isCardinal) 3.0f else 1.6f,
                        cap = StrokeCap.Round
                    )
                }

                // Hour hand
                val hourDeg = ((timeInfo.hour % 12) + timeInfo.minute / 60f) * 30f - 90f
                val hourRad = hourDeg * PI / 180.0
                drawLine(
                    color = Color(0xFF141821),
                    start = Offset(centerX, centerY),
                    end = Offset(centerX + cos(hourRad).toFloat() * radius * 0.46f, centerY + sin(hourRad).toFloat() * radius * 0.46f),
                    strokeWidth = 5.4f,
                    cap = StrokeCap.Round
                )

                // Minute hand
                val minDeg = (timeInfo.minute + timeInfo.second / 60f) * 6f - 90f
                val minRad = minDeg * PI / 180.0
                drawLine(
                    color = Color(0xFF141821),
                    start = Offset(centerX, centerY),
                    end = Offset(centerX + cos(minRad).toFloat() * radius * 0.70f, centerY + sin(minRad).toFloat() * radius * 0.70f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )

                // Subtle thin second hand
                val secDeg = timeInfo.second * 6f - 90f
                val secRad = secDeg * PI / 180.0
                drawLine(
                    color = Color(0xFF334155),
                    start = Offset(centerX - cos(secRad).toFloat() * radius * 0.14f, centerY - sin(secRad).toFloat() * radius * 0.14f),
                    end = Offset(centerX + cos(secRad).toFloat() * radius * 0.74f, centerY + sin(secRad).toFloat() * radius * 0.74f),
                    strokeWidth = 1.6f,
                    cap = StrokeCap.Round
                )

                drawCircle(color = Color(0xFF141821), radius = 5.5f, center = Offset(centerX, centerY))
                drawCircle(color = Color.White, radius = 2.0f, center = Offset(centerX, centerY))
            }

            // Dial numerals 1..12 accurately offset from center
            for (n in 1..12) {
                val angle = (n * 30.0 - 90.0) * PI / 180.0
                val ox = cx + numRadius * cos(angle).toFloat() - 10.dp
                val oy = cy + numRadius * sin(angle).toFloat() - 8.dp
                Box(
                    modifier = Modifier
                        .offset(x = ox, y = oy)
                        .size(width = 20.dp, height = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = n.toString(),
                        color = Color(0xFF1A1E29),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = (dialSize.value * 0.088f).coerceIn(8.5f, 12.5f).sp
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
                    colors = listOf(WeatherBlueTop.copy(alpha = 0.88f), WeatherBlueBottom.copy(alpha = 0.92f)),
                    start = Offset(0f, 0f),
                    end = Offset(280f, 280f)
                )
            )
            .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(24.dp))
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
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = temp,
                    color = Color.White,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = 32.sp,
                    lineHeight = 35.sp,
                    letterSpacing = (-1).sp
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(
                        Brush.radialGradient(listOf(SunYellow.copy(alpha = 0.4f), Color.Transparent)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = "Sunny",
                    tint = SunYellow,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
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
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun CalendarWidgetContent(widget: WidgetItem, timeInfo: LauncherTimeInfo) {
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
                fontSize = 12.sp,
                lineHeight = 14.sp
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
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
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
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Transparent, Color(0x33000000))
                    )
                )
        )
    }
}

@Composable
private fun BatteryWidgetContent(batteryPercent: Int) {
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
            Icon(
                imageVector = Icons.Rounded.BatteryChargingFull,
                contentDescription = "Battery",
                tint = ringColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "$batteryPercent%",
                color = Color.White,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp
            )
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
                        .fillMaxWidth(batteryPercent / 100f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ringColor)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "PadHome Tablet",
                color = Color.White.copy(alpha = 0.8f),
                fontFamily = InterFontFamily,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun QuickNotesWidgetContent(tasks: List<NoteTask>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF9F4))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "Ideas",
            color = InkBlack,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        tasks.take(3).forEach { task ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (task.isDone) SunGlowOrange else Color(0xFF9CA3AF),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = task.text,
                    color = InkBlack,
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RemindersWidgetContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF8FFFFFF))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E7BFF)),
                contentAlignment = Alignment.Center
            ) {
                Text("3", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Text("Today", color = InkMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
        Column {
            Text("Reminders", color = InkBlack, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("Review layout", color = InkMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
