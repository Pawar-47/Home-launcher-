package com.example.ui.icons

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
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
    // Only apply hardware shadow on full-size icons; skip on tiny thumbnails to cut GPU overdraw
    val applyShadow = showShadow && size >= 36.dp
    val shadowModifier = if (applyShadow) {
        modifier
            .shadow(
                elevation = (size.value * 0.11f).coerceIn(3f, 8f).dp,
                shape = PadSquircleShape,
                ambientColor = Color(0x55000000),
                spotColor = Color(0x78000000)
            )
            .clip(PadSquircleShape)
    } else {
        modifier.clip(PadSquircleShape)
    }

    val density = LocalDensity.current
    // Quantize cache resolution buckets so slight orientation sizing changes reuse sharp cached bitmaps
    val bucketPx = remember(size, density) {
        val raw = with(density) { size.toPx() }
        when {
            raw <= 72f -> 72
            raw <= 144f -> 144
            raw <= 216f -> 216
            else -> 256
        }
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
            val bitmap = remember(drawableIcon, bucketPx) {
                val key = "drw_${System.identityHashCode(drawableIcon)}_$bucketPx"
                PadIconBitmapCache.get(key) ?: drawableToBitmap(drawableIcon, bucketPx)
                    .asImageBitmap()
                    .also { PadIconBitmapCache.put(key, it) }
            }
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val iconBitmap = remember(style, bucketPx, density) {
                val cacheKey = "vec_${style.name}_$bucketPx"
                PadIconBitmapCache.get(cacheKey) ?: renderVectorIconToBitmap(
                    style = style,
                    pxSize = bucketPx,
                    density = density,
                    calendarDay = calendarDay,
                    calendarWeekday = calendarWeekday
                ).also { PadIconBitmapCache.put(cacheKey, it) }
            }
            Image(
                bitmap = iconBitmap,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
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

private fun renderVectorIconToBitmap(
    style: IconStyle,
    pxSize: Int,
    density: androidx.compose.ui.unit.Density,
    calendarDay: String,
    calendarWeekday: String
): ImageBitmap {
    val bmp = ImageBitmap(pxSize, pxSize)
    val canvas = ComposeCanvas(bmp)
    val drawScope = CanvasDrawScope()
    drawScope.draw(
        density = density,
        layoutDirection = LayoutDirection.Ltr,
        canvas = canvas,
        size = Size(pxSize.toFloat(), pxSize.toFloat())
    ) {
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
        drawOpticalGlassRim(isLightBase = style in lightBaseStyles)
    }
    return bmp
}

private val lightBaseStyles = setOf(
    IconStyle.FILES,
    IconStyle.REMINDERS,
    IconStyle.HOME,
    IconStyle.NEWS,
    IconStyle.SAFARI,
    IconStyle.PHOTOS,
    IconStyle.CALENDAR_29,
    IconStyle.CALENDAR_ALT,
    IconStyle.GOOGLE,
    IconStyle.PLAY_STORE,
    IconStyle.PLAY_GAMES,
    IconStyle.YOUTUBE,
    IconStyle.GMAIL,
    IconStyle.NOTES
)

private fun drawableToBitmap(drawable: Drawable, targetPx: Int): Bitmap {
    val size = targetPx.coerceIn(72, 256)
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bmp
}

private fun DrawScope.drawFaceTimeIcon() {
    drawRect(
        Brush.verticalGradient(listOf(Color(0xFF67FB7E), Color(0xFF28D64A), Color(0xFF13AC30)))
    )
    val w = size.width
    val h = size.height
    drawSoftGlyphShadow(Offset(w * 0.48f, h * 0.72f), w * 0.34f, h * 0.06f, alpha = 0.22f)
    // Rounded camera body with pearl inner gradient
    drawRoundRect(
        color = Color(0x28000000),
        topLeft = Offset(w * 0.16f, h * 0.325f),
        size = Size(w * 0.46f, h * 0.39f),
        cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE7FBEF))),
        topLeft = Offset(w * 0.16f, h * 0.305f),
        size = Size(w * 0.46f, h * 0.39f),
        cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
    )
    // Smooth rounded wedge lens
    val lens = Path().apply {
        moveTo(w * 0.64f, h * 0.44f)
        lineTo(w * 0.80f, h * 0.32f)
        quadraticTo(w * 0.85f, h * 0.30f, w * 0.85f, h * 0.36f)
        lineTo(w * 0.85f, h * 0.64f)
        quadraticTo(w * 0.85f, h * 0.70f, w * 0.80f, h * 0.68f)
        lineTo(w * 0.64f, h * 0.56f)
        close()
    }
    drawPath(lens, Brush.verticalGradient(listOf(Color.White, Color(0xFFE2F9E9))))
}

private fun DrawScope.drawFilesIcon() {
    val w = size.width
    val h = size.height
    // Pure pearl-white ceramic background with subtle radial depth
    drawRect(
        Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF3F7FD), Color(0xFFEBF1FA)),
            center = Offset(w * 0.50f, h * 0.38f),
            radius = w * 0.75f
        )
    )
    // Grounded soft ambient shadow underneath folder
    drawSoftGlyphShadow(Offset(w * 0.50f, h * 0.785f), w * 0.37f, h * 0.055f, alpha = 0.20f)

    // Back folder wall + smooth Apple rounded tab
    val tabPath = Path().apply {
        moveTo(w * 0.15f, h * 0.29f)
        quadraticTo(w * 0.15f, h * 0.23f, w * 0.21f, h * 0.23f)
        lineTo(w * 0.36f, h * 0.23f)
        cubicTo(w * 0.42f, h * 0.23f, w * 0.43f, h * 0.30f, w * 0.49f, h * 0.30f)
        lineTo(w * 0.79f, h * 0.30f)
        quadraticTo(w * 0.85f, h * 0.30f, w * 0.85f, h * 0.36f)
        lineTo(w * 0.85f, h * 0.72f)
        quadraticTo(w * 0.85f, h * 0.77f, w * 0.79f, h * 0.77f)
        lineTo(w * 0.21f, h * 0.77f)
        quadraticTo(w * 0.15f, h * 0.77f, w * 0.15f, h * 0.72f)
        close()
    }
    drawPath(tabPath, Brush.verticalGradient(listOf(Color(0xFF3EA5FF), Color(0xFF0E76E8), Color(0xFF0A5CC0))))

    // Crisp recessed white document sheet peeking inside folder cavity
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFDDEAFF))),
        topLeft = Offset(w * 0.20f, h * 0.33f),
        size = Size(w * 0.60f, h * 0.14f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    // Soft internal shadow between document and front flap
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0x00000000), Color(0x28052F6B))),
        topLeft = Offset(w * 0.14f, h * 0.34f),
        size = Size(w * 0.72f, h * 0.055f)
    )

    // Front cerulean glass folder flap with multi-stop depth
    val frontRect = Offset(w * 0.135f, h * 0.375f)
    val frontSize = Size(w * 0.73f, h * 0.40f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF83DBFF), Color(0xFF3AB2FF), Color(0xFF1585F5), Color(0xFF0E6CE0))
        ),
        topLeft = frontRect,
        size = frontSize,
        cornerRadius = CornerRadius(w * 0.072f, w * 0.072f)
    )
    // Top embossed specular ridge across front flap
    drawLine(
        color = Color(0xBBFFFFFF),
        start = Offset(w * 0.19f, h * 0.398f),
        end = Offset(w * 0.81f, h * 0.398f),
        strokeWidth = (h * 0.016f).coerceAtLeast(1f),
        cap = StrokeCap.Round
    )
    // Authentic horizontal recessed crease line near top third of flap
    drawLine(
        color = Color(0x2E043678),
        start = Offset(w * 0.145f, h * 0.44f),
        end = Offset(w * 0.855f, h * 0.44f),
        strokeWidth = (h * 0.012f).coerceAtLeast(0.8f)
    )
    drawLine(
        color = Color(0x45FFFFFF),
        start = Offset(w * 0.145f, h * 0.453f),
        end = Offset(w * 0.855f, h * 0.453f),
        strokeWidth = (h * 0.010f).coerceAtLeast(0.6f)
    )
    // Subtle embossed center oval groove on bottom-middle of flap
    drawRoundRect(
        color = Color(0x1E084699),
        topLeft = Offset(w * 0.135f, h * 0.715f),
        size = Size(w * 0.73f, h * 0.06f),
        cornerRadius = CornerRadius(w * 0.055f, w * 0.055f)
    )
    // Subtle crisp border framing folder flap
    drawRoundRect(
        color = Color(0x22042B61),
        topLeft = frontRect,
        size = frontSize,
        cornerRadius = CornerRadius(w * 0.072f, w * 0.072f),
        style = Stroke(width = (w * 0.010f).coerceAtLeast(0.6f))
    )
}

private fun DrawScope.drawRemindersIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF2F5FA))))
    val w = size.width
    val h = size.height
    val colors = listOf(Color(0xFF0A84FF), Color(0xFFFF3B30), Color(0xFFFF9500))
    val ys = listOf(0.28f, 0.50f, 0.72f)
    ys.forEachIndexed { idx, yf ->
        drawCircle(color = colors[idx].copy(alpha = 0.22f), radius = w * 0.088f, center = Offset(w * 0.23f, h * yf))
        drawCircle(
            brush = Brush.verticalGradient(listOf(colors[idx].copy(alpha = 0.88f), colors[idx])),
            radius = w * 0.062f,
            center = Offset(w * 0.23f, h * yf)
        )
        drawLine(
            color = Color(0xFFD1D6DF),
            start = Offset(w * 0.37f, h * yf),
            end = Offset(w * 0.82f, h * yf),
            strokeWidth = h * 0.044f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMapsIcon() {
    val w = size.width
    val h = size.height
    drawRect(Color(0xFFF8E8A2))
    drawRect(
        Brush.verticalGradient(listOf(Color(0xFF7AE872), Color(0xFF43C751))),
        topLeft = Offset.Zero,
        size = Size(w * 0.45f, h * 0.45f)
    )
    drawRect(
        Brush.verticalGradient(listOf(Color(0xFF56B7FF), Color(0xFF2384F2))),
        topLeft = Offset(w * 0.48f, h * 0.52f),
        size = Size(w * 0.52f, h * 0.48f)
    )
    drawLine(Color.White, Offset(0f, h * 0.47f), Offset(w, h * 0.47f), strokeWidth = h * 0.135f)
    drawLine(Color.White, Offset(w * 0.46f, 0f), Offset(w * 0.46f, h), strokeWidth = w * 0.135f)
    drawLine(Color(0xFFFFC107), Offset(0f, h * 0.47f), Offset(w, h * 0.47f), strokeWidth = h * 0.052f)
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFE06BF8), Color(0xFF8E24AA))),
        radius = w * 0.155f,
        center = Offset(w * 0.72f, h * 0.24f)
    )
    drawCircle(Color(0x36000000), radius = w * 0.245f, center = Offset(w * 0.46f, h * 0.605f))
    drawCircle(
        Brush.verticalGradient(listOf(Color(0xFF52ACFF), Color(0xFF0A6BFF))),
        radius = w * 0.225f,
        center = Offset(w * 0.46f, h * 0.58f)
    )
    drawCircle(Color.White, radius = w * 0.225f, center = Offset(w * 0.46f, h * 0.58f), style = Stroke(width = w * 0.042f))
    val arrow = Path().apply {
        moveTo(w * 0.46f, h * 0.44f)
        lineTo(w * 0.565f, h * 0.695f)
        lineTo(w * 0.46f, h * 0.635f)
        lineTo(w * 0.355f, h * 0.695f)
        close()
    }
    drawPath(arrow, Color.White)
}

private fun DrawScope.drawHomeIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF6F1E8))))
    val w = size.width
    val h = size.height
    drawSoftGlyphShadow(Offset(w * 0.50f, h * 0.80f), w * 0.28f, h * 0.05f, alpha = 0.16f)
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
    drawPath(roofOuter, Brush.verticalGradient(listOf(Color(0xFFFFD84A), Color(0xFFFF9500), Color(0xFFE86900))))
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
        Color.White,
        Offset(w * 0.41f, h * 0.54f),
        Size(w * 0.18f, h * 0.23f),
        CornerRadius(w * 0.045f, w * 0.045f)
    )
}

private fun DrawScope.drawCameraIcon() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.545f)

    // Brushed satin anodized aluminum backdrop with soft radial dome
    drawRect(
        Brush.radialGradient(
            colors = listOf(Color(0xFFF3F5F8), Color(0xFFD9DEE6), Color(0xFFB3B9C5)),
            center = Offset(w * 0.50f, h * 0.35f),
            radius = w * 0.85f
        )
    )
    // Ultra-subtle horizontal brushed aluminum grain lines
    for (i in 0 until 20) {
        val y = (i / 20f) * h
        drawLine(
            color = if (i % 2 == 0) Color(0x09FFFFFF) else Color(0x08000000),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = (h / 42f).coerceAtLeast(0.6f)
        )
    }

    // Soft grounded contact shadow beneath camera housing
    drawSoftGlyphShadow(Offset(w * 0.50f, h * 0.78f), w * 0.39f, h * 0.06f, alpha = 0.28f)

    // Tiny raised chrome shutter button on right shoulder
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF9CA3AF), Color(0xFF4B5563))),
        topLeft = Offset(w * 0.69f, h * 0.245f),
        size = Size(w * 0.11f, h * 0.055f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )

    // Angled dark titanium pentaprism viewfinder bump with beveled edges
    val prismShadow = Path().apply {
        moveTo(w * 0.31f, h * 0.31f)
        lineTo(w * 0.38f, h * 0.195f)
        lineTo(w * 0.62f, h * 0.195f)
        lineTo(w * 0.69f, h * 0.31f)
        close()
    }
    drawPath(prismShadow, Brush.verticalGradient(listOf(Color(0xFF4D525E), Color(0xFF282B33))))
    drawLine(
        color = Color(0x66FFFFFF),
        start = Offset(w * 0.39f, h * 0.205f),
        end = Offset(w * 0.61f, h * 0.205f),
        strokeWidth = (h * 0.015f).coerceAtLeast(0.8f),
        cap = StrokeCap.Round
    )

    // Main dark anodized metallic camera body
    drawRoundRect(
        color = Color(0x38000000),
        topLeft = Offset(w * 0.125f, h * 0.305f),
        size = Size(w * 0.75f, h * 0.485f),
        cornerRadius = CornerRadius(w * 0.095f, w * 0.095f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF494E5A), Color(0xFF282B34), Color(0xFF191C23))
        ),
        topLeft = Offset(w * 0.125f, h * 0.285f),
        size = Size(w * 0.75f, h * 0.48f),
        cornerRadius = CornerRadius(w * 0.095f, w * 0.095f)
    )
    // Satin top highlight bevel across camera shoulders
    drawLine(
        color = Color(0x5AFFFFFF),
        start = Offset(w * 0.18f, h * 0.302f),
        end = Offset(w * 0.82f, h * 0.302f),
        strokeWidth = (h * 0.013f).coerceAtLeast(0.8f),
        cap = StrokeCap.Round
    )

    // Grip dot subtle accent on left edge
    drawLine(
        color = Color(0x18FFFFFF),
        start = Offset(w * 0.17f, h * 0.37f),
        end = Offset(w * 0.17f, h * 0.69f),
        strokeWidth = (w * 0.014f).coerceAtLeast(0.8f),
        cap = StrokeCap.Round
    )

    // Raised recessed outer lens collar shadow
    drawCircle(Color(0x55000000), radius = w * 0.228f, center = Offset(c.x, c.y + h * 0.012f))
    // Outer brushed chrome chamfered barrel ring
    drawCircle(
        Brush.linearGradient(
            listOf(Color(0xFF8A919E), Color(0xFF333740), Color(0xFF707785)),
            start = Offset(c.x - w * 0.20f, c.y - h * 0.20f),
            end = Offset(c.x + w * 0.20f, c.y + h * 0.20f)
        ),
        radius = w * 0.215f,
        center = c
    )
    // Fine knurled lens grip ridges
    for (i in 0 until 32) {
        val a = (i * 11.25) * PI / 180.0
        val p1 = Offset(c.x + cos(a).toFloat() * w * 0.19f, c.y + sin(a).toFloat() * h * 0.19f)
        val p2 = Offset(c.x + cos(a).toFloat() * w * 0.208f, c.y + sin(a).toFloat() * h * 0.208f)
        drawLine(Color(0x38FFFFFF), p1, p2, strokeWidth = (w * 0.008f).coerceAtLeast(0.5f))
    }
    // Deep matte-black inner barrel step
    drawCircle(Color(0xFF12141B), radius = w * 0.18f, center = c)
    // Secondary metallic inner optical bevel ring
    drawCircle(
        Brush.verticalGradient(listOf(Color(0xFF555B68), Color(0xFF1B1E26))),
        radius = w * 0.162f,
        center = c,
        style = Stroke(width = w * 0.014f)
    )
    // Deep sapphire multi-element lens glass
    drawCircle(
        Brush.radialGradient(
            colors = listOf(Color(0xFF183B80), Color(0xFF0E1D44), Color(0xFF070B18)),
            center = Offset(c.x - w * 0.04f, c.y - h * 0.04f),
            radius = w * 0.16f
        ),
        radius = w * 0.148f,
        center = c
    )
    // Curved anti-reflective emerald/cyan/violet lens coatings
    drawCircle(
        Brush.radialGradient(
            colors = listOf(Color(0x9938BDF8), Color(0x446366F1), Color.Transparent),
            center = Offset(c.x - w * 0.055f, c.y - h * 0.055f),
            radius = w * 0.095f
        ),
        radius = w * 0.095f,
        center = Offset(c.x - w * 0.045f, c.y - h * 0.045f)
    )
    drawCircle(
        Brush.radialGradient(
            colors = listOf(Color(0x8834D399), Color.Transparent),
            center = Offset(c.x + w * 0.055f, c.y + h * 0.055f),
            radius = w * 0.07f
        ),
        radius = w * 0.07f,
        center = Offset(c.x + w * 0.045f, c.y + h * 0.045f)
    )
    // Inner dark aperture pupil
    drawCircle(Color(0xFF05070D), radius = w * 0.056f, center = c)
    // Crisp specular pinpoint & secondary magenta optic catchlight
    drawCircle(Color(0xE6FFFFFF), radius = w * 0.024f, center = Offset(c.x - w * 0.048f, c.y - h * 0.048f))
    drawCircle(Color(0xAA7DD3FC), radius = w * 0.013f, center = Offset(c.x - w * 0.018f, c.y - h * 0.068f))
    drawCircle(Color(0x99C084FC), radius = w * 0.016f, center = Offset(c.x + w * 0.042f, c.y + h * 0.038f))

    // Glowing true-tone amber/gold flash jewel on top-right
    drawCircle(Color(0x55FBBF24), radius = w * 0.046f, center = Offset(w * 0.76f, h * 0.375f))
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFF59E0B))),
        radius = w * 0.028f,
        center = Offset(w * 0.76f, h * 0.375f)
    )
}

private fun DrawScope.drawAppStoreIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF28C9FF), Color(0xFF147CFF), Color(0xFF0A57D6))))
    val w = size.width
    val h = size.height
    val sw = w * 0.092f
    drawLine(Color(0x28000000), Offset(w * 0.24f, h * 0.715f), Offset(w * 0.76f, h * 0.715f), strokeWidth = w * 0.088f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.24f, h * 0.70f), Offset(w * 0.76f, h * 0.70f), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.54f, h * 0.23f), Offset(w * 0.27f, h * 0.76f), strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.46f, h * 0.23f), Offset(w * 0.73f, h * 0.76f), strokeWidth = sw, cap = StrokeCap.Round)
}

private fun DrawScope.drawBooksIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFBC3D), Color(0xFFFF7A18), Color(0xFFE75307))))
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
    drawPath(rightPage, Color(0xFFFFF2E6))
}

private fun DrawScope.drawPodcastsIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFDF6EFF), Color(0xFFA032EC), Color(0xFF6A14C4))))
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.44f)
    drawArc(Color.White, 128f, 284f, false, Offset(c.x - w * 0.29f, c.y - h * 0.29f), Size(w * 0.58f, h * 0.58f), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
    drawArc(Color.White, 132f, 276f, false, Offset(c.x - w * 0.18f, c.y - h * 0.18f), Size(w * 0.36f, h * 0.36f), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
    drawCircle(Color.White, radius = w * 0.075f, center = c)
    drawLine(Color.White, Offset(w * 0.50f, h * 0.57f), Offset(w * 0.50f, h * 0.81f), strokeWidth = w * 0.095f, cap = StrokeCap.Round)
}

private fun DrawScope.drawTvIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF282C36), Color(0xFF0A0B0F))))
}

private fun DrawScope.drawNewsIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF3F4F8))))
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
    drawPath(nPath, Brush.verticalGradient(listOf(Color(0xFFFF425D), Color(0xFFE61B38))))
    drawPath(Path().apply { moveTo(w * 0.56f, h * 0.22f); lineTo(w * 0.76f, h * 0.22f); lineTo(w * 0.76f, h * 0.44f); close() }, Color(0xFFFF5970))
    drawPath(Path().apply { moveTo(w * 0.24f, h * 0.56f); lineTo(w * 0.44f, h * 0.78f); lineTo(w * 0.24f, h * 0.78f); close() }, Color(0xFFD61934))
}

private fun DrawScope.drawSettingsIcon() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)

    // Spun brushed-aluminum metallic chassis with diagonal specular satin sweep
    drawRect(
        Brush.sweepGradient(
            colors = listOf(
                Color(0xFFD3D8E1), Color(0xFFECEFF4), Color(0xFFA8B0BC),
                Color(0xFFE4E8EE), Color(0xFFB5BCC7), Color(0xFFF0F2F6),
                Color(0xFFA6AEB9), Color(0xFFD3D8E1)
            ),
            center = c
        )
    )
    // Subtle soft bevel framing aluminum plate
    drawCircle(
        Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color(0x33000000))),
        radius = w * 0.44f,
        center = c,
        style = Stroke(width = w * 0.015f)
    )

    // Deep recessed anodized dark cavity with inner contact shadow
    drawCircle(
        Brush.radialGradient(
            colors = listOf(Color(0xFF282C36), Color(0xFF161920), Color(0xFF0A0C10)),
            center = Offset(c.x, c.y + h * 0.02f),
            radius = w * 0.43f
        ),
        radius = w * 0.415f,
        center = c
    )

    // Outer precision 36-tooth fine steel ring gear
    for (i in 0 until 36) {
        val a = (i * 10.0) * PI / 180.0
        val p1 = Offset(c.x + cos(a).toFloat() * w * 0.355f, c.y + sin(a).toFloat() * h * 0.355f)
        val p2 = Offset(c.x + cos(a).toFloat() * w * 0.408f, c.y + sin(a).toFloat() * h * 0.408f)
        drawLine(Color(0xFF9EA5B2), p1, p2, strokeWidth = w * 0.032f, cap = StrokeCap.Butt)
    }

    // Outer machined brushed-steel gear rim
    drawCircle(
        Brush.verticalGradient(listOf(Color(0xFFEAEEF5), Color(0xFFB4BCC9), Color(0xFF818895))),
        radius = w * 0.342f,
        center = c,
        style = Stroke(width = w * 0.048f)
    )
    // Crisp specular edge highlight on upper rim
    drawArc(
        color = Color(0x88FFFFFF),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(c.x - w * 0.355f, c.y - h * 0.355f),
        size = Size(w * 0.71f, h * 0.71f),
        style = Stroke(width = (w * 0.012f).coerceAtLeast(0.7f), cap = StrokeCap.Round)
    )

    // Inner recessed groove shadow between outer & inner gears
    drawCircle(Color(0xFF0E1117), radius = w * 0.305f, center = c, style = Stroke(width = w * 0.032f))

    // Middle 18-tooth bold machined involute gear teeth
    for (i in 0 until 18) {
        val a = (i * 20.0) * PI / 180.0
        val p1 = Offset(c.x + cos(a).toFloat() * w * 0.235f, c.y + sin(a).toFloat() * h * 0.235f)
        val p2 = Offset(c.x + cos(a).toFloat() * w * 0.286f, c.y + sin(a).toFloat() * h * 0.286f)
        drawLine(
            color = Color(0xFFBCC3CF),
            start = p1,
            end = p2,
            strokeWidth = w * 0.056f,
            cap = StrokeCap.Butt
        )
    }

    // Chamfered 3 precision spokes with directional shadow & highlight
    for (i in 0 until 3) {
        val a = (i * 120.0 - 90.0) * PI / 180.0
        val end = Offset(c.x + cos(a).toFloat() * w * 0.31f, c.y + sin(a).toFloat() * h * 0.31f)
        // Shadow edge beneath spoke
        drawLine(
            color = Color(0x55000000),
            start = Offset(c.x, c.y + h * 0.014f),
            end = Offset(end.x, end.y + h * 0.014f),
            strokeWidth = w * 0.088f,
            cap = StrokeCap.Butt
        )
        // Main metallic spoke
        drawLine(
            brush = Brush.linearGradient(
                listOf(Color(0xFFE7EBF2), Color(0xFFB3BAC6), Color(0xFF838A96)),
                start = Offset(c.x, c.y - h * 0.20f),
                end = Offset(c.x, c.y + h * 0.20f)
            ),
            start = c,
            end = end,
            strokeWidth = w * 0.078f,
            cap = StrokeCap.Butt
        )
    }

    // Inner dark recessed ring behind spokes
    drawCircle(Color(0xFF14171F), radius = w * 0.228f, center = c, style = Stroke(width = w * 0.025f))

    // Machined brushed-steel center hub ring
    drawCircle(Color(0xFF0E1117), radius = w * 0.165f, center = c)
    drawCircle(
        Brush.verticalGradient(listOf(Color(0xFFEEF1F6), Color(0xFF9EA5B3), Color(0xFF6B7280))),
        radius = w * 0.125f,
        center = c,
        style = Stroke(width = w * 0.044f)
    )
    // Recessed dark spindle core with crisp inner catchlight ring
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFF282D38), Color(0xFF0A0D12))),
        radius = w * 0.095f,
        center = c
    )
    drawCircle(
        color = Color(0x55FFFFFF),
        radius = w * 0.092f,
        center = Offset(c.x, c.y - h * 0.005f),
        style = Stroke(width = (w * 0.010f).coerceAtLeast(0.6f))
    )
    // 6 micro perimeter bezel dots/rivets on outer ring
    for (i in 0 until 6) {
        val a = (i * 60.0 + 30.0) * PI / 180.0
        drawCircle(
            color = Color(0xFF474E5B),
            radius = w * 0.016f,
            center = Offset(c.x + cos(a).toFloat() * w * 0.342f, c.y + sin(a).toFloat() * h * 0.342f)
        )
    }
}

private fun DrawScope.drawMessagesIcon() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF6FFA82), Color(0xFF2AD44B), Color(0xFF13AA2F))))

    // Soft ambient shadow beneath bubble
    drawSoftGlyphShadow(Offset(w * 0.50f, h * 0.72f), w * 0.33f, h * 0.08f, alpha = 0.22f)

    // Authentic iPadOS smooth speech bubble with seamless Bezier teardrop tail
    val bubble = Path().apply {
        // Start right next to tail join on bottom-left
        moveTo(w * 0.33f, h * 0.69f)
        cubicTo(w * 0.28f, h * 0.76f, w * 0.22f, h * 0.80f, w * 0.19f, h * 0.805f)
        cubicTo(w * 0.27f, h * 0.80f, w * 0.37f, h * 0.77f, w * 0.44f, h * 0.725f)
        cubicTo(w * 0.46f, h * 0.73f, w * 0.48f, h * 0.73f, w * 0.50f, h * 0.73f)
        cubicTo(w * 0.70f, h * 0.73f, w * 0.85f, h * 0.61f, w * 0.85f, h * 0.465f)
        cubicTo(w * 0.85f, h * 0.32f, w * 0.70f, h * 0.20f, w * 0.50f, h * 0.20f)
        cubicTo(w * 0.30f, h * 0.20f, w * 0.15f, h * 0.32f, w * 0.15f, h * 0.465f)
        cubicTo(w * 0.15f, h * 0.56f, w * 0.22f, h * 0.64f, w * 0.33f, h * 0.69f)
        close()
    }
    drawPath(bubble, Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFECFCF0))))
    // Delicate top rim highlight inside bubble crown
    drawArc(
        color = Color(0x88FFFFFF),
        startAngle = 210f,
        sweepAngle = 120f,
        useCenter = false,
        topLeft = Offset(w * 0.18f, h * 0.225f),
        size = Size(w * 0.64f, h * 0.40f),
        style = Stroke(width = (w * 0.018f).coerceAtLeast(0.8f), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSafariIcon() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)

    // Ceramic pure white base
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF3F6FC))))

    // Soft grounded ring shadow behind compass orb
    drawCircle(Color(0x280D47A1), radius = w * 0.422f, center = Offset(c.x, c.y + h * 0.018f))

    // Luminous azure-to-cobalt radial compass globe
    drawCircle(
        Brush.radialGradient(
            colors = listOf(Color(0xFF56DCFF), Color(0xFF2196FF), Color(0xFF0A56E8), Color(0xFF0842B8)),
            center = Offset(c.x - w * 0.06f, c.y - h * 0.10f),
            radius = w * 0.56f
        ),
        radius = w * 0.405f,
        center = c
    )

    // Curved glass dome specular shine inside upper half of blue dial
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0x40FFFFFF), Color.Transparent)),
        topLeft = Offset(c.x - w * 0.30f, c.y - h * 0.385f),
        size = Size(w * 0.60f, h * 0.36f)
    )

    // All 60 authentic fine radial compass degree ticks
    for (i in 0 until 60) {
        val angle = (i * 6.0) * PI / 180.0
        val isMajor = i % 2 == 0
        val inner = if (isMajor) 0.285f else 0.332f
        val outer = 0.376f
        val p1 = Offset(c.x + cos(angle).toFloat() * w * inner, c.y + sin(angle).toFloat() * h * inner)
        val p2 = Offset(c.x + cos(angle).toFloat() * w * outer, c.y + sin(angle).toFloat() * h * outer)
        drawLine(
            color = if (isMajor) Color(0xEEFFFFFF) else Color(0xAAFFFFFF),
            start = p1,
            end = p2,
            strokeWidth = if (isMajor) (w * 0.017f).coerceAtLeast(0.8f) else (w * 0.010f).coerceAtLeast(0.5f),
            cap = StrokeCap.Round
        )
    }

    // Subtle crisp outer bezel ring
    drawCircle(Color(0x33FFFFFF), radius = w * 0.398f, center = c, style = Stroke(width = (w * 0.012f).coerceAtLeast(0.7f)))

    // Faceted 3D compass needle rotated 42° with cast drop shadow
    rotate(degrees = 42f, pivot = c) {
        val shadowPath = Path().apply {
            moveTo(c.x + w * 0.018f, c.y - h * 0.31f + h * 0.018f)
            lineTo(c.x + w * 0.095f + w * 0.01f, c.y + h * 0.02f)
            lineTo(c.x + w * 0.018f, c.y + h * 0.32f + h * 0.015f)
            lineTo(c.x - w * 0.075f, c.y + h * 0.02f)
            close()
        }
        drawPath(shadowPath, Color(0x40000000))

        // North half (bright coral-red right facet, deep crimson left facet)
        drawPath(
            Path().apply {
                moveTo(c.x, c.y - h * 0.33f)
                lineTo(c.x + w * 0.088f, c.y)
                lineTo(c.x, c.y)
                close()
            },
            Brush.verticalGradient(listOf(Color(0xFFFF6659), Color(0xFFFF3B30)))
        )
        drawPath(
            Path().apply {
                moveTo(c.x, c.y - h * 0.33f)
                lineTo(c.x, c.y)
                lineTo(c.x - w * 0.088f, c.y)
                close()
            },
            Brush.verticalGradient(listOf(Color(0xFFE02B20), Color(0xFFC41610)))
        )

        // South half (cool pearl left facet, soft silver-gray right facet)
        drawPath(
            Path().apply {
                moveTo(c.x, c.y + h * 0.33f)
                lineTo(c.x, c.y)
                lineTo(c.x - w * 0.088f, c.y)
                close()
            },
            Brush.verticalGradient(listOf(Color.White, Color(0xFFF3F6FC)))
        )
        drawPath(
            Path().apply {
                moveTo(c.x, c.y + h * 0.33f)
                lineTo(c.x + w * 0.088f, c.y)
                lineTo(c.x, c.y)
                close()
            },
            Brush.verticalGradient(listOf(Color(0xFFE4E9F2), Color(0xFFC7D0DF)))
        )
    }
    // Center precision silver pivot cap
    drawCircle(Color(0x33000000), radius = w * 0.036f, center = Offset(c.x, c.y + h * 0.008f))
    drawCircle(Brush.verticalGradient(listOf(Color.White, Color(0xFFCBD5E1))), radius = w * 0.030f, center = c)
}

private fun DrawScope.drawMailIcon() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1D74FF), Color(0xFF1DA4FF), Color(0xFF47DEFF))))
    val w = size.width
    val h = size.height
    drawSoftGlyphShadow(Offset(w * 0.50f, h * 0.74f), w * 0.34f, h * 0.055f, alpha = 0.22f)
    drawRoundRect(
        color = Color(0x28000000),
        topLeft = Offset(w * 0.16f, h * 0.30f),
        size = Size(w * 0.68f, h * 0.44f),
        cornerRadius = CornerRadius(w * 0.068f, w * 0.068f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE9F6FF))),
        topLeft = Offset(w * 0.16f, h * 0.28f),
        size = Size(w * 0.68f, h * 0.44f),
        cornerRadius = CornerRadius(w * 0.068f, w * 0.068f)
    )
    val flap = Path().apply {
        moveTo(w * 0.19f, h * 0.31f)
        lineTo(w * 0.50f, h * 0.55f)
        lineTo(w * 0.81f, h * 0.31f)
    }
    drawPath(flap, Color(0xFF1B86F5), style = Stroke(width = w * 0.042f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawPhotosIcon() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)

    // Crisp luminous white base
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF6F7FB))))

    // Save layer so BlendMode.Multiply mixes overlapping translucent petals cleanly
    val petalColors = listOf(
        Color(0xE8FFA00A), // Amber Orange (12 o'clock)
        Color(0xE8F7DE16), // Sunny Yellow
        Color(0xE882DC42), // Lime Green
        Color(0xE82EC7B3), // Aqua Teal
        Color(0xE82D9CFF), // Sky Blue
        Color(0xE88E68E6), // Iris Violet
        Color(0xE8D8569C), // Berry Magenta
        Color(0xE8F55046)  // Coral Red
    )
    val pW = w * 0.215f
    val pH = h * 0.34f
    val gap = h * 0.025f

    // Directly multiply onto the offscreen white canvas so overlapping petals mix into jewel tones
    petalColors.forEachIndexed { idx, color ->
        rotate(degrees = idx * 45f, pivot = c) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(color, color.copy(alpha = 0.88f)),
                    startY = c.y - gap - pH,
                    endY = c.y - gap
                ),
                topLeft = Offset(c.x - pW / 2f, c.y - gap - pH),
                size = Size(pW, pH),
                cornerRadius = CornerRadius(pW / 2f, pW / 2f),
                blendMode = BlendMode.Multiply
            )
        }
    }
    // Delicate clean white center glow halo
    drawCircle(
        Brush.radialGradient(listOf(Color(0x44FFFFFF), Color.Transparent)),
        radius = w * 0.14f,
        center = c
    )
}

private fun DrawScope.drawMusicIcon() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFF6684), Color(0xFFFC2C46), Color(0xFFD60B2D))))

    // Soft ambient shadow behind beamed eighth note
    drawNoteGlyph(w, h, yOffset = h * 0.025f, color = Color(0x32000000))
    // Crisp sculpted glossy white beamed eighth note
    drawNoteGlyph(w, h, yOffset = 0f, color = Color.White)
}

private fun DrawScope.drawNoteGlyph(w: Float, h: Float, yOffset: Float, color: Color) {
    // Slanted top beam polygon with slightly rounded feel
    val beam = Path().apply {
        moveTo(w * 0.355f, h * 0.285f + yOffset)
        lineTo(w * 0.725f, h * 0.195f + yOffset)
        lineTo(w * 0.725f, h * 0.315f + yOffset)
        lineTo(w * 0.355f, h * 0.405f + yOffset)
        close()
    }
    drawPath(beam, color)
    // Left & right crisp vertical stems
    drawLine(
        color = color,
        start = Offset(w * 0.388f, h * 0.35f + yOffset),
        end = Offset(w * 0.388f, h * 0.67f + yOffset),
        strokeWidth = w * 0.068f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(w * 0.692f, h * 0.26f + yOffset),
        end = Offset(w * 0.692f, h * 0.59f + yOffset),
        strokeWidth = w * 0.068f,
        cap = StrokeCap.Round
    )
    // Authentic tilted oval noteheads (-16°)
    rotate(degrees = -16f, pivot = Offset(w * 0.305f, h * 0.685f + yOffset)) {
        drawOval(
            color = color,
            topLeft = Offset(w * 0.195f, h * 0.615f + yOffset),
            size = Size(w * 0.225f, h * 0.145f)
        )
    }
    rotate(degrees = -16f, pivot = Offset(w * 0.608f, h * 0.605f + yOffset)) {
        drawOval(
            color = color,
            topLeft = Offset(w * 0.498f, h * 0.535f + yOffset),
            size = Size(w * 0.225f, h * 0.145f)
        )
    }
}

private fun DrawScope.drawAppLibraryIcon() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF9AC9FF), Color(0xFF699FEF), Color(0xFF4374CE))))
    val gap = w * 0.092f
    val tile = w * 0.305f
    val startX = (w - tile * 2 - gap) / 2f
    val startY = (h - tile * 2 - gap) / 2f
    val tileGradients = listOf(
        listOf(Color(0xFFFFFFFF), Color(0xFFDCEBFF)),
        listOf(Color(0xFFE7F5FF), Color(0xFFBCE0FF)),
        listOf(Color(0xFFF3EBFF), Color(0xFFD7C8FA)),
        listOf(Color(0xFFE0FBF0), Color(0xFFACEBD2))
    )
    var i = 0
    for (r in 0..1) {
        for (c in 0..1) {
            val tl = Offset(startX + c * (tile + gap), startY + r * (tile + gap))
            val cr = CornerRadius(tile * 0.28f, tile * 0.28f)
            drawRoundRect(
                color = Color(0x2A0B2B63),
                topLeft = Offset(tl.x, tl.y + h * 0.022f),
                size = Size(tile, tile),
                cornerRadius = cr
            )
            drawRoundRect(
                brush = Brush.verticalGradient(tileGradients[i++], startY = tl.y, endY = tl.y + tile),
                topLeft = tl,
                size = Size(tile, tile),
                cornerRadius = cr
            )
            drawRoundRect(
                color = Color(0x66FFFFFF),
                topLeft = tl,
                size = Size(tile, tile),
                cornerRadius = cr,
                style = Stroke(width = (w * 0.012f).coerceAtLeast(0.6f))
            )
        }
    }
}
