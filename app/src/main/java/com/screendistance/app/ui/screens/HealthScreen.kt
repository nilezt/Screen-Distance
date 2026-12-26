package com.screendistance.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screendistance.app.ui.theme.AppColors
import kotlinx.coroutines.delay

private data class EyeExercise(
    val title: String,
    val subtitle: String,
    val durationSec: Int,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val instructions: String
)

private val EYE_EXERCISES = listOf(
    EyeExercise(
        title = "20-20-20 Distance Rest",
        subtitle = "Look 6 meters (20 ft) away for 20 sec",
        durationSec = 20,
        icon = Icons.Rounded.RemoveRedEye,
        iconBg = AppColors.DistanceBlueBg,
        iconTint = AppColors.DistanceBlue,
        instructions = "Look away from your phone toward a distant window, tree, or wall at least 6 meters away. Keep your jaw and eyes relaxed while blinking naturally."
    ),
    EyeExercise(
        title = "Slow Blink Hydration",
        subtitle = "10 gentle full blinks to refresh tear film",
        durationSec = 30,
        icon = Icons.Rounded.SelfImprovement,
        iconBg = AppColors.TimePurpleBg,
        iconTint = AppColors.PrimaryPurple,
        instructions = "Close your eyes completely, pause 2 seconds, then gently open. Repeat slowly to spread fresh lipid tears across the cornea and relieve dryness."
    ),
    EyeExercise(
        title = "Near–Far Focus Shift",
        subtitle = "Train lens accommodation muscles",
        durationSec = 40,
        icon = Icons.Rounded.CenterFocusStrong,
        iconBg = AppColors.GreenBg,
        iconTint = AppColors.GreenAccent,
        instructions = "Hold your thumb ~25cm in front of your face and focus on it for 5 seconds, then shift focus to an object across the room for 5 seconds. Repeat."
    ),
    EyeExercise(
        title = "Figure-8 Eye Tracking",
        subtitle = "Release tight extraocular muscles",
        durationSec = 30,
        icon = Icons.Rounded.Loop,
        iconBg = AppColors.AmberBg,
        iconTint = AppColors.AmberAccent,
        instructions = "Imagine a large horizontal figure-8 about 3 meters ahead. Trace it smoothly with your eyes (keep your head still) for 15 seconds, then reverse direction."
    )
)

@Composable
fun HealthScreen(alertDistanceCm: Int) {
    // 20-20-20 Rule interactive timer state (20 min work -> 20 sec break)
    var isBreakPhase by remember { mutableStateOf(false) }
    var isTimerRunning by remember { mutableStateOf(false) }
    var remainingSec by remember { mutableIntStateOf(20 * 60) }
    var activeExercise by remember { mutableStateOf<EyeExercise?>(null) }

    val totalPhaseSec = if (isBreakPhase) 20 else 20 * 60

    LaunchedEffect(isTimerRunning, isBreakPhase) {
        while (isTimerRunning && remainingSec > 0) {
            delay(1_000L)
            remainingSec -= 1
        }
        if (isTimerRunning && remainingSec == 0) {
            isBreakPhase = !isBreakPhase
            remainingSec = if (isBreakPhase) 20 else 20 * 60
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Eye Health",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Daily habits & guided relaxation for strain-free viewing",
            fontSize = 14.sp,
            color = AppColors.TextSecondary
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 20-20-20 Rule Timer Hero Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = if (isBreakPhase) AppColors.GreenCardBg else AppColors.HeroLavender
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White
                ) {
                    Text(
                        text = if (isBreakPhase) "Break Time • Look 20 ft Away" else "20-20-20 Rule Timer",
                        color = if (isBreakPhase) AppColors.GreenAccent else AppColors.PrimaryPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(contentAlignment = Alignment.Center) {
                    val progress = remainingSec.toFloat() / totalPhaseSec.toFloat()
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(124.dp),
                        color = if (isBreakPhase) AppColors.GreenAccent else AppColors.PrimaryPurple,
                        trackColor = Color.White,
                        strokeWidth = 9.dp,
                        strokeCap = StrokeCap.Round
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val min = remainingSec / 60
                        val sec = remainingSec % 60
                        Text(
                            text = String.format("%02d:%02d", min, sec),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Text(
                            text = if (isBreakPhase) "rest eyes" else "screen session",
                            fontSize = 11.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { isTimerRunning = !isTimerRunning },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBreakPhase) AppColors.GreenAccent else AppColors.PrimaryPurple
                        )
                    ) {
                        Icon(
                            imageVector = if (isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isTimerRunning) "Pause" else "Start")
                    }

                    OutlinedButton(
                        onClick = {
                            isTimerRunning = false
                            isBreakPhase = false
                            remainingSec = 20 * 60
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AppColors.PrimaryPurple.copy(alpha = 0.3f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset",
                            tint = AppColors.PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            isBreakPhase = !isBreakPhase
                            remainingSec = if (isBreakPhase) 20 else 20 * 60
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AppColors.PrimaryPurple.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = if (isBreakPhase) "Work" else "20s Break",
                            color = AppColors.PrimaryPurple,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Guided Eye Exercises",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))

        EYE_EXERCISES.forEach { exercise ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { activeExercise = exercise },
                shape = RoundedCornerShape(18.dp),
                color = AppColors.Surface,
                border = BorderStroke(1.dp, AppColors.CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(exercise.iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = exercise.icon,
                            contentDescription = exercise.title,
                            tint = exercise.iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exercise.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = exercise.subtitle,
                            fontSize = 13.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = AppColors.HeroLavender
                    ) {
                        Text(
                            text = "${exercise.durationSec}s",
                            color = AppColors.PrimaryPurple,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Ergonomic Distance Guide Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = AppColors.Surface,
            border = BorderStroke(1.dp, AppColors.CardBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Straighten,
                        contentDescription = null,
                        tint = AppColors.PrimaryPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Healthy Viewing Distance Guide",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "• Smartphones: 30 – 40 cm (12 – 16 inches) — your current alert threshold is ${alertDistanceCm}cm.\n" +
                        "• Tablets & e-Readers: 40 – 50 cm.\n" +
                        "• Ambient Lighting: Match screen brightness to room lighting to minimize pupil fatigue.\n" +
                        "• Why it matters: Holding a phone closer than 30cm increases accommodative strain and is linked to digital eye fatigue and myopia progression.",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary,
                    lineHeight = 21.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    activeExercise?.let { exercise ->
        ExerciseTimerDialog(
            exercise = exercise,
            onDismiss = { activeExercise = null }
        )
    }
}

@Composable
private fun ExerciseTimerDialog(
    exercise: EyeExercise,
    onDismiss: () -> Unit
) {
    var secondsLeft by remember(exercise) { mutableIntStateOf(exercise.durationSec) }
    var running by remember(exercise) { mutableStateOf(true) }

    LaunchedEffect(running, secondsLeft) {
        if (running && secondsLeft > 0) {
            delay(1_000L)
            secondsLeft -= 1
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(exercise.title, fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = exercise.instructions,
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = if (secondsLeft > 0) "${secondsLeft}s" else "Done!",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (secondsLeft > 0) AppColors.PrimaryPurple else AppColors.GreenAccent,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (secondsLeft == 0) {
                        onDismiss()
                    } else {
                        running = !running
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryPurple)
            ) {
                Text(
                    when {
                        secondsLeft == 0 -> "Finish"
                        running -> "Pause"
                        else -> "Resume"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
