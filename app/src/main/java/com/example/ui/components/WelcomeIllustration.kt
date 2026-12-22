package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.IllustrationBubbleLight
import com.example.ui.theme.IllustrationBubbleMint
import com.example.ui.theme.IllustrationGlobeLime
import com.example.ui.theme.IllustrationHeartTeal
import com.example.ui.theme.IllustrationLockGreen
import com.example.ui.theme.IllustrationPhoneGreen
import com.example.ui.theme.IllustrationStrokeDark

/**
 * Vector-crisp Canvas illustration matching the WhatsApp "Add Account" welcome graphic:
 * overlapping chat bubbles, wireframe globe, green phone handset, teal heart, and emerald padlock.
 */
@Composable
fun WelcomeIllustration(
    contentDescriptionText: String,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "welcome_float")
    val floatOffset by transition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float_offset",
    )

    val strokeColor = if (isDarkTheme) Color(0xFF0A1217) else IllustrationStrokeDark
    val backBubbleColor = if (isDarkTheme) Color(0xFF28373F) else IllustrationBubbleLight
    val frontBubbleColor = if (isDarkTheme) Color(0xFF1A4234) else IllustrationBubbleMint
    val lineColor = if (isDarkTheme) Color(0xFFD7E8DF) else IllustrationStrokeDark

    Canvas(
        modifier = modifier
            .size(220.dp)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.0085f
        val outlineStroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        // 1. Back Speech Bubble (top-left tilted warm cream bubble)
        rotate(degrees = -5f, pivot = Offset(w * 0.38f, h * 0.32f)) {
            val backPath = Path().apply {
                // Tail at top-left
                moveTo(w * 0.08f, h * 0.23f)
                lineTo(w * 0.16f, h * 0.23f)
                // Top rounded edge
                lineTo(w * 0.56f, h * 0.18f)
                cubicTo(
                    w * 0.65f, h * 0.17f,
                    w * 0.69f, h * 0.22f,
                    w * 0.68f, h * 0.30f,
                )
                lineTo(w * 0.66f, h * 0.42f)
                cubicTo(
                    w * 0.64f, h * 0.50f,
                    w * 0.58f, h * 0.54f,
                    w * 0.48f, h * 0.54f,
                )
                lineTo(w * 0.25f, h * 0.54f)
                cubicTo(
                    w * 0.16f, h * 0.54f,
                    w * 0.13f, h * 0.49f,
                    w * 0.13f, h * 0.40f,
                )
                lineTo(w * 0.12f, h * 0.30f)
                close()
            }
            drawPath(path = backPath, color = backBubbleColor)
            drawPath(path = backPath, color = strokeColor, style = outlineStroke)
        }

        // 2. Wireframe Lime Globe (top-right)
        val globeCenter = Offset(w * 0.69f, h * 0.27f - floatOffset * 0.7f)
        val globeRadius = w * 0.175f
        drawCircle(
            color = IllustrationGlobeLime,
            radius = globeRadius,
            center = globeCenter,
        )
        drawCircle(
            color = strokeColor,
            radius = globeRadius,
            center = globeCenter,
            style = outlineStroke,
        )
        // Globe tilted latitude & longitude arcs
        val globeArcs = Path().apply {
            // Vertical meridian curves
            moveTo(globeCenter.x - globeRadius * 0.25f, globeCenter.y - globeRadius * 0.96f)
            quadraticTo(
                globeCenter.x + globeRadius * 0.30f, globeCenter.y,
                globeCenter.x - globeRadius * 0.25f, globeCenter.y + globeRadius * 0.96f,
            )
            moveTo(globeCenter.x + globeRadius * 0.35f, globeCenter.y - globeRadius * 0.92f)
            quadraticTo(
                globeCenter.x + globeRadius * 0.90f, globeCenter.y,
                globeCenter.x + globeRadius * 0.35f, globeCenter.y + globeRadius * 0.92f,
            )
            // Horizontal-ish parallels
            moveTo(globeCenter.x - globeRadius * 0.95f, globeCenter.y - globeRadius * 0.32f)
            quadraticTo(
                globeCenter.x, globeCenter.y + globeRadius * 0.10f,
                globeCenter.x + globeRadius * 0.95f, globeCenter.y - globeRadius * 0.32f,
            )
            moveTo(globeCenter.x - globeRadius * 0.95f, globeCenter.y + globeRadius * 0.35f)
            quadraticTo(
                globeCenter.x, globeCenter.y + globeRadius * 0.72f,
                globeCenter.x + globeRadius * 0.95f, globeCenter.y + globeRadius * 0.35f,
            )
        }
        drawPath(path = globeArcs, color = strokeColor, style = Stroke(width = strokeWidth * 0.85f))
        // Globe intersection dots
        val dotRadius = w * 0.017f
        val dotOffsets = listOf(
            Offset(globeCenter.x - globeRadius * 0.16f, globeCenter.y - globeRadius * 0.20f),
            Offset(globeCenter.x + globeRadius * 0.62f, globeCenter.y - globeRadius * 0.20f),
            Offset(globeCenter.x + globeRadius * 0.42f, globeCenter.y + globeRadius * 0.56f),
        )
        dotOffsets.forEach { dot ->
            drawCircle(color = IllustrationGlobeLime, radius = dotRadius, center = dot)
            drawCircle(color = strokeColor, radius = dotRadius, center = dot, style = Stroke(width = strokeWidth * 0.8f))
        }

        // 3. Front Speech Bubble (middle-right tilted soft mint bubble)
        rotate(degrees = 10f, pivot = Offset(w * 0.54f, h * 0.55f)) {
            val frontPath = Path().apply {
                moveTo(w * 0.26f, h * 0.44f)
                cubicTo(
                    w * 0.28f, h * 0.37f,
                    w * 0.35f, h * 0.35f,
                    w * 0.44f, h * 0.36f,
                )
                lineTo(w * 0.77f, h * 0.39f)
                // Tail pointing right
                lineTo(w * 0.88f, h * 0.39f)
                lineTo(w * 0.81f, h * 0.47f)
                lineTo(w * 0.80f, h * 0.58f)
                cubicTo(
                    w * 0.78f, h * 0.67f,
                    w * 0.71f, h * 0.72f,
                    w * 0.60f, h * 0.72f,
                )
                lineTo(w * 0.33f, h * 0.70f)
                cubicTo(
                    w * 0.24f, h * 0.69f,
                    w * 0.20f, h * 0.63f,
                    w * 0.22f, h * 0.53f,
                )
                close()
            }
            drawPath(path = frontPath, color = frontBubbleColor)
            drawPath(path = frontPath, color = strokeColor, style = outlineStroke)

            // Message lines inside front bubble
            drawLine(
                color = lineColor,
                start = Offset(w * 0.35f, h * 0.50f),
                end = Offset(w * 0.68f, h * 0.52f),
                strokeWidth = strokeWidth * 1.05f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = lineColor,
                start = Offset(w * 0.35f, h * 0.58f),
                end = Offset(w * 0.60f, h * 0.60f),
                strokeWidth = strokeWidth * 1.05f,
                cap = StrokeCap.Round,
            )
        }

        // 4. Green Phone Receiver (top-left foreground)
        val phoneY = floatOffset
        val phonePath = Path().apply {
            moveTo(w * 0.14f, h * 0.13f + phoneY)
            cubicTo(
                w * 0.18f, h * 0.11f + phoneY,
                w * 0.22f, h * 0.13f + phoneY,
                w * 0.23f, h * 0.18f + phoneY,
            )
            lineTo(w * 0.21f, h * 0.22f + phoneY)
            cubicTo(
                w * 0.21f, h * 0.26f + phoneY,
                w * 0.25f, h * 0.29f + phoneY,
                w * 0.28f, h * 0.28f + phoneY,
            )
            lineTo(w * 0.32f, h * 0.27f + phoneY)
            cubicTo(
                w * 0.36f, h * 0.28f + phoneY,
                w * 0.38f, h * 0.33f + phoneY,
                w * 0.35f, h * 0.37f + phoneY,
            )
            cubicTo(
                w * 0.29f, h * 0.40f + phoneY,
                w * 0.19f, h * 0.36f + phoneY,
                w * 0.14f, h * 0.28f + phoneY,
            )
            cubicTo(
                w * 0.10f, h * 0.21f + phoneY,
                w * 0.11f, h * 0.15f + phoneY,
                w * 0.14f, h * 0.13f + phoneY,
            )
            close()
        }
        drawPath(path = phonePath, color = IllustrationPhoneGreen)
        drawPath(path = phonePath, color = strokeColor, style = outlineStroke)

        // 5. Teal Heart (bottom-left foreground)
        val heartY = -floatOffset * 0.8f
        rotate(degrees = 10f, pivot = Offset(w * 0.25f, h * 0.67f + heartY)) {
            val hx = w * 0.25f
            val hy = h * 0.67f + heartY
            val hs = w * 0.13f
            val heartPath = Path().apply {
                moveTo(hx, hy + hs * 0.72f)
                cubicTo(
                    hx - hs * 1.1f, hy + hs * 0.15f,
                    hx - hs * 1.0f, hy - hs * 0.85f,
                    hx, hy - hs * 0.32f,
                )
                cubicTo(
                    hx + hs * 1.0f, hy - hs * 0.85f,
                    hx + hs * 1.1f, hy + hs * 0.15f,
                    hx, hy + hs * 0.72f,
                )
                close()
            }
            drawPath(path = heartPath, color = IllustrationHeartTeal)
            drawPath(path = heartPath, color = strokeColor, style = outlineStroke)
        }

        // 6. Emerald Padlock (bottom-right foreground)
        val lockY = floatOffset * 0.9f
        rotate(degrees = 11f, pivot = Offset(w * 0.66f, h * 0.82f + lockY)) {
            val lockCenterX = w * 0.66f
            val lockTop = h * 0.76f + lockY
            val lockWidth = w * 0.23f
            val lockHeight = h * 0.17f

            // Padlock Shackle (drawn cleanly with rounded U-arch)
            val shackleRadius = lockWidth * 0.28f
            val shackleStroke = strokeWidth * 2.5f
            val shackleRect = Rect(
                left = lockCenterX - shackleRadius,
                top = lockTop - shackleRadius * 1.55f,
                right = lockCenterX + shackleRadius,
                bottom = lockTop + shackleRadius * 0.45f,
            )
            // Outer dark outline of shackle
            drawArc(
                color = strokeColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = shackleRect.topLeft,
                size = shackleRect.size,
                style = Stroke(width = shackleStroke + strokeWidth * 2f, cap = StrokeCap.Round),
            )
            // Inner green fill of shackle
            drawArc(
                color = IllustrationLockGreen,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = shackleRect.topLeft,
                size = shackleRect.size,
                style = Stroke(width = shackleStroke, cap = StrokeCap.Round),
            )

            // Padlock Body
            val bodyTopLeft = Offset(lockCenterX - lockWidth / 2f, lockTop)
            val bodySize = Size(lockWidth, lockHeight)
            val cornerRadius = CornerRadius(w * 0.032f, w * 0.032f)
            drawRoundRect(
                color = IllustrationLockGreen,
                topLeft = bodyTopLeft,
                size = bodySize,
                cornerRadius = cornerRadius,
            )
            drawRoundRect(
                color = strokeColor,
                topLeft = bodyTopLeft,
                size = bodySize,
                cornerRadius = cornerRadius,
                style = outlineStroke,
            )

            // Keyhole inside padlock
            val keyCenter = Offset(lockCenterX, lockTop + lockHeight * 0.42f)
            val keyCircleR = w * 0.020f
            val keyholePath = Path().apply {
                addOval(
                    Rect(
                        left = keyCenter.x - keyCircleR,
                        top = keyCenter.y - keyCircleR,
                        right = keyCenter.x + keyCircleR,
                        bottom = keyCenter.y + keyCircleR,
                    )
                )
                moveTo(keyCenter.x - keyCircleR * 0.55f, keyCenter.y + keyCircleR * 0.7f)
                lineTo(keyCenter.x + keyCircleR * 0.55f, keyCenter.y + keyCircleR * 0.7f)
                lineTo(keyCenter.x + keyCircleR * 0.85f, keyCenter.y + keyCircleR * 2.4f)
                lineTo(keyCenter.x - keyCircleR * 0.85f, keyCenter.y + keyCircleR * 2.4f)
                close()
            }
            drawPath(path = keyholePath, color = frontBubbleColor)
            drawPath(path = keyholePath, color = strokeColor, style = Stroke(width = strokeWidth * 0.85f, join = StrokeJoin.Round))
        }
    }
}
