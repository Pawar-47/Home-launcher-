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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = iconSize * 0.09f, bottom = iconSize * 0.07f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = calendarWeekday.take(3).uppercase(),
                    color = Color(0xFFFF3B30),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (9.5f * scale).coerceAtLeast(5.2f).sp,
                    lineHeight = (10.5f * scale).coerceAtLeast(5.8f).sp,
                    letterSpacing = (0.4f * scale).sp
                )
                Text(
                    text = calendarDay,
                    color = Color(0xFF14171F),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = (31f * scale).coerceAtLeast(12f).sp,
                    lineHeight = (31f * scale).coerceAtLeast(12f).sp,
                    letterSpacing = (-1.0f * scale).sp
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
                style = TextStyle(
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFDCE4FF))),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.8).sp,
                    fontSize = (26f * scale).coerceAtLeast(9.5f).sp
                )
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawGmailIcon() {
    drawRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFF3F6FC))))
    val w = size.width
    val h = size.height
    drawLine(Color(0xFFEA4335), Offset(w * 0.18f, h * 0.30f), Offset(w * 0.50f, h * 0.54f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFBBC05), Offset(w * 0.82f, h * 0.30f), Offset(w * 0.50f, h * 0.54f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
    drawLine(Color(0xFF4285F4), Offset(w * 0.18f, h * 0.30f), Offset(w * 0.18f, h * 0.74f), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
    drawLine(Color(0xFF34A853), Offset(w * 0.82f, h * 0.30f), Offset(w * 0.82f, h * 0.74f), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
}

private fun DrawScope.drawNotesIcon() {
    val w = size.width
    val h = size.height
    // Warm cream iPadOS textured notepad paper
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFDFCF8), Color(0xFFF4F1E8), Color(0xFFECE7DB))))
    // Soft amber-gold leatherette header band
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFDE59), Color(0xFFFFC826), Color(0xFFF5B40A))),
        size = Size(w, h * 0.275f)
    )
    // Glossy edge crease highlight on header
    drawLine(Color(0x66FFFFFF), Offset(0f, h * 0.02f), Offset(w, h * 0.02f), strokeWidth = h * 0.015f)
    // Subtle cast shadow beneath leather header
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0x33000000), Color.Transparent)),
        topLeft = Offset(0f, h * 0.275f),
        size = Size(w, h * 0.045f)
    )
    // Authentic perforated tear-line dots directly beneath header
    val dotCount = 16
    val dotGap = w / (dotCount + 1)
    for (i in 1..dotCount) {
        drawCircle(
            color = Color(0xFFB8B2A6),
            radius = (w * 0.012f).coerceAtLeast(0.7f),
            center = Offset(i * dotGap, h * 0.34f)
        )
    }
    // Crisp horizontal ruled lines
    listOf(0.49f, 0.66f, 0.83f).forEach { yf ->
        drawLine(
            color = Color(0xFFD9D3C7),
            start = Offset(w * 0.07f, h * yf),
            end = Offset(w * 0.93f, h * yf),
            strokeWidth = (h * 0.020f).coerceAtLeast(0.9f),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCalendarAltIcon() {
    drawRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFF2F5FA))))
    val w = size.width
    val h = size.height
    drawCircle(Color(0x66FF9800), radius = w * 0.34f, center = Offset(w * 0.38f, h * 0.48f), style = Stroke(w * 0.06f))
    drawCircle(Color(0x662196F3), radius = w * 0.34f, center = Offset(w * 0.62f, h * 0.52f), style = Stroke(w * 0.06f))
}

private fun DrawScope.drawCalendar29Icon() {
    // Pure crisp white ceramic base matching iPadOS Calendar card
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFFFFFFFF), Color(0xFFFDFDFE), Color(0xFFF1F4FA))
        )
    )
    val w = size.width
    val h = size.height
    // Subtle hairline top accent glint
    drawLine(
        color = Color(0x88FFFFFF),
        start = Offset(w * 0.14f, h * 0.02f),
        end = Offset(w * 0.86f, h * 0.02f),
        strokeWidth = (h * 0.015f).coerceAtLeast(0.8f)
    )
}

private fun DrawScope.drawIMovieIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF9368FF), Color(0xFF4222B8))))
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
    drawPath(stroke, Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFFD500F9), Color(0xFFFFEA00))), style = Stroke(width = w * 0.15f, cap = StrokeCap.Round))
}

private fun DrawScope.drawYouTubeIcon() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF5F6FA))))
    drawSoftGlyphShadow(Offset(w * 0.50f, h * 0.74f), w * 0.34f, h * 0.06f, alpha = 0.20f)

    // Authentic bowed YouTube TV-screen lozenge path
    val badge = Path().apply {
        moveTo(w * 0.155f, h * 0.36f)
        cubicTo(w * 0.155f, h * 0.265f, w * 0.22f, h * 0.245f, w * 0.50f, h * 0.245f)
        cubicTo(w * 0.78f, h * 0.245f, w * 0.845f, h * 0.265f, w * 0.845f, h * 0.36f)
        lineTo(w * 0.845f, h * 0.64f)
        cubicTo(w * 0.845f, h * 0.735f, w * 0.78f, h * 0.755f, w * 0.50f, h * 0.755f)
        cubicTo(w * 0.22f, h * 0.755f, w * 0.155f, h * 0.735f, w * 0.155f, h * 0.64f)
        close()
    }
    drawPath(badge, Brush.verticalGradient(listOf(Color(0xFFFF2424), Color(0xFFEC0000), Color(0xFFC80000))))
    // Soft internal top sheen on lozenge
    drawArc(
        color = Color(0x38FFFFFF),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(w * 0.22f, h * 0.265f),
        size = Size(w * 0.56f, h * 0.18f),
        style = Stroke(width = (h * 0.020f).coerceAtLeast(0.8f), cap = StrokeCap.Round)
    )
    // Optically centered white rounded play triangle
    val play = Path().apply {
        moveTo(w * 0.43f, h * 0.38f)
        lineTo(w * 0.64f, h * 0.50f)
        lineTo(w * 0.43f, h * 0.62f)
        close()
    }
    drawPath(play, Color.White)
    drawPath(play, Color.White, style = Stroke(width = w * 0.028f, join = StrokeJoin.Round, cap = StrokeCap.Round))
}

private fun DrawScope.drawNetflixIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1F1F24), Color(0xFF0A0A0D))))
}

private fun DrawScope.drawDisneyPlusIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0C2260), Color(0xFF1E429F))))
    val w = size.width
    val h = size.height
    drawArc(Color(0xFF63D2FF), 190f, 140f, false, Offset(w * 0.12f, h * 0.16f), Size(w * 0.76f, h * 0.50f), style = Stroke(w * 0.045f, cap = StrokeCap.Round))
}

private fun DrawScope.drawSpotifyIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1F2224), Color(0xFF0B0D0E))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Brush.verticalGradient(listOf(Color(0xFF2BE36B), Color(0xFF169F47))), radius = w * 0.36f, center = c)
    listOf(0.36f to 0.075f, 0.49f to 0.065f, 0.61f to 0.055f).forEachIndexed { idx, (yf, sw) ->
        val inset = w * (0.28f + idx * 0.04f)
        drawPath(
            Path().apply { moveTo(inset, h * yf); quadraticTo(w * 0.50f, h * (yf - 0.06f), w - inset, h * (yf + 0.02f)) },
            Color(0xFF101312),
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
    drawRoundRect(Color.White, Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.64f), CornerRadius(w * 0.18f, w * 0.18f), style = Stroke(w * 0.07f))
    drawCircle(Color.White, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(w * 0.07f))
    drawCircle(Color.White, radius = w * 0.04f, center = Offset(w * 0.69f, h * 0.31f))
}

private fun DrawScope.drawWhatsAppIcon() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF6EFB88), Color(0xFF25D366), Color(0xFF11A448))))

    val c = Offset(w * 0.50f, h * 0.48f)
    val r = w * 0.31f

    // Grounded soft shadow behind speech bubble ring
    drawCircle(Color(0x2B000000), radius = r + w * 0.01f, center = Offset(c.x, c.y + h * 0.022f), style = Stroke(w * 0.072f))

    // Seamless outer speech bubble path with smooth curved tail
    val ring = Path().apply {
        addArc(
            Rect(c.x - r, c.y - r, c.x + r, c.y + r),
            startAngleDegrees = 148f,
            sweepAngleDegrees = 328f
        )
        // Smooth tail exit & return curving down-left
        lineTo(w * 0.185f, h * 0.805f)
        close()
    }
    drawPath(ring, Color.White, style = Stroke(width = w * 0.072f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Authentic sculpted curved handset silhouette rotated inside bubble
    rotate(degrees = -42f, pivot = c) {
        drawArc(
            color = Color(0x22000000),
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(c.x - w * 0.17f, c.y - h * 0.06f + h * 0.018f),
            size = Size(w * 0.34f, h * 0.24f),
            style = Stroke(width = w * 0.088f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(c.x - w * 0.17f, c.y - h * 0.06f),
            size = Size(w * 0.34f, h * 0.24f),
            style = Stroke(width = w * 0.086f, cap = StrokeCap.Round)
        )
        // Crisp earpiece & mouthpiece pads
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(c.x - w * 0.21f, c.y + h * 0.01f),
            size = Size(w * 0.105f, h * 0.078f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(c.x + w * 0.105f, c.y + h * 0.01f),
            size = Size(w * 0.105f, h * 0.078f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
    }
}

private fun DrawScope.drawTelegramIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF42C0F0), Color(0xFF1D88CC))))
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
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1E2026), Color(0xFF07070A))))
}

private fun DrawScope.drawClockIcon() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)

    // Deep glossy obsidian housing
    drawRect(Brush.verticalGradient(listOf(Color(0xFF282B34), Color(0xFF0B0D11))))

    // Satin crisp pure white clock dial with subtle recessed inner bezel shadow
    drawCircle(
        Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFFAFAFC), Color(0xFFEAEEF5)),
            center = c,
            radius = w * 0.42f
        ),
        radius = w * 0.415f,
        center = c
    )
    drawCircle(
        color = Color(0x18000000),
        radius = w * 0.41f,
        center = c,
        style = Stroke(width = (w * 0.015f).coerceAtLeast(0.8f))
    )

    // 60 precision tick marks (subtle minute ticks + crisp hour ticks)
    for (i in 0 until 60) {
        val a = (i * 6.0 - 90.0) * PI / 180.0
        val isHour = i % 5 == 0
        val inner = if (isHour) 0.345f else 0.372f
        val outer = 0.395f
        val p1 = Offset(c.x + cos(a).toFloat() * w * inner, c.y + sin(a).toFloat() * h * inner)
        val p2 = Offset(c.x + cos(a).toFloat() * w * outer, c.y + sin(a).toFloat() * h * outer)
        drawLine(
            color = if (isHour) Color(0xFF14171F) else Color(0xFFB0B7C3),
            start = p1,
            end = p2,
            strokeWidth = if (isHour) (w * 0.019f).coerceAtLeast(0.9f) else (w * 0.008f).coerceAtLeast(0.45f),
            cap = StrokeCap.Round
        )
    }

    // Authentic 1–12 numerals symmetrically placed around dial
    val numRadius = w * 0.275f
    val textSizePx = (w * 0.112f).coerceAtLeast(5.5f)
    for (num in 1..12) {
        val a = (num * 30.0 - 90.0) * PI / 180.0
        val pos = Offset(c.x + cos(a).toFloat() * numRadius, c.y + sin(a).toFloat() * numRadius)
        drawDialText(
            text = num.toString(),
            center = pos,
            textSizePx = textSizePx,
            colorArgb = Color(0xFF14171F).toArgb(),
            bold = true
        )
    }

    // Subtle soft drop shadow behind hour & minute hands
    drawLine(Color(0x28000000), Offset(c.x, c.y + h * 0.016f), Offset(w * 0.34f, h * 0.42f), strokeWidth = w * 0.044f, cap = StrokeCap.Round)
    drawLine(Color(0x28000000), Offset(c.x, c.y + h * 0.016f), Offset(w * 0.695f, h * 0.35f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)

    // Classic 10:10 sculpted tapered hands
    drawLine(Color(0xFF111827), c, Offset(w * 0.34f, h * 0.405f), strokeWidth = w * 0.042f, cap = StrokeCap.Round)
    drawLine(Color(0xFF111827), c, Offset(w * 0.695f, h * 0.335f), strokeWidth = w * 0.030f, cap = StrokeCap.Round)

    // Precision Apple orange second hand with counterweight tail
    drawLine(Color(0xFFFF9500), Offset(w * 0.50f, h * 0.43f), Offset(w * 0.50f, h * 0.80f), strokeWidth = (w * 0.018f).coerceAtLeast(0.8f), cap = StrokeCap.Round)

    // Center layered pivot cap
    drawCircle(Color(0xFF111827), radius = w * 0.036f, center = c)
    drawCircle(Color(0xFFFF9500), radius = w * 0.025f, center = c)
    drawCircle(Color.White, radius = w * 0.010f, center = c)
}

private fun DrawScope.drawCalculatorIcon() {
    val w = size.width
    val h = size.height
    // Authentic iPadOS dark matte-obsidian chassis
    drawRect(Brush.verticalGradient(listOf(Color(0xFF282B33), Color(0xFF121318))))

    // Inner softly beveled calculator bezel
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF373A44), Color(0xFF1D1F25))),
        topLeft = Offset(w * 0.13f, h * 0.115f),
        size = Size(w * 0.74f, h * 0.77f),
        cornerRadius = CornerRadius(w * 0.115f, w * 0.115f)
    )
    drawRoundRect(
        color = Color(0x28FFFFFF),
        topLeft = Offset(w * 0.13f, h * 0.115f),
        size = Size(w * 0.74f, h * 0.77f),
        cornerRadius = CornerRadius(w * 0.115f, w * 0.115f),
        style = Stroke(width = (w * 0.012f).coerceAtLeast(0.7f))
    )

    // Recessed glossy display window
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFEDF1F7), Color(0xFFC9D1DC))),
        topLeft = Offset(w * 0.20f, h * 0.18f),
        size = Size(w * 0.60f, h * 0.17f),
        cornerRadius = CornerRadius(w * 0.045f, w * 0.045f)
    )
    drawDialText(
        text = "128",
        center = Offset(w * 0.65f, h * 0.268f),
        textSizePx = (w * 0.105f).coerceAtLeast(5.5f),
        colorArgb = Color(0xFF1F2937).toArgb(),
        bold = true
    )

    // Iconic iPadOS 3x3 sculpted round buttons with glowing orange right column
    val labels = listOf(
        listOf("7", "8", "×"),
        listOf("4", "5", "−"),
        listOf("1", "2", "=")
    )
    for (r in 0..2) {
        for (c in 0..2) {
            val left = w * (0.20f + c * 0.21f)
            val top = h * (0.405f + r * 0.145f)
            val bw = w * 0.175f
            val bh = h * 0.112f
            val isOp = c == 2
            val btnBrush = if (isOp) {
                Brush.verticalGradient(listOf(Color(0xFFFFB533), Color(0xFFFF8C00)))
            } else if (r == 0 && c < 2) {
                Brush.verticalGradient(listOf(Color(0xFF8C929E), Color(0xFF636873)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFF676C78), Color(0xFF474B54)))
            }
            // Button shadow
            drawRoundRect(
                color = Color(0x38000000),
                topLeft = Offset(left, top + h * 0.012f),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(bw * 0.34f, bw * 0.34f)
            )
            // Button face
            drawRoundRect(
                brush = btnBrush,
                topLeft = Offset(left, top),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(bw * 0.34f, bw * 0.34f)
            )
            // Crisp top highlight sheen
            drawLine(
                color = Color(0x45FFFFFF),
                start = Offset(left + bw * 0.25f, top + bh * 0.15f),
                end = Offset(left + bw * 0.75f, top + bh * 0.15f),
                strokeWidth = (h * 0.010f).coerceAtLeast(0.5f),
                cap = StrokeCap.Round
            )
            drawDialText(
                text = labels[r][c],
                center = Offset(left + bw / 2f, top + bh / 2f),
                textSizePx = (w * (if (isOp) 0.095f else 0.072f)).coerceAtLeast(4.5f),
                colorArgb = Color.White.toArgb(),
                bold = true
            )
        }
    }
}

private fun DrawScope.drawChatGptIcon() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    // Rich luminous emerald-jade OpenAI backdrop
    drawRect(
        Brush.radialGradient(
            colors = listOf(Color(0xFF28DAA5), Color(0xFF10A37F), Color(0xFF077358)),
            center = Offset(w * 0.50f, h * 0.32f),
            radius = w * 0.85f
        )
    )
    // Soft shadow beneath woven knot
    drawSoftGlyphShadow(Offset(c.x, c.y + h * 0.03f), w * 0.32f, h * 0.30f, alpha = 0.22f)

    // Interlocking 6-loop rounded hexagonal ribbon knot
    val sw = w * 0.056f
    for (i in 0 until 6) {
        rotate(degrees = i * 60f, pivot = c) {
            val loop = Path().apply {
                moveTo(c.x - w * 0.08f, c.y - h * 0.06f)
                lineTo(c.x - w * 0.08f, c.y - h * 0.24f)
                cubicTo(c.x - w * 0.08f, c.y - h * 0.355f, c.x + w * 0.145f, c.y - h * 0.355f, c.x + w * 0.145f, c.y - h * 0.20f)
                lineTo(c.x + w * 0.145f, c.y - h * 0.055f)
            }
            // Subtle dark outline for visible woven depth overlap
            drawPath(
                path = loop,
                color = Color(0x30044F3B),
                style = Stroke(width = sw + w * 0.022f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Crisp pure white interlocking ribbon
            drawPath(
                path = loop,
                color = Color.White,
                style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
    // Crisp hollow hexagonal center
    val innerHex = Path().apply {
        for (i in 0 until 6) {
            val a = (i * 60.0 - 90.0) * PI / 180.0
            val x = c.x + cos(a).toFloat() * w * 0.082f
            val y = c.y + sin(a).toFloat() * h * 0.082f
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(innerHex, Color(0xFF10A37F))
}

private fun DrawScope.drawFirefoxIcon() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.515f)
    // Deep cosmos nebula indigo-violet backdrop
    drawRect(
        Brush.radialGradient(
            colors = listOf(Color(0xFF6B28D9), Color(0xFF281259), Color(0xFF11072B)),
            center = Offset(w * 0.50f, h * 0.45f),
            radius = w * 0.78f
        )
    )
    // Subtle magenta nebula glow behind globe
    drawCircle(
        Brush.radialGradient(listOf(Color(0x55FF2D95), Color.Transparent)),
        radius = w * 0.42f,
        center = Offset(w * 0.52f, h * 0.48f)
    )
    // Luminous blue-violet glass planet globe
    drawCircle(
        Brush.radialGradient(
            colors = listOf(Color(0xFF93D9FF), Color(0xFF3B82F6), Color(0xFF5B21B6), Color(0xFF2E1065)),
            center = Offset(c.x - w * 0.07f, c.y - h * 0.07f),
            radius = w * 0.31f
        ),
        radius = w * 0.275f,
        center = c
    )
    // Sweeping glossy lower fox body wrapping globe
    val body = Path().apply {
        moveTo(w * 0.22f, h * 0.44f)
        cubicTo(w * 0.14f, h * 0.65f, w * 0.31f, h * 0.85f, w * 0.55f, h * 0.84f)
        cubicTo(w * 0.78f, h * 0.83f, w * 0.87f, h * 0.60f, w * 0.79f, h * 0.38f)
        cubicTo(w * 0.75f, h * 0.55f, w * 0.62f, h * 0.69f, w * 0.45f, h * 0.68f)
        cubicTo(w * 0.32f, h * 0.67f, w * 0.27f, h * 0.55f, w * 0.22f, h * 0.44f)
        close()
    }
    drawPath(
        body,
        Brush.linearGradient(
            colors = listOf(Color(0xFFFFD54F), Color(0xFFFF7A00), Color(0xFFFF2455), Color(0xFF9D174D)),
            start = Offset(w * 0.78f, h * 0.32f),
            end = Offset(w * 0.24f, h * 0.82f)
        )
    )
    // Vibrant bushy golden flame tip curving across top-right
    val tail = Path().apply {
        moveTo(w * 0.54f, h * 0.15f)
        cubicTo(w * 0.73f, h * 0.17f, w * 0.86f, h * 0.34f, w * 0.79f, h * 0.52f)
        cubicTo(w * 0.75f, h * 0.40f, w * 0.66f, h * 0.33f, w * 0.54f, h * 0.27f)
        close()
    }
    drawPath(tail, Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFAB00), Color(0xFFFF5722))))
    // Pointed stylized fox ear & glowing forehead sweep
    val ear = Path().apply {
        moveTo(w * 0.24f, h * 0.43f)
        lineTo(w * 0.26f, h * 0.24f)
        quadraticTo(w * 0.38f, h * 0.28f, w * 0.43f, h * 0.37f)
        close()
    }
    drawPath(ear, Brush.verticalGradient(listOf(Color(0xFFFF7043), Color(0xFFFF2D55))))
}

private fun DrawScope.drawFlipDivingIcon() {
    val w = size.width
    val h = size.height
    // Vibrant sunlit tropical sky
    drawRect(Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0EA5E9), Color(0xFF0369A1))))
    // Warm sun disc & soft atmospheric glow
    drawCircle(Brush.radialGradient(listOf(Color(0xEEFFF59D), Color.Transparent)), radius = w * 0.26f, center = Offset(w * 0.76f, h * 0.22f))
    drawCircle(Color(0xFFFFE57F), radius = w * 0.105f, center = Offset(w * 0.76f, h * 0.22f))
    // Soft horizon cloud puffs
    drawOval(Color(0x38FFFFFF), topLeft = Offset(w * 0.08f, h * 0.24f), size = Size(w * 0.28f, h * 0.10f))
    drawOval(Color(0x2EFFFFFF), topLeft = Offset(w * 0.22f, h * 0.21f), size = Size(w * 0.24f, h * 0.10f))

    // Layered sunlit cliff ledge with lush grass cap
    val cliff = Path().apply {
        moveTo(0f, h * 0.56f); lineTo(w * 0.30f, h * 0.53f); lineTo(w * 0.39f, h * 0.75f); lineTo(0f, h * 0.85f); close()
    }
    drawPath(cliff, Brush.verticalGradient(listOf(Color(0xFFD97706), Color(0xFF92400E))))
    drawPath(
        Path().apply { moveTo(0f, h * 0.55f); lineTo(w * 0.305f, h * 0.525f); lineTo(w * 0.29f, h * 0.575f); lineTo(0f, h * 0.59f); close() },
        Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A)))
    )

    // Motion arc trail behind backflipping diver
    drawArc(
        color = Color(0xCCFFFFFF),
        startAngle = 212f,
        sweepAngle = 112f,
        useCenter = false,
        topLeft = Offset(w * 0.21f, h * 0.19f),
        size = Size(w * 0.56f, h * 0.52f),
        style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
    )
    // Articulated mid-air silhouette diver in red swim shorts
    drawCircle(Color(0xFF0F172A), radius = w * 0.056f, center = Offset(w * 0.61f, h * 0.31f))
    drawLine(Color(0xFF0F172A), Offset(w * 0.575f, h * 0.365f), Offset(w * 0.48f, h * 0.46f), strokeWidth = w * 0.072f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFF3B30), Offset(w * 0.51f, h * 0.425f), Offset(w * 0.455f, h * 0.485f), strokeWidth = w * 0.078f, cap = StrokeCap.Round)
    drawLine(Color(0xFF0F172A), Offset(w * 0.455f, h * 0.485f), Offset(w * 0.37f, h * 0.42f), strokeWidth = w * 0.048f, cap = StrokeCap.Round)
    drawLine(Color(0xFF0F172A), Offset(w * 0.55f, h * 0.39f), Offset(w * 0.65f, h * 0.45f), strokeWidth = w * 0.038f, cap = StrokeCap.Round)

    // Deep shimmering ocean + frothy white splash crown
    drawRect(
        Brush.verticalGradient(listOf(Color(0xFF22D3EE), Color(0xFF0284C7), Color(0xFF075985))),
        topLeft = Offset(0f, h * 0.725f),
        size = Size(w, h * 0.275f)
    )
    drawArc(Color.White, 180f, 180f, false, Offset(w * 0.14f, h * 0.695f), Size(w * 0.72f, h * 0.11f), style = Stroke(w * 0.032f, cap = StrokeCap.Round))
    drawCircle(Color(0xCCFFFFFF), radius = w * 0.022f, center = Offset(w * 0.34f, h * 0.675f))
    drawCircle(Color(0xBBFFFFFF), radius = w * 0.018f, center = Offset(w * 0.66f, h * 0.67f))
}

private fun DrawScope.drawFxIcon() {
    val w = size.width
    val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF212844), Color(0xFF312466), Color(0xFF0F1326))))
    drawCircle(Brush.radialGradient(listOf(Color(0x70EC4899), Color.Transparent)), radius = w * 0.40f, center = Offset(w * 0.78f, h * 0.24f))
    drawCircle(Brush.radialGradient(listOf(Color(0x6638BDF8), Color.Transparent)), radius = w * 0.38f, center = Offset(w * 0.22f, h * 0.78f))
    // Outer chamfered dual-gradient glowing frame
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF67E8F9), Color(0xFF818CF8), Color(0xFFF472B6))),
        topLeft = Offset(w * 0.13f, h * 0.13f),
        size = Size(w * 0.74f, h * 0.74f),
        cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
        style = Stroke(width = w * 0.056f)
    )
    drawRoundRect(
        color = Color(0x33FFFFFF),
        topLeft = Offset(w * 0.165f, h * 0.165f),
        size = Size(w * 0.67f, h * 0.67f),
        cornerRadius = CornerRadius(w * 0.17f, w * 0.17f),
        style = Stroke(width = (w * 0.014f).coerceAtLeast(0.7f))
    )
}

private fun DrawScope.drawGoogleIcon() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * 0.305f
    val sw = w * 0.138f
    val topLeft = Offset(c.x - r, c.y - r)
    val arcSize = Size(r * 2f, r * 2f)

    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF4F7FD))))
    drawSoftGlyphShadow(Offset(c.x, c.y + h * 0.04f), w * 0.34f, h * 0.34f, alpha = 0.09f)

    // Smooth blended 4-color Google G via saveLayer SrcIn masking
    drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(0f, 0f, w, h), Paint())
        // Exact G mask silhouette: continuous from just below 3 o'clock clockwise around to ~1:45
        drawArc(Color.Black, -6f, 326f, false, topLeft, arcSize, style = Stroke(sw, cap = StrokeCap.Butt))
        drawLine(Color.Black, Offset(c.x - sw * 0.04f, c.y), Offset(c.x + r + sw * 0.44f, c.y), strokeWidth = sw * 0.90f, cap = StrokeCap.Butt)
        // Clip sweep gradient right inside the exact G silhouette
        drawRect(
            brush = Brush.sweepGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFF4285F4), // Blue right bar & lower-right curve
                    0.13f to Color(0xFF4285F4),
                    0.22f to Color(0xFF34A853), // Green bottom
                    0.38f to Color(0xFF34A853),
                    0.46f to Color(0xFFFBBC05), // Yellow lower-left
                    0.60f to Color(0xFFFBBC05),
                    0.69f to Color(0xFFEA4335), // Red top
                    0.91f to Color(0xFFEA4335),
                    0.98f to Color(0xFF4285F4),
                    1.00f to Color(0xFF4285F4)
                ),
                center = c
            ),
            blendMode = BlendMode.SrcIn
        )
        canvas.restore()
    }
    // Crisp straight blue crossbar right edge
    drawLine(
        color = Color(0xFF4285F4),
        start = Offset(c.x - sw * 0.02f, c.y),
        end = Offset(c.x + r + sw * 0.43f, c.y),
        strokeWidth = sw * 0.89f,
        cap = StrokeCap.Butt
    )
}

private fun DrawScope.drawPlayGamesIcon() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF0F9F4))))
    drawSoftGlyphShadow(Offset(w * 0.48f, h * 0.78f), w * 0.28f, h * 0.055f, alpha = 0.16f)

    // Rounded emerald-green Play prism triangle
    val tri = Path().apply {
        moveTo(w * 0.24f, h * 0.19f)
        lineTo(w * 0.82f, h * 0.50f)
        lineTo(w * 0.24f, h * 0.81f)
        close()
    }
    val emeraldBrush = Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF10B981), Color(0xFF047857)))
    drawPath(tri, emeraldBrush)
    drawPath(tri, emeraldBrush, style = Stroke(width = w * 0.06f, join = StrokeJoin.Round))

    // Sculpted white game controller inside Play triangle
    drawRoundRect(
        color = Color(0x28000000),
        topLeft = Offset(w * 0.28f, h * 0.425f),
        size = Size(w * 0.35f, h * 0.18f),
        cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.28f, h * 0.41f),
        size = Size(w * 0.35f, h * 0.18f),
        cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
    )
    // D-pad cross
    drawLine(Color(0xFF059669), Offset(w * 0.355f, h * 0.50f), Offset(w * 0.435f, h * 0.50f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
    drawLine(Color(0xFF059669), Offset(w * 0.395f, h * 0.46f), Offset(w * 0.395f, h * 0.54f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
    // Action micro buttons
    drawCircle(Color(0xFF059669), radius = w * 0.022f, center = Offset(w * 0.535f, h * 0.482f))
    drawCircle(Color(0xFF059669), radius = w * 0.022f, center = Offset(w * 0.575f, h * 0.518f))
}

private fun DrawScope.drawPlayStoreIcon() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF3F6FC))))
    drawSoftGlyphShadow(Offset(w * 0.47f, h * 0.78f), w * 0.28f, h * 0.055f, alpha = 0.15f)

    val cx = w * 0.565f
    val cy = h * 0.50f
    // Rounded-feel 4-facet Play prism (matching modern Google Play Store icon)
    val leftFacet = Path().apply { moveTo(w * 0.23f, h * 0.18f); lineTo(cx, cy); lineTo(w * 0.23f, h * 0.82f); close() }
    val topFacet = Path().apply { moveTo(w * 0.23f, h * 0.18f); lineTo(w * 0.675f, h * 0.395f); lineTo(cx, cy); close() }
    val botFacet = Path().apply { moveTo(w * 0.23f, h * 0.82f); lineTo(w * 0.675f, h * 0.605f); lineTo(cx, cy); close() }
    val tipFacet = Path().apply { moveTo(w * 0.675f, h * 0.395f); lineTo(w * 0.825f, h * 0.50f); lineTo(w * 0.675f, h * 0.605f); lineTo(cx, cy); close() }

    val blue = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF2563EB)))
    val green = Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A)))
    val red = Brush.linearGradient(listOf(Color(0xFFFF5252), Color(0xFFDC2626)))
    val yellow = Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFF59E0B)))

    // Round joins soften outer prism tips cleanly
    val rsw = w * 0.036f
    drawPath(leftFacet, blue, style = Stroke(rsw, join = StrokeJoin.Round))
    drawPath(topFacet, green, style = Stroke(rsw, join = StrokeJoin.Round))
    drawPath(botFacet, red, style = Stroke(rsw, join = StrokeJoin.Round))
    drawPath(tipFacet, yellow, style = Stroke(rsw, join = StrokeJoin.Round))
    drawPath(leftFacet, blue)
    drawPath(topFacet, green)
    drawPath(botFacet, red)
    drawPath(tipFacet, yellow)
}

private fun DrawScope.drawRecorderIcon() {
    val w = size.width
    val h = size.height
    // Deep matte-obsidian Voice Memos housing
    drawRect(Brush.verticalGradient(listOf(Color(0xFF262A34), Color(0xFF0A0B0F))))

    // Soft warm crimson glow behind active playhead
    drawCircle(
        Brush.radialGradient(listOf(Color(0x38FF3B30), Color.Transparent)),
        radius = w * 0.36f,
        center = Offset(w * 0.50f, h * 0.50f)
    )

    val heights = listOf(0.12f, 0.25f, 0.42f, 0.24f, 0.58f, 0.40f, 0.52f, 0.24f, 0.36f, 0.19f, 0.11f)
    val startX = w * 0.145f
    val step = (w * 0.71f) / (heights.size - 1)
    // Symmetric speech waveform bars
    heights.forEachIndexed { idx, hf ->
        val x = startX + idx * step
        val half = h * hf / 2f
        val barColor = if (idx == 4 || idx == 5 || idx == 6) Color(0xFFFF453A) else Color(0xFFF3F4F6)
        drawLine(barColor, Offset(x, h * 0.50f - half), Offset(x, h * 0.50f + half), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
    }
    // Authentic Apple Signal Red vertical playhead line with glowing top dot
    drawLine(Color(0xFFFF3B30), Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.86f), strokeWidth = (w * 0.022f).coerceAtLeast(1f), cap = StrokeCap.Round)
    drawCircle(Color(0xFFFF3B30), radius = w * 0.036f, center = Offset(w * 0.50f, h * 0.14f))
}

private fun DrawScope.drawGameRacingIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF3A4D7A), Color(0xFF1B243B))))
    val w = size.width
    val h = size.height
    drawRect(Color(0xFF374151), Offset(0f, h * 0.58f), Size(w, h * 0.42f))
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
    drawPath(Path().apply { moveTo(0f, h * 0.80f); lineTo(w * 0.35f, h * 0.48f); lineTo(w * 0.65f, h * 0.70f); lineTo(w, h * 0.42f); lineTo(w, h); lineTo(0f, h); close() }, Color(0xFF2D1E3E))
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
    drawRoundRect(Color.White, Offset(w * 0.24f, h * 0.62f), Size(w * 0.52f, h * 0.20f), CornerRadius(w * 0.10f, w * 0.10f))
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
    drawArc(Color.White, 20f, 140f, false, Offset(w * 0.24f, h * 0.44f), Size(w * 0.52f, h * 0.26f), style = Stroke(w * 0.05f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
