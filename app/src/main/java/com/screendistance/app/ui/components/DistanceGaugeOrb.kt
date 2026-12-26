package com.screendistance.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screendistance.app.ui.theme.AppColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Original circular optical distance gauge displaying live eye-to-screen distance
 * against a 0..60 cm scale with a clear threshold marker.
 */
@Composable
fun DistanceGaugeOrb(
    distanceCm: Int?,
    thresholdCm: Int,
    isMonitoring: Boolean,
    isTooClose: Boolean,
    isNightModePaused: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 196.dp
) {
    val maxScaleCm = 60f
    val targetFraction = when {
        !isMonitoring || distanceCm == null -> 0f
        else -> (distanceCm.toFloat() / maxScaleCm).coerceIn(0.08f, 1f)
    }

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "gaugeFraction"
    )

    val activeArcColor by animateColorAsState(
        targetValue = when {
            !isMonitoring || isNightModePaused -> AppColors.TextTertiary
            isTooClose -> AppColors.AlertCoral
            else -> AppColors.PrimaryTeal
        },
        animationSpec = tween(durationMillis = 300),
        label = "gaugeColor"
    )

    val thresholdFraction = (thresholdCm.toFloat() / maxScaleCm).coerceIn(0.2f, 0.9f)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = 14.dp.toPx()
            val inset = strokePx / 2f + 6.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            val startAngle = 140f
            val totalSweep = 260f

            // Background track arc
            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active distance sweep arc
            if (animatedFraction > 0.01f) {
                drawArc(
                    color = activeArcColor,
                    startAngle = startAngle,
                    sweepAngle = totalSweep * animatedFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Threshold notch marker on the gauge ring
            val thresholdAngleDeg = startAngle + totalSweep * thresholdFraction
            val rad = Math.toRadians(thresholdAngleDeg.toDouble())
            val radius = arcSize.width / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val innerPt = Offset(
                x = center.x + (radius - strokePx * 0.65f) * cos(rad).toFloat(),
                y = center.y + (radius - strokePx * 0.65f) * sin(rad).toFloat()
            )
            val outerPt = Offset(
                x = center.x + (radius + strokePx * 0.65f) * cos(rad).toFloat(),
                y = center.y + (radius + strokePx * 0.65f) * sin(rad).toFloat()
            )
            drawLine(
                color = AppColors.TextPrimary.copy(alpha = 0.55f),
                start = innerPt,
                end = outerPt,
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Center live readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val mainValue = when {
                !isMonitoring -> "--"
                distanceCm != null -> "$distanceCm"
                else -> "…"
            }
            Text(
                text = mainValue,
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1.2).sp,
                color = if (isTooClose && isMonitoring) AppColors.AlertCoral else AppColors.TextPrimary
            )
            Text(
                text = if (isMonitoring && distanceCm != null) "centimeters" else "distance (cm)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = AppColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            val zoneText = when {
                !isMonitoring -> "Guard Off"
                isNightModePaused -> "Night Quiet"
                distanceCm == null -> "Looking for face"
                isTooClose -> "Move Back"
                else -> "Safe Zone"
            }
            Text(
                text = zoneText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    !isMonitoring || isNightModePaused -> AppColors.TextTertiary
                    isTooClose -> AppColors.AlertCoral
                    else -> AppColors.PrimaryTeal
                }
            )
        }
    }
}
