package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ChartPoint
import com.example.domain.WeekDayBar
import com.example.ui.theme.ElectricTeal
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.VoltLime
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun WeeklyVolumeBarChart(
    days: List<WeekDayBar>,
    todayKey: String,
    modifier: Modifier = Modifier
) {
    val maxVolume = max(days.maxOfOrNull { it.totalVolumeKg } ?: 0.0, 1.0)
    val primaryColor = VoltLime
    val secondaryColor = ElectricTeal
    val emptyBarColor = SlateBorder.copy(alpha = 0.45f)
    val gridColor = SlateBorder.copy(alpha = 0.35f)

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                for (i in 0..2) {
                    val y = height * (0.15f + i * 0.35f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                if (days.isNotEmpty()) {
                    val slotWidth = width / days.size
                    val barWidth = (slotWidth * 0.46f).coerceAtMost(30.dp.toPx())
                    days.forEachIndexed { index, day ->
                        val centerX = slotWidth * index + slotWidth / 2f
                        val fraction = (day.totalVolumeKg / maxVolume).toFloat().coerceIn(0f, 1f)
                        val barHeight = if (day.totalVolumeKg > 0.0) {
                            (height * 0.85f * fraction).coerceAtLeast(10.dp.toPx())
                        } else {
                            6.dp.toPx()
                        }
                        val topY = height - barHeight
                        val barBrush = when {
                            day.totalVolumeKg <= 0.0 -> Brush.verticalGradient(listOf(emptyBarColor, emptyBarColor))
                            day.dateKey == todayKey -> Brush.verticalGradient(listOf(primaryColor, primaryColor.copy(alpha = 0.65f)))
                            else -> Brush.verticalGradient(listOf(secondaryColor, secondaryColor.copy(alpha = 0.5f)))
                        }
                        drawRoundRect(
                            brush = barBrush,
                            topLeft = Offset(centerX - barWidth / 2f, topY),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEach { day ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day.shortDay,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (day.dateKey == todayKey) FontWeight.Bold else FontWeight.Medium,
                        color = if (day.dateKey == todayKey) VoltLime else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (day.totalVolumeKg > 0) "${day.totalVolumeKg.roundToInt()}" else "-",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day.totalVolumeKg > 0) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressionLineChart(
    points: List<ChartPoint>,
    lineColor: Color = VoltLime,
    secondaryLineColor: Color = SkyCyan,
    primaryLabel: String = "Primary",
    secondaryLabel: String? = null,
    unitSuffix: String = "",
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Not enough data points yet",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val allValues = buildList {
        points.forEach {
            add(it.value)
            it.secondaryValue?.let { sec -> if (secondaryLabel != null) add(sec) }
        }
    }
    val minVal = (allValues.minOrNull() ?: 0.0) * 0.9
    val maxVal = max((allValues.maxOrNull() ?: 1.0) * 1.05, minVal + 1.0)
    val range = (maxVal - minVal).coerceAtLeast(1.0)
    val gridColor = SlateBorder.copy(alpha = 0.35f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(lineColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = primaryLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (secondaryLabel != null && points.any { it.secondaryValue != null }) {
                    Spacer(modifier = Modifier.width(14.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(secondaryLineColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = secondaryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            val latest = points.last()
            Text(
                text = "Latest: ${formatChartValue(latest.value)}$unitSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = lineColor
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val padX = 12.dp.toPx()
                val padY = 12.dp.toPx()
                val usableW = (width - padX * 2).coerceAtLeast(1f)
                val usableH = (height - padY * 2).coerceAtLeast(1f)

                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                for (i in 0..2) {
                    val y = padY + usableH * (i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                fun xFor(index: Int): Float = if (points.size == 1) {
                    width / 2f
                } else {
                    padX + usableW * (index.toFloat() / (points.size - 1))
                }

                fun yFor(value: Double): Float {
                    val norm = ((value - minVal) / range).toFloat().coerceIn(0f, 1f)
                    return padY + usableH * (1f - norm)
                }

                // Secondary line if requested
                if (secondaryLabel != null) {
                    val secPoints = points.mapIndexedNotNull { idx, pt ->
                        pt.secondaryValue?.let { Offset(xFor(idx), yFor(it)) }
                    }
                    if (secPoints.size >= 2) {
                        val secPath = Path().apply {
                            moveTo(secPoints.first().x, secPoints.first().y)
                            for (i in 1 until secPoints.size) {
                                lineTo(secPoints[i].x, secPoints[i].y)
                            }
                        }
                        drawPath(
                            path = secPath,
                            color = secondaryLineColor.copy(alpha = 0.75f),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    secPoints.forEach { offset ->
                        drawCircle(color = secondaryLineColor, radius = 3.5.dp.toPx(), center = offset)
                    }
                }

                // Primary area + line
                val primaryOffsets = points.mapIndexed { idx, pt ->
                    Offset(xFor(idx), yFor(pt.value))
                }
                if (primaryOffsets.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(primaryOffsets.first().x, primaryOffsets.first().y)
                        for (i in 1 until primaryOffsets.size) {
                            lineTo(primaryOffsets[i].x, primaryOffsets[i].y)
                        }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(primaryOffsets.last().x, height)
                        lineTo(primaryOffsets.first().x, height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = 0.28f),
                                lineColor.copy(alpha = 0.0f)
                            )
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                primaryOffsets.forEach { offset ->
                    drawCircle(color = Color(0xFF0B0F14), radius = 6.dp.toPx(), center = offset)
                    drawCircle(color = lineColor, radius = 4.2.dp.toPx(), center = offset)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val labelsToShow = if (points.size <= 5) {
                points
            } else {
                listOf(points.first(), points[points.size / 2], points.last())
            }
            labelsToShow.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MuscleDistributionChart(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Text(
            text = "Log workouts to see your muscle group training distribution.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    val total = points.sumOf { it.value }.coerceAtLeast(1.0)
    val maxVal = points.maxOf { it.value }.coerceAtLeast(1.0)
    val palette = listOf(VoltLime, ElectricTeal, SkyCyan, Color(0xFFF59E0B), Color(0xFF818CF8))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        points.forEachIndexed { idx, pt ->
            val pct = ((pt.value / total) * 100.0).roundToInt()
            val barFraction = (pt.value / maxVal).toFloat().coerceIn(0.05f, 1f)
            val color = palette[idx % palette.size]
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${pt.value.roundToInt()} sets ($pct%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = color
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(SlateBorder.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(barFraction)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(color)
                    )
                }
            }
        }
    }
}

private fun formatChartValue(v: Double): String {
    return if (v % 1.0 == 0.0) v.toInt().toString()
    else String.format(java.util.Locale.US, "%.1f", v)
}
