package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.DateUtils
import com.example.domain.GrowthPotentialLevel
import com.example.domain.MuscleGroupAnalytics
import com.example.domain.MuscleGrowthReport
import com.example.model.BodyMeasurement
import com.example.ui.components.MuscleDistributionChart
import com.example.ui.components.ProgressionLineChart
import com.example.ui.components.formatVolume
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import com.example.ui.theme.ElectricTeal
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VoltLime
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuscleGrowthScreen(
    report: MuscleGrowthReport,
    measurements: List<BodyMeasurement>,
    onSaveMeasurement: (
        measurementId: String?,
        dateKey: String,
        bodyWeightKg: Double,
        chestCm: Double?,
        waistCm: Double?,
        bicepsCm: Double?,
        forearmCm: Double?,
        shoulderCm: Double?,
        thighCm: Double?,
        calfCm: Double?,
        notes: String?
    ) -> Unit,
    onDeleteMeasurement: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var expandedMuscle by remember { mutableStateOf<String?>(null) }

    val tabs = listOf("Forecast & Report", "Muscle Groups", "Measurements")

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 960.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Analytics Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_analytics_banner),
                        contentDescription = "Muscle growth analytics artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.25f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "11 Muscle Groups • Consistency & Body Metrics",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.growth_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Realistic Hypertrophy vs Strength Disclaimer
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SkyCyan.copy(alpha = 0.45f), MaterialTheme.shapes.medium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = SkyCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.growth_disclaimer),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Sub-Navigation Tabs
            item {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("growth_tab_$idx")
                        )
                    }
                }
            }

            item {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { width ->
                            if (forward) width / 5 else -width / 5
                        } + fadeIn(tween(240))) togetherWith
                            (slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { width ->
                                if (forward) -width / 6 else width / 6
                            } + fadeOut(tween(180)))
                    },
                    label = "growth_tab_transition"
                ) { activeTab ->
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        when (activeTab) {
                            0 -> {
                                Text(
                                    text = "Muscle Gain Forecast (Non-Guaranteed Estimates)",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                report.forecasts.forEach { outlook ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = outlook.horizonLabel.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = outlook.outlookTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = outlook.summary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            outlook.focusAreas.forEach { focus ->
                                                Text(
                                                    text = "• $focus",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        }
                                    }
                                }

                                // Muscle Group Training Distribution Chart
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    shape = MaterialTheme.shapes.large
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Muscle Group Training Distribution",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Total sets across trained muscle groups",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        MuscleDistributionChart(points = report.distributionChart)
                                    }
                                }

                                // 7-Section Final Muscle Growth Report
                                val f = report.finalReport
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), MaterialTheme.shapes.large),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    shape = MaterialTheme.shapes.large
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "Final Muscle Growth Report",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        ReportBlock("1. Overall Workout Performance", f.overallPerformance)
                                        ReportBlock("2. Strongest Progressing Muscle Group", f.strongestMuscleGroup)
                                        ReportBlock(
                                            "3. Muscle Groups Requiring Attention",
                                            f.attentionMuscleGroups.joinToString("\n• ", prefix = "• ")
                                        )
                                        ReportBlock(
                                            "4. Top Strength-Improving Exercises",
                                            f.topStrengthExercises.joinToString("\n• ", prefix = "• ")
                                        )
                                        ReportBlock("5. Training Consistency", f.trainingConsistency)
                                        ReportBlock("6. Body Measurement Changes", f.bodyMeasurementChanges)
                                        ReportBlock(
                                            "7. Personalized Recommendations",
                                            f.recommendations.joinToString("\n• ", prefix = "• ")
                                        )
                                    }
                                }
                            }

                            1 -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "All 11 Muscle Groups",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Tap any muscle group to view weekly volume, monthly strength, development trend & exercise logs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                report.muscleAnalytics.forEach { item ->
                                    val isExpanded = expandedMuscle == item.muscleGroup.label
                                    MuscleGroupAnalyticsCard(
                                        item = item,
                                        expanded = isExpanded,
                                        onToggleExpand = {
                                            expandedMuscle = if (isExpanded) null else item.muscleGroup.label
                                        }
                                    )
                                }
                            }

                            2 -> {
                                MeasurementsTabContent(
                                    measurements = measurements,
                                    deltas = report.measurementDeltas,
                                    bodyWeightTrend = report.bodyWeightTrend,
                                    onSaveMeasurement = onSaveMeasurement,
                                    onDeleteMeasurement = onDeleteMeasurement
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun ReportBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MuscleGroupAnalyticsCard(
    item: MuscleGroupAnalytics,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val badgeColor = when (item.growthPotential) {
        GrowthPotentialLevel.EXCELLENT -> VoltLime
        GrowthPotentialLevel.GOOD -> ElectricTeal
        GrowthPotentialLevel.MODERATE -> AmberGold
        GrowthPotentialLevel.NEEDS_IMPROVEMENT -> CoralRose
        GrowthPotentialLevel.INSUFFICIENT_DATA -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val borderColor by animateColorAsState(
        targetValue = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(220),
        label = "muscle_card_border"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            .border(
                width = 1.dp,
                color = borderColor,
                shape = MaterialTheme.shapes.large
            )
            .clickable(onClick = onToggleExpand)
            .testTag("muscle_analytics_card_${item.muscleGroup.label.lowercase()}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.muscleGroup.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(badgeColor.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = item.growthPotential.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${item.totalWorkouts} workouts • ${item.totalSets} sets • ${formatVolume(item.totalVolumeKg)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse details" else "Expand details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Metrics strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MiniStat("Freq/wk", String.format(Locale.US, "%.1f", item.sessionsPerWeek))
                MiniStat("Strength", formatSignedPct(item.weightProgressionPercent))
                MiniStat("Weekly", formatSignedPct(item.weeklyProgressPercent))
                MiniStat("Monthly", formatSignedPct(item.monthlyProgressPercent))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.statusNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Analytical Stimulus Criteria
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Hypertrophy Stimulus Signals",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SignalCheckRow("Training volume increasing", item.isVolumeIncreasing)
                        SignalCheckRow("Strength (top weight) improving", item.isStrengthImproving)
                        SignalCheckRow("Consistent weekly schedule", item.isConsistent)
                        SignalCheckRow("Sufficient frequency (≥1.5/wk or ≥8 sets)", item.isFrequencySufficient)
                    }

                    // Separate Charts for this Muscle Group
                    Text(
                        text = "Weekly Training Volume (${item.muscleGroup.label})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ProgressionLineChart(
                        points = item.weeklyVolumeChart,
                        lineColor = VoltLime,
                        primaryLabel = "Weekly Volume (kg)",
                        unitSuffix = " kg"
                    )

                    Text(
                        text = "Monthly Strength Progression",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ProgressionLineChart(
                        points = item.monthlyStrengthChart,
                        lineColor = ElectricTeal,
                        secondaryLineColor = SkyCyan,
                        primaryLabel = "Max Weight (kg)",
                        secondaryLabel = "Avg Weight (kg)",
                        unitSuffix = " kg"
                    )

                    Text(
                        text = "Estimated Development Stimulus Trend",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ProgressionLineChart(
                        points = item.developmentTrendChart,
                        lineColor = SkyCyan,
                        primaryLabel = "Stimulus Index"
                    )

                    if (item.exerciseHistory.isNotEmpty()) {
                        Text(
                            text = "Recent ${item.muscleGroup.label} Exercises",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        item.exerciseHistory.take(5).forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.exerciseName,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = DateUtils.formatShortDate(entry.dateKey),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${entry.totalSets} sets • max ${entry.maxWeightKg} kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SignalCheckRow(label: String, active: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (active) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (active) VoltLime else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatSignedPct(value: Double?): String {
    if (value == null) return "—"
    val sign = if (value > 0) "+" else ""
    return "$sign${String.format(Locale.US, "%.0f", value)}%"
}
