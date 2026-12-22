package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a subtle tiled WhatsApp-style vector doodle pattern (stars, chat bubbles, hearts, locks, phones)
 * over the given background color, adapting cleanly for both light and dark modes.
 */
@Composable
fun WhatsAppDoodleBackground(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    lightBackground: Color = Color(0xFFEFEAE2),
    darkBackground: Color = Color(0xFF0B141A),
    doodleAlpha: Float = if (isDarkTheme) 0.06f else 0.085f,
) {
    val bgColor = if (isDarkTheme) darkBackground else lightBackground
    val lineColor = if (isDarkTheme) Color.White.copy(alpha = doodleAlpha) else Color(0xFF6B6257).copy(alpha = doodleAlpha)

    Canvas(modifier = modifier) {
        drawRect(color = bgColor)

        val cellSize = 110f
        val cols = (size.width / cellSize).toInt() + 2
        val rows = (size.height / cellSize).toInt() + 2
        val stroke = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = c * cellSize + if (r % 2 == 1) cellSize * 0.45f else 0f
                val cy = r * cellSize
                val kind = (r * 7 + c * 3) % 6
                val angle = ((r * 23 + c * 37) % 40 - 20).toFloat()

                rotate(degrees = angle, pivot = Offset(cx, cy)) {
                    when (kind) {
                        0 -> drawDoodleBubble(Offset(cx, cy), 22f, lineColor, stroke)
                        1 -> drawDoodleHeart(Offset(cx, cy), 18f, lineColor, stroke)
                        2 -> drawDoodleStar(Offset(cx, cy), 18f, lineColor, stroke)
                        3 -> drawDoodleLock(Offset(cx, cy), 18f, lineColor, stroke)
                        4 -> drawDoodleGlobe(Offset(cx, cy), 18f, lineColor, stroke)
                        else -> drawDoodleMusicNote(Offset(cx, cy), 18f, lineColor, stroke)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawDoodleBubble(center: Offset, r: Float, color: Color, stroke: Stroke) {
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - r, center.y - r * 0.7f),
        size = Size(r * 2f, r * 1.4f),
        cornerRadius = CornerRadius(r * 0.45f, r * 0.45f),
        style = stroke,
    )
    drawLine(
        color = color,
        start = Offset(center.x - r * 0.5f, center.y - r * 0.15f),
        end = Offset(center.x + r * 0.5f, center.y - r * 0.15f),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(center.x - r * 0.5f, center.y + r * 0.2f),
        end = Offset(center.x + r * 0.2f, center.y + r * 0.2f),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawDoodleHeart(center: Offset, s: Float, color: Color, stroke: Stroke) {
    val path = Path().apply {
        moveTo(center.x, center.y + s * 0.7f)
        cubicTo(
            center.x - s * 1.1f, center.y + s * 0.1f,
            center.x - s * 0.9f, center.y - s * 0.8f,
            center.x, center.y - s * 0.25f,
        )
        cubicTo(
            center.x + s * 0.9f, center.y - s * 0.8f,
            center.x + s * 1.1f, center.y + s * 0.1f,
            center.x, center.y + s * 0.7f,
        )
        close()
    }
    drawPath(path = path, color = color, style = stroke)
}

private fun DrawScope.drawDoodleStar(center: Offset, outerR: Float, color: Color, stroke: Stroke) {
    val innerR = outerR * 0.45f
    val path = Path()
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outerR else innerR
        val angleRad = Math.toRadians((i * 36 - 90).toDouble())
        val x = center.x + (radius * cos(angleRad)).toFloat()
        val y = center.y + (radius * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color, style = stroke)
}

private fun DrawScope.drawDoodleLock(center: Offset, s: Float, color: Color, stroke: Stroke) {
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - s * 0.7f, center.y - s * 0.2f),
        size = Size(s * 1.4f, s * 1.1f),
        cornerRadius = CornerRadius(4f, 4f),
        style = stroke,
    )
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - s * 0.45f, center.y - s * 0.85f),
        size = Size(s * 0.9f, s * 1.1f),
        style = stroke,
    )
}

private fun DrawScope.drawDoodleGlobe(center: Offset, r: Float, color: Color, stroke: Stroke) {
    drawCircle(color = color, radius = r, center = center, style = stroke)
    drawLine(
        color = color,
        start = Offset(center.x - r, center.y),
        end = Offset(center.x + r, center.y),
        strokeWidth = stroke.width,
    )
    drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(center.x - r * 0.45f, center.y - r),
        size = Size(r * 0.9f, r * 2f),
        style = stroke,
    )
}

private fun DrawScope.drawDoodleMusicNote(center: Offset, s: Float, color: Color, stroke: Stroke) {
    drawCircle(
        color = color,
        radius = s * 0.3f,
        center = Offset(center.x - s * 0.2f, center.y + s * 0.45f),
        style = stroke,
    )
    drawLine(
        color = color,
        start = Offset(center.x + s * 0.1f, center.y + s * 0.45f),
        end = Offset(center.x + s * 0.1f, center.y - s * 0.7f),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(center.x + s * 0.1f, center.y - s * 0.7f),
        end = Offset(center.x + s * 0.6f, center.y - s * 0.4f),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
}
