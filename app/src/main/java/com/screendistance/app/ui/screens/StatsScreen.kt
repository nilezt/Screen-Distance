package com.screendistance.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screendistance.app.domain.HeatmapDay
import com.screendistance.app.domain.StatsOverview
import com.screendistance.app.ui.theme.AppColors
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    overview: StatsOverview,
    onRefresh: () -> Unit
) {
    var selectedDay by remember(overview.heatmapDays) {
        mutableStateOf(overview.heatmapDays.lastOrNull())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Header row matching screenshot 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = "In-Depth Stats",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "30-day eye health analysis",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh stats",
                    tint = AppColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Top 2 KPI Summary Cards (Monitoring Hours & Eye Health Score)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val hoursText = if (overview.totalMonitoringHours >= 1f) {
                String.format("%.1f", overview.totalMonitoringHours)
            } else {
                overview.totalMonitoringHours.roundToInt().toString()
            }
            StatsKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Schedule,
                iconBg = AppColors.TimePurpleBg,
                iconTint = AppColors.PrimaryPurple,
                title = "Monitoring",
                value = hoursText,
                unit = "hours"
            )
            StatsKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.HealthAndSafety,
                iconBg = AppColors.GreenBg,
                iconTint = AppColors.GreenAccent,
                title = "Eye Health",
                value = overview.eyeHealthScore.toString(),
                unit = "pts"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mint-green Week-over-Week Comparison Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AppColors.GreenCardBg,
            border = BorderStroke(1.dp, AppColors.GreenCardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, AppColors.CardBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = AppColors.AlertRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "This week vs. last week",
                        color = AppColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = overview.weekComparison.summaryText,
                        color = AppColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 30-Day Warning Heatmap Section
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = AppColors.PrimaryPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "30-Day Warning Heatmap",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = AppColors.Surface,
            border = BorderStroke(1.dp, AppColors.CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Legend: Few [][][][] Many
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Few",
                        color = AppColors.TextTertiary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    listOf(
                        AppColors.HeatmapLevel1,
                        AppColors.HeatmapLevel2,
                        AppColors.HeatmapLevel3,
                        AppColors.HeatmapLevel4
                    ).forEach { color ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .size(13.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Many",
                        color = AppColors.TextTertiary,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Horizontally scrollable 30-day tiles
                val horizontalState = rememberScrollState(initial = Int.MAX_VALUE)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(horizontalState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    overview.heatmapDays.forEach { day ->
                        val isSelected = selectedDay?.dateKey == day.dateKey
                        HeatmapTile(
                            day = day,
                            isSelected = isSelected,
                            onClick = { selectedDay = day }
                        )
                    }
                }

                // Selected day quick detail bar
                selectedDay?.let { day ->
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColors.HeroLavender)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${day.dayOfWeekShort}, ${day.dateKey}",
                            color = AppColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        val avgStr = if (day.avgDistanceCm > 0) "${day.avgDistanceCm}cm avg" else "No samples"
                        Text(
                            text = "${day.alertCount} alerts • $avgStr",
                            color = AppColors.PrimaryPurple,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 30-Day Warning Trend Line Chart
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ShowChart,
                contentDescription = null,
                tint = AppColors.PrimaryPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "30-Day Warning Trend",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = AppColors.Surface,
            border = BorderStroke(1.dp, AppColors.CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total alerts: ${overview.totalAlerts30Days}",
                        color = AppColors.TextSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (overview.overallAvgDistanceCm > 0) {
                            "Avg distance: ${overview.overallAvgDistanceCm}cm"
                        } else {
                            "Avg distance: --"
                        },
                        color = AppColors.PrimaryPurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                WarningTrendChart(
                    days = overview.heatmapDays,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatsKpiCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    value: String,
    unit: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = AppColors.Surface,
        border = BorderStroke(1.dp, AppColors.CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    color = AppColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = AppColors.TextPrimary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(value)
                    }
                    append(" ")
                    withStyle(
                        SpanStyle(
                            color = AppColors.TextSecondary,
                            fontSize = 14.sp
                        )
                    ) {
                        append(unit)
                    }
                }
            )
        }
    }
}

@Composable
private fun HeatmapTile(
    day: HeatmapDay,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tileColor = when (day.intensityLevel) {
        0 -> AppColors.HeatmapLevel0
        1 -> AppColors.HeatmapLevel1
        2 -> AppColors.HeatmapLevel2
        3 -> AppColors.HeatmapLevel3
        else -> AppColors.HeatmapLevel4
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = day.dayOfWeekShort,
            color = AppColors.TextTertiary,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(tileColor)
                .then(
                    if (isSelected) {
                        Modifier.border(2.dp, AppColors.PrimaryPurple, RoundedCornerShape(9.dp))
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (day.alertCount > 0) {
                Text(
                    text = day.alertCount.toString(),
                    color = if (day.intensityLevel >= 3) Color.White else AppColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = day.dayOfMonth.toString(),
            color = if (isSelected) AppColors.PrimaryPurple else AppColors.TextTertiary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun WarningTrendChart(
    days: List<HeatmapDay>,
    modifier: Modifier = Modifier
) {
    val maxAlerts = (days.maxOfOrNull { it.alertCount } ?: 0).coerceAtLeast(4)

    Canvas(modifier = modifier) {
        if (days.size < 2) return@Canvas

        val padTop = 12.dp.toPx()
        val padBottom = 16.dp.toPx()
        val chartHeight = size.height - padTop - padBottom
        val stepX = size.width / (days.size - 1).toFloat()

        // Horizontal grid lines
        for (i in 0..2) {
            val y = padTop + (chartHeight / 2f) * i
            drawLine(
                color = AppColors.CardBorder,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val points = days.mapIndexed { index, day ->
            val x = index * stepX
            val ratio = day.alertCount.toFloat() / maxAlerts.toFloat()
            val y = padTop + chartHeight * (1f - ratio)
            Offset(x, y)
        }

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                val prev = points[i - 1]
                val curr = points[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, padTop + chartHeight)
            lineTo(points.first().x, padTop + chartHeight)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    AppColors.PrimaryPurple.copy(alpha = 0.22f),
                    AppColors.PrimaryPurple.copy(alpha = 0.01f)
                ),
                startY = padTop,
                endY = padTop + chartHeight
            )
        )

        drawPath(
            path = linePath,
            color = AppColors.PrimaryPurple,
            style = Stroke(
                width = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        points.filterIndexed { index, _ -> days[index].alertCount > 0 }.forEach { pt ->
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = pt
            )
            drawCircle(
                color = AppColors.PrimaryPurple,
                radius = 2.6.dp.toPx(),
                center = pt
            )
        }
    }
}
