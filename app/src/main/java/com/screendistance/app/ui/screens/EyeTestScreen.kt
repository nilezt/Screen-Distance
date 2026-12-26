package com.screendistance.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screendistance.app.data.db.EyeTestResultEntity
import com.screendistance.app.ui.theme.AppColors
import kotlinx.coroutines.delay

private enum class ActiveEyeTest {
    NONE,
    AMSLER,
    DRY_EYE,
    EYE_FATIGUE
}

@Composable
fun EyeTestScreen(
    recentResults: List<EyeTestResultEntity>,
    todayAlerts: Int,
    onSaveResult: (testType: String, score: Int, summary: String) -> Unit
) {
    var activeTest by remember { mutableStateOf(ActiveEyeTest.NONE) }

    val latestByType = remember(recentResults) {
        recentResults.groupBy { it.testType }.mapValues { it.value.firstOrNull() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Unlocked Banner (replaces the "PRO Only" paywall in the reference screenshot)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AppColors.HeroLavender,
            border = BorderStroke(1.dp, AppColors.PrimaryPurple.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = AppColors.PrimaryPurple,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Eye Self-Checks Ready",
                        color = AppColors.PrimaryPurple,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "All interactive vision self-tests are unlocked offline",
                        color = AppColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Self-Check",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "For reference only — not a substitute for professional medical diagnosis",
            fontSize = 13.sp,
            color = AppColors.TextTertiary,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        EyeTestCard(
            icon = Icons.Rounded.GridOn,
            title = "Amsler Grid",
            subtitle = "Self-check for macular issues",
            latestSummary = latestByType["AMSLER"]?.summary,
            onClick = { activeTest = ActiveEyeTest.AMSLER }
        )

        Spacer(modifier = Modifier.height(14.dp))

        EyeTestCard(
            icon = Icons.Rounded.WaterDrop,
            title = "Dry Eye Test",
            subtitle = "Check your dry eye level",
            latestSummary = latestByType["DRY_EYE"]?.summary,
            onClick = { activeTest = ActiveEyeTest.DRY_EYE }
        )

        Spacer(modifier = Modifier.height(14.dp))

        EyeTestCard(
            icon = Icons.Rounded.Schedule,
            title = "Eye Fatigue",
            subtitle = "Measure accumulated fatigue",
            latestSummary = latestByType["EYE_FATIGUE"]?.summary,
            onClick = { activeTest = ActiveEyeTest.EYE_FATIGUE }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }

    when (activeTest) {
        ActiveEyeTest.AMSLER -> AmslerGridDialog(
            onDismiss = { activeTest = ActiveEyeTest.NONE },
            onComplete = { score, summary ->
                onSaveResult("AMSLER", score, summary)
                activeTest = ActiveEyeTest.NONE
            }
        )
        ActiveEyeTest.DRY_EYE -> DryEyeTestDialog(
            onDismiss = { activeTest = ActiveEyeTest.NONE },
            onComplete = { score, summary ->
                onSaveResult("DRY_EYE", score, summary)
                activeTest = ActiveEyeTest.NONE
            }
        )
        ActiveEyeTest.EYE_FATIGUE -> EyeFatigueDialog(
            todayAlerts = todayAlerts,
            onDismiss = { activeTest = ActiveEyeTest.NONE },
            onComplete = { score, summary ->
                onSaveResult("EYE_FATIGUE", score, summary)
                activeTest = ActiveEyeTest.NONE
            }
        )
        ActiveEyeTest.NONE -> Unit
    }
}

@Composable
private fun EyeTestCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    latestSummary: String?,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = AppColors.Surface,
        border = BorderStroke(1.dp, AppColors.CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppColors.HeroLavender),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = AppColors.MascotPurple,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                if (latestSummary != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = AppColors.GreenAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Last: $latestSummary",
                            fontSize = 12.sp,
                            color = AppColors.GreenAccent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = AppColors.TextTertiary
            )
        }
    }
}

@Composable
private fun AmslerGridDialog(
    onDismiss: () -> Unit,
    onComplete: (score: Int, summary: String) -> Unit
) {
    val gridSize = 16
    val markedCells = remember { mutableStateListOf<Pair<Int, Int>>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text("Amsler Grid Self-Check", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Hold phone ~30cm away. Cover one eye and stare at the center dot. Tap any squares where lines look wavy, blurry, or missing.",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFAFAFC))
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val col = ((offset.x / size.width) * gridSize).toInt().coerceIn(0, gridSize - 1)
                                val row = ((offset.y / size.height) * gridSize).toInt().coerceIn(0, gridSize - 1)
                                val cell = col to row
                                if (cell in markedCells) markedCells.remove(cell) else markedCells.add(cell)
                            }
                        }
                ) {
                    val cellW = size.width / gridSize
                    val cellH = size.height / gridSize

                    markedCells.forEach { (c, r) ->
                        drawRect(
                            color = AppColors.AlertRed.copy(alpha = 0.28f),
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW, cellH)
                        )
                    }

                    for (i in 0..gridSize) {
                        val x = i * cellW
                        val y = i * cellH
                        drawLine(
                            color = Color(0xFF2B2B38),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = if (i == 0 || i == gridSize) 2.5f else 1.2f
                        )
                        drawLine(
                            color = Color(0xFF2B2B38),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = if (i == 0 || i == gridSize) 2.5f else 1.2f
                        )
                    }

                    // Center fixation dot
                    drawCircle(
                        color = Color.Black,
                        radius = 5.dp.toPx(),
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (markedCells.isEmpty()) {
                        "No distortions marked"
                    } else {
                        "${markedCells.size} distorted area(s) marked — consider an eye exam"
                    },
                    fontSize = 12.sp,
                    color = if (markedCells.isEmpty()) AppColors.GreenAccent else AppColors.AlertRed,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = markedCells.size
                    val score = (100 - count * 12).coerceIn(20, 100)
                    val summary = if (count == 0) {
                        "Normal (all lines straight)"
                    } else {
                        "$count region(s) flagged — consult optometrist"
                    }
                    onComplete(score, summary)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryPurple)
            ) {
                Text("Save Result")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun DryEyeTestDialog(
    onDismiss: () -> Unit,
    onComplete: (score: Int, summary: String) -> Unit
) {
    var running by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var blinkRecorded by remember { mutableStateOf(false) }

    val symptoms = listOf(
        "Eyes feel gritty, burning, or sandy",
        "Redness or irritation after screen use",
        "Blurry vision that clears when blinking",
        "Sensitivity to bright light or AC wind"
    )
    val checked = remember { mutableStateListOf(false, false, false, false) }

    LaunchedEffect(running) {
        while (running) {
            delay(1_000L)
            elapsedSec += 1
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Dry Eye Self-Check", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = "Step 1: Keep your eyes comfortably open without blinking. Tap Stop as soon as you feel dryness or need to blink.",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = AppColors.HeroLavender
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${elapsedSec}s",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.PrimaryPurple
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (running) {
                                        running = false
                                        blinkRecorded = true
                                    } else {
                                        elapsedSec = 0
                                        blinkRecorded = false
                                        running = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryPurple)
                            ) {
                                Text(if (running) "I Blinked" else "Start Timer")
                            }
                            if (blinkRecorded || elapsedSec > 0) {
                                OutlinedButton(onClick = {
                                    running = false
                                    elapsedSec = 0
                                    blinkRecorded = false
                                }) {
                                    Text("Reset")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Step 2: Select any current symptoms",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                symptoms.forEachIndexed { idx, label ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { checked[idx] = !checked[idx] }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked[idx],
                            onCheckedChange = { checked[idx] = it },
                            colors = CheckboxDefaults.colors(checkedColor = AppColors.PrimaryPurple)
                        )
                        Text(label, fontSize = 13.sp, color = AppColors.TextPrimary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val symptomCount = checked.count { it }
                    val tbutPenalty = when {
                        elapsedSec == 0 -> 0
                        elapsedSec >= 10 -> 0
                        elapsedSec >= 6 -> 18
                        else -> 35
                    }
                    val drynessRisk = (symptomCount * 16 + tbutPenalty).coerceIn(0, 100)
                    val healthScore = 100 - drynessRisk
                    val level = when {
                        drynessRisk < 25 -> "Low dryness (${elapsedSec}s)"
                        drynessRisk < 55 -> "Mild dry eye (${elapsedSec}s)"
                        else -> "Moderate–High dry eye (${elapsedSec}s)"
                    }
                    onComplete(healthScore, level)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryPurple)
            ) {
                Text("Save Result")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun EyeFatigueDialog(
    todayAlerts: Int,
    onDismiss: () -> Unit,
    onComplete: (score: Int, summary: String) -> Unit
) {
    val questions = listOf(
        "Heavy or tired eyelids right now",
        "Mild headache around forehead or temples",
        "Difficulty refocusing from phone to far objects",
        "Squinting or leaning closer to read text",
        "Over 2 hours of continuous screen time today"
    )
    val checked = remember { mutableStateListOf(false, false, false, false, false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Eye Fatigue Check", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = "Check any symptoms you've noticed today (combines with your $todayAlerts close-distance alert(s)):",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                questions.forEachIndexed { idx, q ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { checked[idx] = !checked[idx] }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked[idx],
                            onCheckedChange = { checked[idx] = it },
                            colors = CheckboxDefaults.colors(checkedColor = AppColors.PrimaryPurple)
                        )
                        Text(q, fontSize = 13.sp, color = AppColors.TextPrimary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = checked.count { it }
                    val alertContribution = (todayAlerts * 3).coerceAtMost(20)
                    val fatigue = (count * 16 + alertContribution).coerceIn(0, 100)
                    val summary = when {
                        fatigue < 25 -> "Low fatigue ($fatigue%)"
                        fatigue < 60 -> "Moderate fatigue — take a 20s break ($fatigue%)"
                        else -> "High fatigue — rest eyes now ($fatigue%)"
                    }
                    onComplete(100 - fatigue, summary)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryPurple)
            ) {
                Text("Save Result")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
