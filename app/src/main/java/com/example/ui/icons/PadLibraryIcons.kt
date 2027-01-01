package com.example.ui.icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.data.IconStyle
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawSecondaryIcon(
    style: IconStyle,
    calendarDay: String,
    calendarWeekday: String
) {
    when (style) {
        IconStyle.GMAIL -> drawGmailIcon()
        IconStyle.NOTES -> drawNotesIcon()
        IconStyle.CALENDAR_ALT -> drawCalendarAltIcon()
        IconStyle.CALENDAR_29 -> drawCalendar29Icon()
        IconStyle.IMOVIE -> drawIMovieIcon()
        IconStyle.PROCREATE -> drawProcreateIcon()
        IconStyle.YOUTUBE -> drawYouTubeIcon()
        IconStyle.NETFLIX -> drawNetflixIcon()
        IconStyle.DISNEY_PLUS -> drawDisneyPlusIcon()
        IconStyle.SPOTIFY -> drawSpotifyIcon()
        IconStyle.INSTAGRAM -> drawInstagramIcon()
        IconStyle.WHATSAPP -> drawWhatsAppIcon()
        IconStyle.TELEGRAM -> drawTelegramIcon()
        IconStyle.X_SOCIAL -> drawXSocialIcon()
        IconStyle.CLOCK -> drawClockIcon()
        IconStyle.CALCULATOR -> drawCalculatorIcon()
        IconStyle.CHATGPT -> drawChatGptIcon()
        IconStyle.FIREFOX -> drawFirefoxIcon()
        IconStyle.FLIP_DIVING -> drawFlipDivingIcon()
        IconStyle.FX -> drawFxIcon()
        IconStyle.GOOGLE -> drawGoogleIcon()
        IconStyle.PLAY_GAMES -> drawPlayGamesIcon()
        IconStyle.PLAY_STORE -> drawPlayStoreIcon()
        IconStyle.RECORDER -> drawRecorderIcon()
        IconStyle.GAME_RACING -> drawGameRacingIcon()
        IconStyle.GAME_ADVENTURE -> drawGameAdventureIcon()
        IconStyle.GAME_RUNNER -> drawGameRunnerIcon()
        IconStyle.GAME_ARCADE -> drawGameArcadeIcon()
        IconStyle.GARAGE_PHOTO -> drawGaragePhotoIcon()
        IconStyle.COMPASS -> drawCompassToolIcon()
        else -> drawRect(Color(0xFF3B82F6))
    }
}

@Composable
internal fun SecondaryIconTextOverlay(
    style: IconStyle,
    iconSize: Dp,
    calendarDay: String,
    calendarWeekday: String
) {
    val scale = iconSize.value / 64f
    when (style) {
        IconStyle.TV -> {
            Text(
                text = "tv",
                color = Color.White,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (22f * scale).coerceAtLeast(8f).sp,
                letterSpacing = (-0.5).sp
            )
        }
        IconStyle.CALENDAR_29 -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(top = iconSize * 0.08f, bottom = iconSize * 0.06f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = calendarWeekday.take(3),
                    color = Color(0xFFFF3B30),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (10f * scale).coerceAtLeast(5.5f).sp,
                    lineHeight = (11f * scale).coerceAtLeast(6f).sp
                )
                Text(
                    text = calendarDay,
                    color = Color(0xFF1A1D26),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = (28f * scale).coerceAtLeast(11f).sp,
                    lineHeight = (29f * scale).coerceAtLeast(12f).sp
                )
            }
        }
        IconStyle.CALENDAR_ALT -> {
            Text(
                text = calendarDay,
                color = Color(0xFF1F2937),
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Light,
                fontSize = (22f * scale).coerceAtLeast(8f).sp
            )
        }
        IconStyle.NETFLIX -> {
            Text(
                text = "N",
                color = Color(0xFFE50914),
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (36f * scale).coerceAtLeast(12f).sp
            )
        }
        IconStyle.DISNEY_PLUS -> {
            Text(
                text = "D+",
                color = Color.White,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (22f * scale).coerceAtLeast(8f).sp
            )
        }
        IconStyle.X_SOCIAL -> {
            Text(
                text = "𝕏",
                color = Color.White,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = (30f * scale).coerceAtLeast(10f).sp
            )
        }
        IconStyle.FX -> {
            Text(
                text = "FX",
                color = Color.White,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                fontSize = (26f * scale).coerceAtLeast(10f).sp
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawGmailIcon() {
    drawRect(Color.White)
    val w = size.width
    val h = size.height
    drawLine(Color(0xFFEA4335), Offset(w * 0.18f, h * 0.30f), Offset(w * 0.50f, h * 0.54f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFBBC05), Offset(w * 0.82f, h * 0.30f), Offset(w * 0.50f, h * 0.54f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
    drawLine(Color(0xFF4285F4), Offset(w * 0.18f, h * 0.30f), Offset(w * 0.18f, h * 0.74f), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
    drawLine(Color(0xFF34A853), Offset(w * 0.82f, h * 0.30f), Offset(w * 0.82f, h * 0.74f), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
}

private fun DrawScope.drawNotesIcon() {
    drawRect(Color(0xFFFAF9F4))
    val w = size.width
    val h = size.height
    drawRect(Color(0xFFFFCA28), size = Size(w, h * 0.27f))
    drawLine(Color(0xFFE0DCD2), Offset(0f, h * 0.45f), Offset(w, h * 0.45f), strokeWidth = h * 0.025f)
    drawLine(Color(0xFFE0DCD2), Offset(0f, h * 0.65f), Offset(w, h * 0.65f), strokeWidth = h * 0.025f)
    drawLine(Color(0xFFE0DCD2), Offset(0f, h * 0.84f), Offset(w, h * 0.84f), strokeWidth = h * 0.025f)
}

private fun DrawScope.drawCalendarAltIcon() {
    drawRect(Color.White)
    val w = size.width
    val h = size.height
    drawCircle(Color(0x66FF9800), radius = w * 0.34f, center = Offset(w * 0.38f, h * 0.48f), style = Stroke(w * 0.06f))
    drawCircle(Color(0x662196F3), radius = w * 0.34f, center = Offset(w * 0.62f, h * 0.52f), style = Stroke(w * 0.06f))
}

private fun DrawScope.drawCalendar29Icon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF6F7F9))))
}

private fun DrawScope.drawIMovieIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF3B1FA8))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val star = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) w * 0.36f else w * 0.16f
        val a = (i * 36.0 - 90.0) * PI / 180.0
        val x = c.x + cos(a).toFloat() * r
        val y = c.y + sin(a).toFloat() * r
        if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
    }
    star.close()
    drawPath(star, Color.White)
}

private fun DrawScope.drawProcreateIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF282C34), Color(0xFF14161A))))
    val w = size.width
    val h = size.height
    val stroke = Path().apply {
        moveTo(w * 0.22f, h * 0.78f)
        cubicTo(w * 0.30f, h * 0.25f, w * 0.62f, h * 0.45f, w * 0.78f, h * 0.22f)
    }
    drawPath(
        stroke,
        Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFFD500F9), Color(0xFFFFEA00))),
        style = Stroke(width = w * 0.15f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawYouTubeIcon() {
    drawRect(Color.White)
    val w = size.width
    val h = size.height
    drawRoundRect(
        Color(0xFFFF0000),
        topLeft = Offset(w * 0.14f, h * 0.25f),
        size = Size(w * 0.72f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
    )
    val play = Path().apply {
        moveTo(w * 0.43f, h * 0.37f)
        lineTo(w * 0.64f, h * 0.50f)
        lineTo(w * 0.43f, h * 0.63f)
        close()
    }
    drawPath(play, Color.White)
}

private fun DrawScope.drawNetflixIcon() {
    drawRect(Color(0xFF111111))
}

private fun DrawScope.drawDisneyPlusIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0C2260), Color(0xFF1E429F))))
    val w = size.width
    val h = size.height
    drawArc(
        Color(0xFF63D2FF),
        startAngle = 190f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(w * 0.12f, h * 0.16f),
        size = Size(w * 0.76f, h * 0.50f),
        style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSpotifyIcon() {
    drawRect(Color(0xFF121212))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color(0xFF1DB954), radius = w * 0.36f, center = c)
    listOf(0.36f to 0.075f, 0.49f to 0.065f, 0.61f to 0.055f).forEachIndexed { idx, (yf, sw) ->
        val inset = w * (0.28f + idx * 0.04f)
        drawPath(
            Path().apply {
                moveTo(inset, h * yf)
                quadraticTo(w * 0.50f, h * (yf - 0.06f), w - inset, h * (yf + 0.02f))
            },
            Color(0xFF121212),
            style = Stroke(width = w * sw, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawInstagramIcon() {
    drawRect(
        Brush.linearGradient(
            listOf(Color(0xFFFEDA75), Color(0xFFFA7E1E), Color(0xFFD62976), Color(0xFF962FBF), Color(0xFF4F5BD5)),
            start = Offset(0f, size.height),
            end = Offset(size.width, 0f)
        )
    )
    val w = size.width
    val h = size.height
    drawRoundRect(
        Color.White,
        topLeft = Offset(w * 0.18f, h * 0.18f),
        size = Size(w * 0.64f, h * 0.64f),
        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
        style = Stroke(width = w * 0.07f)
    )
    drawCircle(Color.White, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(w * 0.07f))
    drawCircle(Color.White, radius = w * 0.04f, center = Offset(w * 0.69f, h * 0.31f))
}

private fun DrawScope.drawWhatsAppIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF5BF578), Color(0xFF25D366))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.48f)
    drawCircle(Color.White, radius = w * 0.30f, center = c, style = Stroke(w * 0.075f))
    val tail = Path().apply {
        moveTo(w * 0.28f, h * 0.66f)
        lineTo(w * 0.21f, h * 0.82f)
        lineTo(w * 0.39f, h * 0.74f)
        close()
    }
    drawPath(tail, Color.White)
    drawArc(
        Color.White, startAngle = 15f, sweepAngle = 120f, useCenter = false,
        topLeft = Offset(w * 0.36f, h * 0.33f), size = Size(w * 0.28f, h * 0.30f),
        style = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawTelegramIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF34AADF), Color(0xFF1D88CC))))
    val w = size.width
    val h = size.height
    val plane = Path().apply {
        moveTo(w * 0.17f, h * 0.49f)
        lineTo(w * 0.80f, h * 0.23f)
        lineTo(w * 0.67f, h * 0.78f)
        lineTo(w * 0.45f, h * 0.61f)
        lineTo(w * 0.36f, h * 0.71f)
        lineTo(w * 0.36f, h * 0.56f)
        close()
    }
    drawPath(plane, Color.White)
}

private fun DrawScope.drawXSocialIcon() {
    drawRect(Color(0xFF0A0A0D))
}

private fun DrawScope.drawClockIcon() {
    drawRect(Color(0xFF121418))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color.White, radius = w * 0.38f, center = c)
    for (i in 0 until 12) {
        val a = (i * 30.0) * PI / 180.0
        val p1 = Offset(c.x + cos(a).toFloat() * w * 0.28f, c.y + sin(a).toFloat() * h * 0.28f)
        val p2 = Offset(c.x + cos(a).toFloat() * w * 0.34f, c.y + sin(a).toFloat() * h * 0.34f)
        drawLine(Color(0xFF1F2937), p1, p2, strokeWidth = w * 0.03f, cap = StrokeCap.Round)
    }
    drawLine(Color.Black, c, Offset(w * 0.34f, h * 0.40f), strokeWidth = w * 0.048f, cap = StrokeCap.Round)
    drawLine(Color.Black, c, Offset(w * 0.68f, h * 0.34f), strokeWidth = w * 0.036f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFF9500), c, Offset(w * 0.50f, h * 0.76f), strokeWidth = w * 0.022f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCalculatorIcon() {
    drawRect(Color(0xFF1C1C1E))
    val w = size.width
    val h = size.height
    drawRoundRect(Color(0xFF2C2C2E), Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.72f), CornerRadius(w * 0.10f, w * 0.10f))
    // Top screen
    drawRoundRect(Color(0xFFD1D5DB), Offset(w * 0.22f, h * 0.20f), Size(w * 0.56f, h * 0.16f), CornerRadius(w * 0.04f, w * 0.04f))
    val btnColors = listOf(Color(0xFF636366), Color(0xFF636366), Color(0xFFFF9F0A))
    for (r in 0..2) {
        for (c in 0..2) {
            drawRoundRect(
                btnColors[c],
                topLeft = Offset(w * (0.22f + c * 0.20f), h * (0.43f + r * 0.13f)),
                size = Size(w * 0.15f, h * 0.095f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
        }
    }
}

private fun DrawScope.drawGameRacingIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF3A4D7A), Color(0xFF1B243B))))
    val w = size.width
    val h = size.height
    drawRect(Color(0xFF374151), topLeft = Offset(0f, h * 0.58f), size = Size(w, h * 0.42f))
    drawRoundRect(Color(0xFFFF3B30), Offset(w * 0.18f, h * 0.45f), Size(w * 0.64f, h * 0.24f), CornerRadius(w * 0.08f, w * 0.08f))
    drawRoundRect(Color(0xFFFF6961), Offset(w * 0.28f, h * 0.34f), Size(w * 0.38f, h * 0.15f), CornerRadius(w * 0.06f, w * 0.06f))
    drawCircle(Color(0xFF111827), radius = w * 0.10f, center = Offset(w * 0.32f, h * 0.70f))
    drawCircle(Color(0xFF111827), radius = w * 0.10f, center = Offset(w * 0.68f, h * 0.70f))
}

private fun DrawScope.drawGameAdventureIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFF6A560), Color(0xFF6B3C74))))
    val w = size.width
    val h = size.height
    drawCircle(Color(0xFFFBD38D), radius = w * 0.19f, center = Offset(w * 0.50f, h * 0.50f))
    drawPath(
        Path().apply {
            moveTo(0f, h * 0.80f)
            lineTo(w * 0.35f, h * 0.48f)
            lineTo(w * 0.65f, h * 0.70f)
            lineTo(w, h * 0.42f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        },
        Color(0xFF2D1E3E)
    )
}

private fun DrawScope.drawGameRunnerIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF047857))))
    val w = size.width
    val h = size.height
    drawCircle(Color(0xFFFDE047), radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.36f))
    drawRoundRect(Color(0xFFEF4444), Offset(w * 0.30f, h * 0.52f), Size(w * 0.40f, h * 0.30f), CornerRadius(w * 0.08f, w * 0.08f))
    drawLine(Color.White, Offset(w * 0.15f, h * 0.84f), Offset(w * 0.85f, h * 0.84f), strokeWidth = h * 0.06f, cap = StrokeCap.Round)
}

private fun DrawScope.drawGameArcadeIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8))))
    val w = size.width
    val h = size.height
    drawCircle(Color(0xFFFFD54F), radius = w * 0.25f, center = Offset(w * 0.50f, h * 0.46f))
    drawRoundRect(Color(0xFFFFFFFF), Offset(w * 0.24f, h * 0.62f), Size(w * 0.52f, h * 0.20f), CornerRadius(w * 0.10f, w * 0.10f))
}

private fun DrawScope.drawGaragePhotoIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF9E8CFF), Color(0xFF4F46E5))))
    val w = size.width
    val h = size.height
    drawRoundRect(Color.White, Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.56f), CornerRadius(w * 0.10f, w * 0.10f), style = Stroke(w * 0.06f))
    drawCircle(Color(0xFF7DD3FC), radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.50f))
}

private fun DrawScope.drawCompassToolIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.28f)
    drawLine(Color.White, c, Offset(w * 0.28f, h * 0.78f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
    drawLine(Color.White, c, Offset(w * 0.72f, h * 0.78f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
    drawCircle(Color.White, radius = w * 0.08f, center = c, style = Stroke(w * 0.05f))
    drawArc(
        Color.White, startAngle = 20f, sweepAngle = 140f, useCenter = false,
        topLeft = Offset(w * 0.24f, h * 0.44f), size = Size(w * 0.52f, h * 0.26f),
        style = Stroke(width = w * 0.05f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

// --- New User-Requested iPhone-Style Squircle Icons ---

private fun DrawScope.drawChatGptIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF14B88A), Color(0xFF0A8F6B))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val petalR = w * 0.165f
    val orbit = w * 0.175f
    val strokeW = w * 0.058f
    for (i in 0 until 6) {
        val a = (i * 60.0 - 90.0) * PI / 180.0
        val center = Offset(c.x + cos(a).toFloat() * orbit, c.y + sin(a).toFloat() * orbit)
        drawCircle(
            color = Color.White,
            radius = petalR,
            center = center,
            style = Stroke(width = strokeW)
        )
    }
    drawCircle(color = Color(0xFF0FA37A), radius = w * 0.08f, center = c)
}

private fun DrawScope.drawFirefoxIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF3E1F7A), Color(0xFF1A1047))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.51f)
    // Inner glowing blue/violet globe
    drawCircle(
        Brush.linearGradient(listOf(Color(0xFF60A5FA), Color(0xFF6D28D9))),
        radius = w * 0.26f,
        center = c
    )
    // Fiery sweeping orange-to-yellow fox tail arc
    drawArc(
        brush = Brush.linearGradient(listOf(Color(0xFFFFE047), Color(0xFFFF7A18), Color(0xFFFF2D55))),
        startAngle = 315f,
        sweepAngle = 290f,
        useCenter = false,
        topLeft = Offset(c.x - w * 0.34f, c.y - h * 0.34f),
        size = Size(w * 0.68f, h * 0.68f),
        style = Stroke(width = w * 0.14f, cap = StrokeCap.Round)
    )
    // Highlighted fox ear flame tip
    val tip = Path().apply {
        moveTo(w * 0.56f, h * 0.18f)
        quadraticTo(w * 0.72f, h * 0.22f, w * 0.73f, h * 0.38f)
        quadraticTo(w * 0.58f, h * 0.32f, w * 0.56f, h * 0.18f)
        close()
    }
    drawPath(tip, Color(0xFFFFC107))
}

private fun DrawScope.drawFlipDivingIcon() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0EA5E9), Color(0xFF0284C7))))
    // Warm sun glow
    drawCircle(Color(0xCCFFE066), radius = w * 0.16f, center = Offset(w * 0.74f, h * 0.24f))
    // Coastal cliff ledge
    val cliff = Path().apply {
        moveTo(0f, h * 0.60f)
        lineTo(w * 0.28f, h * 0.56f)
        lineTo(w * 0.36f, h * 0.72f)
        lineTo(0f, h * 0.85f)
        close()
    }
    drawPath(cliff, Color(0xFFD97706))
    // Diving motion trail arc
    drawArc(
        color = Color(0xBBFFFFFF),
        startAngle = 210f,
        sweepAngle = 115f,
        useCenter = false,
        topLeft = Offset(w * 0.22f, h * 0.20f),
        size = Size(w * 0.56f, h * 0.52f),
        style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
    )
    // Flipping diver silhouette
    drawCircle(Color(0xFF1E293B), radius = w * 0.055f, center = Offset(w * 0.60f, h * 0.32f))
    drawLine(Color(0xFF1E293B), Offset(w * 0.57f, h * 0.37f), Offset(w * 0.48f, h * 0.46f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
    drawLine(Color(0xFFEF4444), Offset(w * 0.51f, h * 0.43f), Offset(w * 0.46f, h * 0.48f), strokeWidth = w * 0.078f, cap = StrokeCap.Round)
    drawLine(Color(0xFF1E293B), Offset(w * 0.46f, h * 0.48f), Offset(w * 0.38f, h * 0.42f), strokeWidth = w * 0.048f, cap = StrokeCap.Round)
    // Turquoise ocean wave
    drawRect(Brush.verticalGradient(listOf(Color(0xFF06B6D4), Color(0xFF0369A1))), topLeft = Offset(0f, h * 0.72f), size = Size(w, h * 0.28f))
    drawArc(
        Color.White, startAngle = 180f, sweepAngle = 180f, useCenter = false,
        topLeft = Offset(w * 0.14f, h * 0.69f), size = Size(w * 0.72f, h * 0.12f),
        style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawFxIcon() {
    drawRect(Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF312E81), Color(0xFF0F172A))))
    val w = size.width
    val h = size.height
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFFEC4899))),
        topLeft = Offset(w * 0.14f, h * 0.14f),
        size = Size(w * 0.72f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
        style = Stroke(width = w * 0.055f)
    )
    drawCircle(Color(0x44EC4899), radius = w * 0.22f, center = Offset(w * 0.72f, h * 0.28f))
}

private fun DrawScope.drawGoogleIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF6F8FC))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * 0.30f
    val sw = w * 0.135f
    val topLeft = Offset(c.x - r, c.y - r)
    val arcSize = Size(r * 2f, r * 2f)
    // Red top arc
    drawArc(Color(0xFFEA4335), startAngle = 215f, sweepAngle = 105f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(sw, cap = StrokeCap.Butt))
    // Yellow left arc
    drawArc(Color(0xFFFBBC05), startAngle = 140f, sweepAngle = 82f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(sw, cap = StrokeCap.Butt))
    // Green bottom arc
    drawArc(Color(0xFF34A853), startAngle = 42f, sweepAngle = 102f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(sw, cap = StrokeCap.Butt))
    // Blue right arc
    drawArc(Color(0xFF4285F4), startAngle = -8f, sweepAngle = 54f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(sw, cap = StrokeCap.Butt))
    // Blue crossbar
    drawLine(Color(0xFF4285F4), start = Offset(c.x, c.y), end = Offset(c.x + r + sw * 0.42f, c.y), strokeWidth = sw * 0.92f, cap = StrokeCap.Butt)
}

private fun DrawScope.drawPlayGamesIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF2F7F4))))
    val w = size.width
    val h = size.height
    // Green rounded triangle badge
    val tri = Path().apply {
        moveTo(w * 0.24f, h * 0.18f)
        lineTo(w * 0.84f, h * 0.50f)
        lineTo(w * 0.24f, h * 0.82f)
        close()
    }
    drawPath(tri, Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF059669))))
    // Game controller white cutout
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.29f, h * 0.41f),
        size = Size(w * 0.34f, h * 0.18f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawLine(Color(0xFF059669), Offset(w * 0.37f, h * 0.50f), Offset(w * 0.44f, h * 0.50f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
    drawLine(Color(0xFF059669), Offset(w * 0.405f, h * 0.465f), Offset(w * 0.405f, h * 0.535f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF059669), radius = w * 0.022f, center = Offset(w * 0.54f, h * 0.485f))
    drawCircle(Color(0xFF059669), radius = w * 0.022f, center = Offset(w * 0.575f, h * 0.515f))
}

private fun DrawScope.drawPlayStoreIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF6F7FA))))
    val w = size.width
    val h = size.height
    val cx = w * 0.57f
    val cy = h * 0.50f
    // Blue left triangle
    drawPath(
        Path().apply {
            moveTo(w * 0.22f, h * 0.17f)
            lineTo(cx, cy)
            lineTo(w * 0.22f, h * 0.83f)
            close()
        },
        Color(0xFF4285F4)
    )
    // Green top-left ribbon
    drawPath(
        Path().apply {
            moveTo(w * 0.22f, h * 0.17f)
            lineTo(w * 0.67f, h * 0.39f)
            lineTo(cx, cy)
            close()
        },
        Color(0xFF34A853)
    )
    // Red bottom-left ribbon
    drawPath(
        Path().apply {
            moveTo(w * 0.22f, h * 0.83f)
            lineTo(w * 0.67f, h * 0.61f)
            lineTo(cx, cy)
            close()
        },
        Color(0xFFEA4335)
    )
    // Yellow right tip
    drawPath(
        Path().apply {
            moveTo(w * 0.67f, h * 0.39f)
            lineTo(w * 0.84f, h * 0.50f)
            lineTo(w * 0.67f, h * 0.61f)
            lineTo(cx, cy)
            close()
        },
        Color(0xFFFBBC05)
    )
}

private fun DrawScope.drawRecorderIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1A1C22), Color(0xFF0A0B0E))))
    val w = size.width
    val h = size.height
    val heights = listOf(0.14f, 0.28f, 0.42f, 0.24f, 0.56f, 0.36f, 0.48f, 0.20f, 0.32f, 0.14f)
    val startX = w * 0.16f
    val step = (w * 0.68f) / (heights.size - 1)
    // Horizontal live timeline marker
    drawLine(Color(0xFFEF4444), Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.84f), strokeWidth = w * 0.025f, cap = StrokeCap.Round)
    heights.forEachIndexed { idx, hf ->
        val x = startX + idx * step
        val half = h * hf / 2f
        val barColor = if (idx == 4 || idx == 5) Color(0xFFFF453A) else Color.White
        drawLine(
            color = barColor,
            start = Offset(x, h * 0.50f - half),
            end = Offset(x, h * 0.50f + half),
            strokeWidth = w * 0.036f,
            cap = StrokeCap.Round
        )
    }
}
