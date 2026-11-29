package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.DateUtils
import com.example.domain.ExerciseProgressReport
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricTile
import com.example.ui.components.ProgressionLineChart
import com.example.ui.components.WorkoutEntrySetCard
import com.example.ui.components.formatNumber
import com.example.ui.components.formatVolume
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricTeal
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VoltLime

@Composable
fun ProgressScreen(
    availableExercises: List<String>,
    report: ExerciseProgressReport?,
    isWideScreen: Boolean,
    onSelectExercise: (String) -> Unit,
    onNavigateToWorkout: () -> Unit
) {
    var showMonthlyVolume by remember { mutableStateOf(false) }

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
            item {
                Column {
                    Text(
                        text = "Strength & Volume Trends",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Progress Tracking",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            if (availableExercises.isEmpty() || report == null) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Filled.ShowChart,
                        title = "No exercise progress data yet",
                        subtitle = "Log exercises with per-set weights and reps to unlock weight progression, rep trends, personal bests, and volume charts.",
                        actionLabel = "Log First Exercise",
                        onAction = onNavigateToWorkout
                    )
                }
            } else {
                // Exercise Picker Chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableExercises.forEach { name ->
                            FilterChip(
                                selected = name.equals(report.exerciseName, ignoreCase = true),
                                onClick = { onSelectExercise(name) },
                                label = { Text(name) },
                                modifier = Modifier.testTag("progress_exercise_chip_${name.lowercase().replace(' ', '_')}")
                            )
                        }
                    }
                }

                // Personal Best & Volume KPIs
                item {
                    val weightDeltaStr = if (report.weightChangeKg >= 0) {
                        "+${formatNumber(report.weightChangeKg)} kg"
                    } else {
                        "${formatNumber(report.weightChangeKg)} kg"
                    }
                    val repDeltaStr = if (report.repChange >= 0) "+${report.repChange} reps" else "${report.repChange} reps"

                    if (isWideScreen) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            KpiMetricTile(
                                title = "Personal Best",
                                value = "${formatNumber(report.personalBestWeightKg)} kg",
                                subtitle = "$weightDeltaStr since start",
                                icon = Icons.Filled.EmojiEvents,
                                accentColor = VoltLime,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricTile(
                                title = "Est. 1RM",
                                value = "${formatNumber(report.estimatedOneRepMaxKg)} kg",
                                subtitle = "Epley estimate",
                                icon = Icons.Filled.Speed,
                                accentColor = ElectricTeal,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricTile(
                                title = "Best Set Vol",
                                value = formatVolume(report.bestVolumeSetKg),
                                subtitle = "${report.sessionCount} sessions",
                                icon = Icons.Filled.FitnessCenter,
                                accentColor = SkyCyan,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricTile(
                                title = "Total Volume",
                                value = formatVolume(report.totalVolumeKg),
                                subtitle = repDeltaStr,
                                icon = Icons.Filled.Scale,
                                accentColor = AmberGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KpiMetricTile(
                                    title = "Personal Best",
                                    value = "${formatNumber(report.personalBestWeightKg)} kg",
                                    subtitle = "$weightDeltaStr since start",
                                    icon = Icons.Filled.EmojiEvents,
                                    accentColor = VoltLime,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiMetricTile(
                                    title = "Est. 1RM",
                                    value = "${formatNumber(report.estimatedOneRepMaxKg)} kg",
                                    subtitle = "Epley estimate",
                                    icon = Icons.Filled.Speed,
                                    accentColor = ElectricTeal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KpiMetricTile(
                                    title = "Best Set Vol",
                                    value = formatVolume(report.bestVolumeSetKg),
                                    subtitle = "${report.sessionCount} sessions",
                                    icon = Icons.Filled.FitnessCenter,
                                    accentColor = SkyCyan,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiMetricTile(
                                    title = "Total Volume",
                                    value = formatVolume(report.totalVolumeKg),
                                    subtitle = repDeltaStr,
                                    icon = Icons.Filled.Scale,
                                    accentColor = AmberGold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Weight Progression Chart
                item {
                    ChartCard(
                        title = "Weight Progression — ${report.exerciseName}",
                        subtitle = "Top set weight vs average set weight across sessions"
                    ) {
                        ProgressionLineChart(
                            points = report.weightProgression,
                            lineColor = VoltLime,
                            secondaryLineColor = SkyCyan,
                            primaryLabel = "Top Weight (kg)",
                            secondaryLabel = "Avg Weight (kg)",
                            unitSuffix = " kg"
                        )
                    }
                }

                // Rep Progression Chart
                item {
                    ChartCard(
                        title = "Repetition Progression",
                        subtitle = "Total session reps vs highest-rep set"
                    ) {
                        ProgressionLineChart(
                            points = report.repProgression,
                            lineColor = ElectricTeal,
                            secondaryLineColor = AmberGold,
                            primaryLabel = "Total Reps",
                            secondaryLabel = "Best Set Reps",
                            unitSuffix = " reps"
                        )
                    }
                }

                // Weekly & Monthly Volume Chart
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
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
                                    Text(
                                        text = "Workout Volume (Weight × Reps)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (showMonthlyVolume) "Monthly total volume" else "Weekly total volume",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = !showMonthlyVolume,
                                        onClick = { showMonthlyVolume = false },
                                        label = { Text("Weekly") }
                                    )
                                    FilterChip(
                                        selected = showMonthlyVolume,
                                        onClick = { showMonthlyVolume = true },
                                        label = { Text("Monthly") }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            AnimatedContent(
                                targetState = showMonthlyVolume,
                                transitionSpec = {
                                    (slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { if (targetState) it / 5 else -it / 5 } +
                                        fadeIn(tween(220))) togetherWith
                                        (slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { if (targetState) -it / 5 else it / 5 } +
                                            fadeOut(tween(180)))
                                },
                                label = "progress_volume_chart_transition"
                            ) { monthly ->
                                ProgressionLineChart(
                                    points = if (monthly) report.monthlyVolume else report.weeklyVolume,
                                    lineColor = SkyCyan,
                                    primaryLabel = if (monthly) "Monthly Volume (kg)" else "Weekly Volume (kg)",
                                    unitSuffix = " kg"
                                )
                            }
                        }
                    }
                }

                // Session Breakdown
                item {
                    Text(
                        text = "${report.exerciseName} Session Log (${report.sessionHistory.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(report.sessionHistory, key = { it.id }) { entry ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${entry.dayOfWeek} • ${DateUtils.formatFullDate(entry.dateKey)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        WorkoutEntrySetCard(entry = entry)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ChartCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
