package com.example.ui.icons

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.IconStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PadAppIcon(
    style: IconStyle,
    size: Dp,
    modifier: Modifier = Modifier,
    drawableIcon: Drawable? = null,
    showShadow: Boolean = true,
    calendarDay: String = "29",
    calendarWeekday: String = "Tue"
) {
    val shape = RoundedCornerShape(percent = 23)
    val shadowModifier = if (showShadow) {
        modifier
            .shadow(
                elevation = (size.value * 0.08f).dp,
                shape = shape,
                ambientColor = Color(0x66000000),
                spotColor = Color(0x77000000)
            )
            .clip(shape)
    } else {
        modifier.clip(shape)
    }

    BoxWithConstraints(
        modifier = shadowModifier.background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        val actualSize = if (maxWidth.value.isFinite() && maxHeight.value.isFinite() && maxWidth > 0.dp) {
            minOf(maxWidth, maxHeight)
        } else {
            size
        }
        if (style == IconStyle.ANDROID_APP && drawableIcon != null) {
            val bitmap = remember(drawableIcon) { drawableToBitmap(drawableIcon) }
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (style) {
                    IconStyle.FACETIME -> drawFaceTimeIcon()
                    IconStyle.FILES -> drawFilesIcon()
                    IconStyle.REMINDERS -> drawRemindersIcon()
                    IconStyle.MAPS -> drawMapsIcon()
                    IconStyle.HOME -> drawHomeIcon()
                    IconStyle.CAMERA -> drawCameraIcon()
                    IconStyle.APP_STORE -> drawAppStoreIcon()
                    IconStyle.BOOKS -> drawBooksIcon()
                    IconStyle.PODCASTS -> drawPodcastsIcon()
                    IconStyle.TV -> drawTvIcon()
                    IconStyle.NEWS -> drawNewsIcon()
                    IconStyle.SETTINGS -> drawSettingsIcon()
                    IconStyle.MESSAGES -> drawMessagesIcon()
                    IconStyle.SAFARI -> drawSafariIcon()
                    IconStyle.MAIL -> drawMailIcon()
                    IconStyle.PHOTOS -> drawPhotosIcon()
                    IconStyle.MUSIC -> drawMusicIcon()
                    IconStyle.APP_LIBRARY -> drawAppLibraryIcon()
                    else -> drawSecondaryIcon(style, calendarDay, calendarWeekday)
                }
            }
            if (style == IconStyle.CALENDAR_29 || style == IconStyle.CALENDAR_ALT ||
                style == IconStyle.TV || style == IconStyle.NETFLIX ||
                style == IconStyle.DISNEY_PLUS || style == IconStyle.X_SOCIAL ||
                style == IconStyle.FX
            ) {
                SecondaryIconTextOverlay(style, actualSize, calendarDay, calendarWeekday)
            }
        }
    }
}

private fun drawableToBitmap(drawable: Drawable): Bitmap {
    val w = drawable.intrinsicWidth.coerceAtLeast(96)
    val h = drawable.intrinsicHeight.coerceAtLeast(96)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bmp
}

private fun DrawScope.drawFaceTimeIcon() {
    drawRect(
        Brush.verticalGradient(listOf(Color(0xFF56F069), Color(0xFF1BBF3D)))
    )
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.17f, h * 0.30f),
        size = Size(w * 0.45f, h * 0.40f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    val lens = Path().apply {
        moveTo(w * 0.63f, h * 0.44f)
        lineTo(w * 0.83f, h * 0.31f)
        lineTo(w * 0.83f, h * 0.69f)
        lineTo(w * 0.63f, h * 0.56f)
        close()
    }
    drawPath(lens, Color.White)
}

private fun DrawScope.drawFilesIcon() {
    drawRect(
        Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEEF3F8)))
    )
    val w = size.width
    val h = size.height
    // Back tab
    val tabPath = Path().apply {
        moveTo(w * 0.16f, h * 0.30f)
        lineTo(w * 0.40f, h * 0.30f)
        lineTo(w * 0.48f, h * 0.37f)
        lineTo(w * 0.84f, h * 0.37f)
        lineTo(w * 0.84f, h * 0.72f)
        lineTo(w * 0.16f, h * 0.72f)
        close()
    }
    drawPath(tabPath, Color(0xFF1576D9))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF5FC6FF), Color(0xFF1A8DF5))),
        topLeft = Offset(w * 0.14f, h * 0.35f),
        size = Size(w * 0.72f, h * 0.44f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawLine(
        color = Color(0x55FFFFFF),
        start = Offset(w * 0.18f, h * 0.42f),
        end = Offset(w * 0.82f, h * 0.42f),
        strokeWidth = h * 0.025f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawRemindersIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF3F4F8))))
    val w = size.width
    val h = size.height
    val colors = listOf(Color(0xFF2196F3), Color(0xFFFF5252), Color(0xFFFF9800))
    val ys = listOf(0.28f, 0.50f, 0.72f)
    ys.forEachIndexed { idx, yf ->
        drawCircle(
            color = colors[idx],
            radius = w * 0.068f,
            center = Offset(w * 0.24f, h * yf)
        )
        drawLine(
            color = Color(0xFFD1D5DB),
            start = Offset(w * 0.39f, h * yf),
            end = Offset(w * 0.81f, h * yf),
            strokeWidth = h * 0.05f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMapsIcon() {
    val w = size.width
    val h = size.height
    drawRect(Color(0xFFF7E59F))
    // Green park block
    drawRect(Color(0xFF6CD66B), topLeft = Offset(0f, 0f), size = Size(w * 0.44f, h * 0.45f))
    // Blue water block
    drawRect(Color(0xFF42A5F5), topLeft = Offset(w * 0.48f, h * 0.54f), size = Size(w * 0.52f, h * 0.46f))
    // Road stripes
    drawLine(Color.White, Offset(0f, h * 0.47f), Offset(w, h * 0.47f), strokeWidth = h * 0.13f)
    drawLine(Color.White, Offset(w * 0.46f, 0f), Offset(w * 0.46f, h), strokeWidth = w * 0.13f)
    drawLine(Color(0xFFFFC107), Offset(0f, h * 0.47f), Offset(w, h * 0.47f), strokeWidth = h * 0.05f)
    // Purple route badge
    drawCircle(Color(0xFFAB47BC), radius = w * 0.16f, center = Offset(w * 0.72f, h * 0.24f))
    // Blue nav arrow
    val pinBg = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(w * 0.24f, h * 0.36f, w * 0.68f, h * 0.80f))
    }
    drawPath(pinBg, Color(0xFF1E7BFF))
    drawCircle(Color.White, radius = w * 0.22f, center = Offset(w * 0.46f, h * 0.58f), style = Stroke(width = w * 0.04f))
    val arrow = Path().apply {
        moveTo(w * 0.46f, h * 0.44f)
        lineTo(w * 0.57f, h * 0.70f)
        lineTo(w * 0.46f, h * 0.64f)
        lineTo(w * 0.35f, h * 0.70f)
        close()
    }
    drawPath(arrow, Color.White)
}

private fun DrawScope.drawHomeIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF6F2EA))))
    val w = size.width
    val h = size.height
    val roofOuter = Path().apply {
        moveTo(w * 0.50f, h * 0.17f)
        lineTo(w * 0.84f, h * 0.47f)
        lineTo(w * 0.76f, h * 0.47f)
        lineTo(w * 0.76f, h * 0.80f)
        lineTo(w * 0.24f, h * 0.80f)
        lineTo(w * 0.24f, h * 0.47f)
        lineTo(w * 0.16f, h * 0.47f)
        close()
    }
    drawPath(
        roofOuter,
        Brush.verticalGradient(listOf(Color(0xFFFFCA3A), Color(0xFFFF9100)))
    )
    val midLayer = Path().apply {
        moveTo(w * 0.50f, h * 0.34f)
        lineTo(w * 0.68f, h * 0.50f)
        lineTo(w * 0.68f, h * 0.78f)
        lineTo(w * 0.32f, h * 0.78f)
        lineTo(w * 0.32f, h * 0.50f)
        close()
    }
    drawPath(midLayer, Color(0x66FFFFFF))
    drawRoundRect(
        color = Color(0xFFFFFFFF),
        topLeft = Offset(w * 0.41f, h * 0.54f),
        size = Size(w * 0.18f, h * 0.23f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
}

private fun DrawScope.drawCameraIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFE7E9EE), Color(0xFFBDC2CC))))
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color(0xFF2B2E36),
        topLeft = Offset(w * 0.14f, h * 0.29f),
        size = Size(w * 0.72f, h * 0.47f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    val bump = Path().apply {
        moveTo(w * 0.34f, h * 0.29f)
        lineTo(w * 0.39f, h * 0.20f)
        lineTo(w * 0.61f, h * 0.20f)
        lineTo(w * 0.66f, h * 0.29f)
        close()
    }
    drawPath(bump, Color(0xFF2B2E36))
    drawCircle(Color(0xFF454954), radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.53f))
    drawCircle(Color(0xFF151820), radius = w * 0.135f, center = Offset(w * 0.50f, h * 0.53f))
    drawCircle(Color(0xFF3E63A8), radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.53f))
    drawCircle(Color(0x99FFFFFF), radius = w * 0.03f, center = Offset(w * 0.47f, h * 0.49f))
    drawCircle(Color(0xFFFFC107), radius = w * 0.03f, center = Offset(w * 0.73f, h * 0.38f))
}

private fun DrawScope.drawAppStoreIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1BC2FF), Color(0xFF166FF5))))
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = w * 0.088f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.24f, h * 0.70f), Offset(w * 0.76f, h * 0.70f), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.54f, h * 0.23f), Offset(w * 0.27f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.46f, h * 0.23f), Offset(w * 0.73f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawBooksIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFAE2B), Color(0xFFFF6D1B))))
    val w = size.width
    val h = size.height
    val leftPage = Path().apply {
        moveTo(w * 0.48f, h * 0.74f)
        quadraticTo(w * 0.30f, h * 0.65f, w * 0.16f, h * 0.71f)
        lineTo(w * 0.16f, h * 0.30f)
        quadraticTo(w * 0.31f, h * 0.24f, w * 0.48f, h * 0.34f)
        close()
    }
    val rightPage = Path().apply {
        moveTo(w * 0.52f, h * 0.74f)
        quadraticTo(w * 0.70f, h * 0.65f, w * 0.84f, h * 0.71f)
        lineTo(w * 0.84f, h * 0.30f)
        quadraticTo(w * 0.69f, h * 0.24f, w * 0.52f, h * 0.34f)
        close()
    }
    drawPath(leftPage, Color.White)
    drawPath(rightPage, Color(0xFFFDF2E9))
}

private fun DrawScope.drawPodcastsIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFD658FA), Color(0xFF7B21D9))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.44f)
    drawArc(
        Color.White, startAngle = 128f, sweepAngle = 284f, useCenter = false,
        topLeft = Offset(c.x - w * 0.29f, c.y - h * 0.29f),
        size = Size(w * 0.58f, h * 0.58f),
        style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
    )
    drawArc(
        Color.White, startAngle = 132f, sweepAngle = 276f, useCenter = false,
        topLeft = Offset(c.x - w * 0.18f, c.y - h * 0.18f),
        size = Size(w * 0.36f, h * 0.36f),
        style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
    )
    drawCircle(Color.White, radius = w * 0.075f, center = c)
    drawLine(Color.White, Offset(w * 0.50f, h * 0.57f), Offset(w * 0.50f, h * 0.81f), strokeWidth = w * 0.095f, cap = StrokeCap.Round)
}

private fun DrawScope.drawTvIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1F222A), Color(0xFF07080B))))
}

private fun DrawScope.drawNewsIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF4F4F6))))
    val w = size.width
    val h = size.height
    val nPath = Path().apply {
        moveTo(w * 0.24f, h * 0.22f)
        lineTo(w * 0.40f, h * 0.22f)
        lineTo(w * 0.76f, h * 0.61f)
        lineTo(w * 0.76f, h * 0.78f)
        lineTo(w * 0.60f, h * 0.78f)
        lineTo(w * 0.24f, h * 0.39f)
        close()
    }
    drawPath(nPath, Color(0xFFFA2D48))
    // Top-right corner
    val tr = Path().apply {
        moveTo(w * 0.56f, h * 0.22f)
        lineTo(w * 0.76f, h * 0.22f)
        lineTo(w * 0.76f, h * 0.44f)
        close()
    }
    drawPath(tr, Color(0xFFFF4D62))
    // Bottom-left corner
    val bl = Path().apply {
        moveTo(w * 0.24f, h * 0.56f)
        lineTo(w * 0.44f, h * 0.78f)
        lineTo(w * 0.24f, h * 0.78f)
        close()
    }
    drawPath(bl, Color(0xFFE01F3A))
}

private fun DrawScope.drawSettingsIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFDDE1E7), Color(0xFF9EA4B0))))
    val w = size.width
    val h = size.height
    val center = Offset(w * 0.50f, h * 0.50f)
    // Outer toothed wheel
    drawCircle(Color(0xFF1F242D), radius = w * 0.37f, center = center)
    for (i in 0 until 24) {
        val angle = (i * 15.0) * PI / 180.0
        val p1 = Offset(center.x + cos(angle).toFloat() * w * 0.34f, center.y + sin(angle).toFloat() * h * 0.34f)
        val p2 = Offset(center.x + cos(angle).toFloat() * w * 0.41f, center.y + sin(angle).toFloat() * h * 0.41f)
        drawLine(Color(0xFF8C929F), p1, p2, strokeWidth = w * 0.045f, cap = StrokeCap.Butt)
    }
    drawCircle(Color(0xFFC6CBD4), radius = w * 0.32f, center = center, style = Stroke(width = w * 0.055f))
    // Three spokes
    for (i in 0 until 3) {
        val a = (i * 120.0 - 90.0) * PI / 180.0
        drawLine(
            Color(0xFFB5BBC7),
            center,
            Offset(center.x + cos(a).toFloat() * w * 0.30f, center.y + sin(a).toFloat() * h * 0.30f),
            strokeWidth = w * 0.08f
        )
    }
    drawCircle(Color(0xFF1D212A), radius = w * 0.14f, center = center)
    drawCircle(Color(0xFFC6CBD4), radius = w * 0.08f, center = center, style = Stroke(width = w * 0.03f))
}

private fun DrawScope.drawMessagesIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF66F873), Color(0xFF20BE3C))))
    val w = size.width
    val h = size.height
    drawOval(
        color = Color.White,
        topLeft = Offset(w * 0.16f, h * 0.21f),
        size = Size(w * 0.68f, h * 0.52f)
    )
    val tail = Path().apply {
        moveTo(w * 0.36f, h * 0.67f)
        lineTo(w * 0.24f, h * 0.82f)
        lineTo(w * 0.47f, h * 0.71f)
        close()
    }
    drawPath(tail, Color.White)
}

private fun DrawScope.drawSafariIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEFF3F8))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(
        Brush.verticalGradient(listOf(Color(0xFF39C5FF), Color(0xFF176DF6))),
        radius = w * 0.39f,
        center = c
    )
    // Compass ticks
    for (i in 0 until 24) {
        val angle = (i * 15.0) * PI / 180.0
        val inner = if (i % 2 == 0) 0.29f else 0.32f
        val p1 = Offset(c.x + cos(angle).toFloat() * w * inner, c.y + sin(angle).toFloat() * h * inner)
        val p2 = Offset(c.x + cos(angle).toFloat() * w * 0.36f, c.y + sin(angle).toFloat() * h * 0.36f)
        drawLine(Color(0xDDFFFFFF), p1, p2, strokeWidth = w * 0.018f)
    }
    rotate(degrees = 42f, pivot = c) {
        val redNeedle = Path().apply {
            moveTo(c.x, c.y - h * 0.31f)
            lineTo(c.x + w * 0.085f, c.y)
            lineTo(c.x - w * 0.085f, c.y)
            close()
        }
        val whiteNeedle = Path().apply {
            moveTo(c.x, c.y + h * 0.31f)
            lineTo(c.x + w * 0.085f, c.y)
            lineTo(c.x - w * 0.085f, c.y)
            close()
        }
        drawPath(redNeedle, Color(0xFFFF3B30))
        drawPath(whiteNeedle, Color.White)
    }
}

private fun DrawScope.drawMailIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF288CFF), Color(0xFF16C3FF))))
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.16f, h * 0.28f),
        size = Size(w * 0.68f, h * 0.44f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    val flap = Path().apply {
        moveTo(w * 0.19f, h * 0.31f)
        lineTo(w * 0.50f, h * 0.55f)
        lineTo(w * 0.81f, h * 0.31f)
    }
    drawPath(flap, Color(0xFF288CFF), style = Stroke(width = w * 0.04f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawPhotosIcon() {
    drawRect(Color.White)
    val c = Offset(size.width * 0.50f, size.height * 0.50f)
    val petalColors = listOf(
        Color(0xCCFF9F0A),
        Color(0xCCFFCC00),
        Color(0xCC64D2FF),
        Color(0xCC30B0C7),
        Color(0xCC0A84FF),
        Color(0xCCBF5AF2),
        Color(0xCCFF375F),
        Color(0xCCFF453A)
    )
    val rW = size.width * 0.22f
    val rH = size.height * 0.33f
    petalColors.forEachIndexed { idx, color ->
        rotate(degrees = idx * 45f, pivot = c) {
            drawOval(
                color = color,
                topLeft = Offset(c.x - rW / 2f, c.y - rH - size.height * 0.03f),
                size = Size(rW, rH)
            )
        }
    }
}

private fun DrawScope.drawMusicIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFA5872), Color(0xFFFA233B))))
    val w = size.width
    val h = size.height
    drawLine(Color.White, Offset(w * 0.38f, h * 0.33f), Offset(w * 0.72f, h * 0.24f), strokeWidth = w * 0.11f, cap = StrokeCap.Butt)
    drawLine(Color.White, Offset(w * 0.38f, h * 0.30f), Offset(w * 0.38f, h * 0.67f), strokeWidth = w * 0.068f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.72f, h * 0.22f), Offset(w * 0.72f, h * 0.60f), strokeWidth = w * 0.068f, cap = StrokeCap.Round)
    drawOval(Color.White, topLeft = Offset(w * 0.20f, h * 0.60f), size = Size(w * 0.21f, h * 0.15f))
    drawOval(Color.White, topLeft = Offset(w * 0.54f, h * 0.53f), size = Size(w * 0.21f, h * 0.15f))
}

private fun DrawScope.drawAppLibraryIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF9AC5F8), Color(0xFF5A97E8))))
    val w = size.width
    val h = size.height
    val gap = w * 0.09f
    val tile = w * 0.30f
    val startX = (w - tile * 2 - gap) / 2f
    val startY = (h - tile * 2 - gap) / 2f
    val tints = listOf(Color(0xEEFFFFFF), Color(0xFFE1F0FF), Color(0xFFE3ECFA), Color(0xFFD5E6FC))
    var i = 0
    for (r in 0..1) {
        for (c in 0..1) {
            drawRoundRect(
                color = tints[i++],
                topLeft = Offset(startX + c * (tile + gap), startY + r * (tile + gap)),
                size = Size(tile, tile),
                cornerRadius = CornerRadius(tile * 0.25f, tile * 0.25f)
            )
        }
    }
}
