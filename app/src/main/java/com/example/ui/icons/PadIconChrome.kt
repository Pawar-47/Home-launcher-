package com.example.ui.icons

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * True continuous superellipse squircle matching Apple's iPadOS icon geometry.
 * Uses |x/a|^n + |y/b|^n = 1 (n ≈ 4.5) for seamless G2 optical corner curvature.
 */
internal val PadSquircleShape: Shape = GenericShape { size, _ ->
    val path = buildSquirclePath(size.width, size.height, inset = 0f, exponent = 4.55f, steps = 88)
    addPath(path)
}

internal fun buildSquirclePath(
    width: Float,
    height: Float,
    inset: Float = 0f,
    exponent: Float = 4.55f,
    steps: Int = 88
): Path {
    val cx = width / 2f
    val cy = height / 2f
    val rx = (width / 2f - inset).coerceAtLeast(1f)
    val ry = (height / 2f - inset).coerceAtLeast(1f)
    val p = 2f / exponent
    return Path().apply {
        for (i in 0..steps) {
            val theta = (i.toDouble() / steps.toDouble()) * 2.0 * PI
            val ct = cos(theta)
            val st = sin(theta)
            val x = cx + sign(ct).toFloat() * abs(ct).pow(p.toDouble()).toFloat() * rx
            val y = cy + sign(st).toFloat() * abs(st).pow(p.toDouble()).toFloat() * ry
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

/**
 * Layered optical finish inspired by latest iPadOS icons:
 * - Curved upper meniscus specular reflection (never a flat rectangle cutoff)
 * - Soft directional bottom weighting for tactile physical depth
 * - Dual-stroke edge bevel (crisp top-lit rim + bottom bounce light + inner contact shadow)
 */
internal fun DrawScope.drawOpticalGlassRim(isLightBase: Boolean = false) {
    val w = size.width
    val h = size.height

    // 1. Subtle curved top specular crown sheen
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

    // 2. Soft diagonal specular shimmer (barely perceptible optical polish)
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

    // 3. Lower edge tactile thickness shadow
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

    // 4. Inner subtle edge contact shadow following squircle curve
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

    // 5. Crisp hairline outer optical bevel rim (stronger top-left, faint bottom bounce)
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

/**
 * Draws crisp optically-centered text directly inside a Compose DrawScope
 * (used for live clock dial numerals 1–12 and precision micro-labels).
 */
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

/**
 * Helper to draw a subtle radial ambient shadow under an icon glyph.
 */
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
