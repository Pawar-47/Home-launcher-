package com.example.ui.icons

import android.graphics.Paint
import android.graphics.Typeface
import android.util.LruCache
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas

/**
 * Fast, exact continuous Apple-style squircle using 4 cubic Bezier corners
 * (zero per-frame sin/cos/pow trigonometry!).
 */
internal val PadSquircleShape: Shape = GenericShape { size, _ ->
    addSquircleToPath(this, size.width, size.height, inset = 0f)
}

internal fun buildSquirclePath(
    width: Float,
    height: Float,
    inset: Float = 0f
): Path = Path().apply {
    addSquircleToPath(this, width, height, inset)
}

private fun addSquircleToPath(path: Path, width: Float, height: Float, inset: Float) {
    val l = inset
    val t = inset
    val r = (width - inset).coerceAtLeast(l + 1f)
    val b = (height - inset).coerceAtLeast(t + 1f)
    val w = r - l
    val h = b - t
    // Continuous curvature factor matched to iPadOS superellipse (n ≈ 4.55)
    val k = 0.24f
    val c = 0.045f
    val rx = w * k
    val ry = h * k
    val cx = w * c
    val cy = h * c

    path.moveTo(l + rx, t)
    path.lineTo(r - rx, t)
    path.cubicTo(r - cx, t, r, t + cy, r, t + ry)
    path.lineTo(r, b - ry)
    path.cubicTo(r, b - cy, r - cx, b, r - rx, b)
    path.lineTo(l + rx, b)
    path.cubicTo(l + cx, b, l, b - cy, l, b - ry)
    path.lineTo(l, t + ry)
    path.cubicTo(l, t + cy, l + cx, t, l + rx, t)
    path.close()
}

/**
 * Process-wide LRU bitmap cache for rendered vector & app icons so scrolling,
 * swiping, jiggling, and orientation changes draw single cached GPU quads.
 */
internal object PadIconBitmapCache {
    private val cache = LruCache<String, ImageBitmap>(128)

    fun get(key: String): ImageBitmap? = cache.get(key)

    fun put(key: String, bitmap: ImageBitmap) {
        cache.put(key, bitmap)
    }
}

/**
 * Layered optical finish inspired by latest iPadOS icons:
 * - Curved upper meniscus specular reflection
 * - Soft directional bottom weighting for tactile depth
 * - Dual-stroke edge bevel following continuous squircle curve
 */
internal fun DrawScope.drawOpticalGlassRim(isLightBase: Boolean = false) {
    val w = size.width
    val h = size.height

    val glossPath = Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        lineTo(w, h * 0.34f)
        quadraticTo(w * 0.50f, h * 0.44f, 0f, h * 0.34f)
        close()
    }
    drawPath(
        path = glossPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLightBase) 0.24f else 0.19f),
                Color.White.copy(alpha = if (isLightBase) 0.06f else 0.04f),
                Color.Transparent
            ),
            startY = 0f,
            endY = h * 0.44f
        )
    )

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLightBase) 0.09f else 0.07f),
                Color.Transparent,
                Color.Transparent,
                Color.White.copy(alpha = if (isLightBase) 0.04f else 0.03f)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                Color.Black.copy(alpha = if (isLightBase) 0.045f else 0.14f)
            ),
            startY = h * 0.72f,
            endY = h
        )
    )

    val innerShadowPath = buildSquirclePath(w, h, inset = (w * 0.014f).coerceAtLeast(0.8f))
    drawPath(
        path = innerShadowPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Black.copy(alpha = if (isLightBase) 0.05f else 0.10f),
                Color.Transparent,
                Color.Black.copy(alpha = if (isLightBase) 0.09f else 0.22f)
            )
        ),
        style = Stroke(width = (w * 0.022f).coerceAtLeast(1.2f))
    )

    val rimPath = buildSquirclePath(w, h, inset = (w * 0.008f).coerceAtLeast(0.5f))
    drawPath(
        path = rimPath,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLightBase) 0.72f else 0.44f),
                Color.White.copy(alpha = if (isLightBase) 0.18f else 0.10f),
                Color.Black.copy(alpha = if (isLightBase) 0.08f else 0.20f),
                Color.White.copy(alpha = if (isLightBase) 0.30f else 0.14f)
            ),
            start = Offset(w * 0.15f, 0f),
            end = Offset(w * 0.85f, h)
        ),
        style = Stroke(width = (w * 0.017f).coerceAtLeast(1.0f))
    )
}

internal fun DrawScope.drawDialText(
    text: String,
    center: Offset,
    textSizePx: Float,
    colorArgb: Int,
    bold: Boolean = false
) {
    drawIntoCanvas { canvas ->
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = colorArgb
            this.textSize = textSizePx
            this.textAlign = Paint.Align.CENTER
            this.typeface = if (bold) {
                Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            } else {
                Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
        }
        val fm = paint.fontMetrics
        val baseline = center.y - (fm.ascent + fm.descent) / 2f
        canvas.nativeCanvas.drawText(text, center.x, baseline, paint)
    }
}

internal fun DrawScope.drawSoftGlyphShadow(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    alpha: Float = 0.22f
) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = maxOf(radiusX, radiusY)
        ),
        topLeft = Offset(center.x - radiusX, center.y - radiusY),
        size = Size(radiusX * 2f, radiusY * 2f)
    )
}
