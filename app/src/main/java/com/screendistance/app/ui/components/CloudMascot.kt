package com.screendistance.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.screendistance.app.ui.theme.AppColors

enum class MascotMood {
    HAPPY,
    ALERT,
    RESTING
}

/**
 * Custom vector illustration of the fluffy purple Screen Distance cloud mascot
 * with live subtle bobbing animation and reactive mood expressions.
 */
@Composable
fun CloudMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    size: Dp = 118.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mascotFloat")
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobOffset"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = minOf(w, h) / 120f
        val dy = bobOffset * s

        val cloudColor = AppColors.MascotPurple
        val handColor = Color(0xFF9E99FF)
        val darkInk = Color(0xFF222234)
        val phoneColor = Color(0xFF2A2A3B)

        // Arms behind / beside body
        when (mood) {
            MascotMood.ALERT -> {
                // Left relaxed arm
                val leftArm = Path().apply {
                    moveTo(34f * s, 64f * s + dy)
                    quadraticTo(20f * s, 70f * s + dy, 18f * s, 84f * s + dy)
                }
                drawPath(
                    path = leftArm,
                    color = cloudColor,
                    style = Stroke(width = 10f * s, cap = StrokeCap.Round)
                )
                // Right raised warning arm
                val rightArm = Path().apply {
                    moveTo(86f * s, 58f * s + dy)
                    quadraticTo(100f * s, 52f * s + dy, 104f * s, 36f * s + dy)
                }
                drawPath(
                    path = rightArm,
                    color = cloudColor,
                    style = Stroke(width = 10f * s, cap = StrokeCap.Round)
                )
            }
            MascotMood.HAPPY, MascotMood.RESTING -> {
                val leftArm = Path().apply {
                    moveTo(32f * s, 66f * s + dy)
                    quadraticTo(18f * s, 72f * s + dy, 26f * s, 82f * s + dy)
                }
                drawPath(
                    path = leftArm,
                    color = cloudColor,
                    style = Stroke(width = 10f * s, cap = StrokeCap.Round)
                )
            }
        }

        // Legs
        drawRoundRect(
            color = cloudColor,
            topLeft = Offset(44f * s, 86f * s),
            size = Size(11f * s, 21f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s)
        )
        drawRoundRect(
            color = cloudColor,
            topLeft = Offset(37f * s, 99f * s),
            size = Size(18f * s, 9f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s)
        )
        drawRoundRect(
            color = cloudColor,
            topLeft = Offset(66f * s, 86f * s),
            size = Size(11f * s, 21f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s)
        )
        drawRoundRect(
            color = cloudColor,
            topLeft = Offset(66f * s, 99f * s),
            size = Size(18f * s, 9f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s)
        )

        // Fluffy cloud body built from overlapping circles for super smooth silhouette
        val lobes = listOf(
            Triple(60f, 36f, 22f),
            Triple(41f, 48f, 18f),
            Triple(79f, 48f, 19f),
            Triple(38f, 68f, 18f),
            Triple(82f, 68f, 18f),
            Triple(60f, 74f, 21f),
            Triple(60f, 56f, 24f)
        )
        lobes.forEach { (cx, cy, r) ->
            drawCircle(
                color = cloudColor,
                radius = r * s,
                center = Offset(cx * s, cy * s + dy)
            )
        }

        // Eyes & facial expression
        val leftEyeCenter = Offset(51f * s, 51f * s + dy)
        val rightEyeCenter = Offset(69f * s, 51f * s + dy)

        if (mood == MascotMood.RESTING) {
            // Closed happy sleeping arcs
            val leftClosed = Path().apply {
                moveTo(44f * s, 52f * s + dy)
                quadraticTo(51f * s, 57f * s + dy, 57f * s, 52f * s + dy)
            }
            val rightClosed = Path().apply {
                moveTo(63f * s, 52f * s + dy)
                quadraticTo(69f * s, 57f * s + dy, 76f * s, 52f * s + dy)
            }
            drawPath(leftClosed, darkInk, style = Stroke(3.2f * s, cap = StrokeCap.Round))
            drawPath(rightClosed, darkInk, style = Stroke(3.2f * s, cap = StrokeCap.Round))

            val calmSmile = Path().apply {
                moveTo(54f * s, 63f * s + dy)
                quadraticTo(60f * s, 67f * s + dy, 66f * s, 63f * s + dy)
            }
            drawPath(calmSmile, darkInk, style = Stroke(3.0f * s, cap = StrokeCap.Round))
        } else {
            drawCircle(Color.White, radius = 6.8f * s, center = leftEyeCenter)
            drawCircle(Color.White, radius = 6.8f * s, center = rightEyeCenter)

            val pupilOffset = if (mood == MascotMood.HAPPY) Offset(-1f * s, 0.5f * s) else Offset(0f, 0.8f * s)
            drawCircle(darkInk, radius = 2.9f * s, center = leftEyeCenter + pupilOffset)
            drawCircle(darkInk, radius = 2.9f * s, center = rightEyeCenter + pupilOffset)

            if (mood == MascotMood.ALERT) {
                // Angry furrowed eyebrows
                drawLine(
                    color = Color(0xFF564EC9),
                    start = Offset(43f * s, 42f * s + dy),
                    end = Offset(57f * s, 47f * s + dy),
                    strokeWidth = 3.6f * s,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF564EC9),
                    start = Offset(77f * s, 42f * s + dy),
                    end = Offset(63f * s, 47f * s + dy),
                    strokeWidth = 3.6f * s,
                    cap = StrokeCap.Round
                )
                // Frown
                val frown = Path().apply {
                    moveTo(51f * s, 68f * s + dy)
                    quadraticTo(60f * s, 60f * s + dy, 69f * s, 68f * s + dy)
                }
                drawPath(frown, darkInk, style = Stroke(3.4f * s, cap = StrokeCap.Round))
            } else {
                // Friendly smile
                val smile = Path().apply {
                    moveTo(51f * s, 63f * s + dy)
                    quadraticTo(60f * s, 71f * s + dy, 69f * s, 63f * s + dy)
                }
                drawPath(smile, darkInk, style = Stroke(3.4f * s, cap = StrokeCap.Round))
            }
        }

        // Accessory: smartphone when happy/resting, or white exclamation badge when alert
        when (mood) {
            MascotMood.HAPPY, MascotMood.RESTING -> {
                rotate(degrees = -16f, pivot = Offset(34f * s, 72f * s + dy)) {
                    drawRoundRect(
                        color = phoneColor,
                        topLeft = Offset(23f * s, 57f * s + dy),
                        size = Size(21f * s, 32f * s),
                        cornerRadius = CornerRadius(4.5f * s, 4.5f * s)
                    )
                    // Subtle phone highlight
                    drawLine(
                        color = Color(0xFF47475E),
                        start = Offset(30f * s, 61f * s + dy),
                        end = Offset(37f * s, 61f * s + dy),
                        strokeWidth = 1.6f * s,
                        cap = StrokeCap.Round
                    )
                }
                // Mascot hand wrapping around phone edge
                drawCircle(
                    color = handColor,
                    radius = 5.5f * s,
                    center = Offset(24f * s, 73f * s + dy)
                )
            }
            MascotMood.ALERT -> {
                val badgeCenter = Offset(86f * s, 86f * s + dy * 0.4f)
                drawCircle(Color.White, radius = 15f * s, center = badgeCenter)
                drawLine(
                    color = darkInk,
                    start = Offset(badgeCenter.x, badgeCenter.y - 7.5f * s),
                    end = Offset(badgeCenter.x, badgeCenter.y + 1.5f * s),
                    strokeWidth = 3.8f * s,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = darkInk,
                    radius = 2.3f * s,
                    center = Offset(badgeCenter.x, badgeCenter.y + 7.2f * s)
                )
            }
        }
    }
}
