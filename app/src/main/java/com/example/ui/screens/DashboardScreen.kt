package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.DashboardSummary
import com.example.domain.DateUtils
import com.example.model.WorkoutEntry
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricTile
import com.example.ui.components.WeeklyVolumeBarChart
import com.example.ui.components.WorkoutEntrySetCard
import com.example.ui.components.formatVolume
import com.example.ui.components.rememberPressScale
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricTeal
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VoltLime

@Composable
fun DashboardScreen(
    userName: String?,
    summary: DashboardSummary,
    isWideScreen: Boolean,
    onNavigateToWorkout: () -> Unit,
    onNavigateToHistoryDate: (String) -> Unit,
    onEditEntry: (WorkoutEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var showAllTimeStats by remember { mutableStateOf(false) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (!userName.isNullOrBlank()) "Welcome back, $userName" else "IronPulse Training",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Dashboard",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_gym_hero),
                        contentDescription = "Gym hero banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${DateUtils.dayOfWeekFromKey(summary.todayKey)} • ${DateUtils.formatShortDate(summary.todayKey)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (summary.todayExercisesCount > 0) {
                                "${summary.todayExercisesCount} exercises logged today"
                            } else {
                                "Ready for today's session"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val (logBtnInteraction, logBtnScale) = rememberPressScale()
                        Button(
                            onClick = onNavigateToWorkout,
                            interactionSource = logBtnInteraction,
                            modifier = logBtnScale
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_log_workout_button"),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log Workout")
                        }
                    }
                }
            }

            // Stats Scope Toggle + KPI Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showAllTimeStats) "All-Time Totals" else "Today's Totals",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showAllTimeStats,
                            onClick = { showAllTimeStats = false },
                            label = { Text("Today") },
                            modifier = Modifier.testTag("kpi_scope_today")
                        )
                        FilterChip(
                            selected = showAllTimeStats,
                            onClick = { showAllTimeStats = true },
                            label = { Text("All Time") },
                            modifier = Modifier.testTag("kpi_scope_all")
                        )
                    }
                }
            }

            item {
                AnimatedContent(
                    targetState = showAllTimeStats,
                    transitionSpec = {
                        (slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 6 } +
                            fadeIn(tween(220))) togetherWith
                            (slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { -it / 6 } +
                                fadeOut(tween(160)))
                    },
                    label = "dashboard_kpi_transition"
                ) { allTime ->
                    val exercisesCount = if (allTime) summary.allTimeExercisesCount else summary.todayExercisesCount
                    val setsCount = if (allTime) summary.allTimeSetsCount else summary.todaySetsCount
                    val repsCount = if (allTime) summary.allTimeRepsCount else summary.todayRepsCount
                    val volumeKg = if (allTime) summary.allTimeVolumeKg else summary.todayVolumeKg
                    val scopeTag = if (allTime) "All sessions" else "Logged today"

                    if (isWideScreen) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KpiMetricTile(
                            title = "Exercises",
                            value = "$exercisesCount",
                            subtitle = scopeTag,
                            icon = Icons.Filled.FitnessCenter,
                            accentColor = VoltLime,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricTile(
                            title = "Total Sets",
                            value = "$setsCount",
                            subtitle = scopeTag,
                            icon = Icons.Filled.Layers,
                            accentColor = ElectricTeal,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricTile(
                            title = "Total Reps",
                            value = "$repsCount",
                            subtitle = scopeTag,
                            icon = Icons.Filled.Repeat,
                            accentColor = SkyCyan,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricTile(
                            title = "Weight Lifted",
                            value = formatVolume(volumeKg),
                            subtitle = "Total volume",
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
                                title = "Exercises",
                                value = "$exercisesCount",
                                subtitle = scopeTag,
                                icon = Icons.Filled.FitnessCenter,
                                accentColor = VoltLime,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricTile(
                                title = "Total Sets",
                                value = "$setsCount",
                                subtitle = scopeTag,
                                icon = Icons.Filled.Layers,
                                accentColor = ElectricTeal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            KpiMetricTile(
                                title = "Total Reps",
                                value = "$repsCount",
                                subtitle = scopeTag,
                                icon = Icons.Filled.Repeat,
                                accentColor = SkyCyan,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricTile(
                                title = "Weight Lifted",
                                value = formatVolume(volumeKg),
                                subtitle = "Total volume",
                                icon = Icons.Filled.Scale,
                                accentColor = AmberGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                }
            }

            // Weekly Workout Summary
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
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
                            Column {
                                Text(
                                    text = "Weekly Workout Summary",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${summary.weeklyActiveDays}/7 active days • ${summary.weeklyTotalSets} sets • ${formatVolume(summary.weeklyTotalVolumeKg)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        WeeklyVolumeBarChart(
                            days = summary.weeklyDays,
                            todayKey = summary.todayKey
                        )
                    }
                }
            }

            // Today's Workout Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Workout",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val (addExInteraction, addExScale) = rememberPressScale()
                    OutlinedButton(
                        onClick = onNavigateToWorkout,
                        interactionSource = addExInteraction,
                        modifier = addExScale.minimumInteractiveComponentSize()
                    ) {
                        Text("+ Add Exercise")
                    }
                }
            }

            if (summary.todayEntries.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.FitnessCenter,
                        title = "No exercises logged today",
                        subtitle = "Record each set's exact weight (kg) and reps to build your daily training log.",
                        actionLabel = "Start Today's Workout",
                        onAction = onNavigateToWorkout
                    )
                }
            } else {
                items(summary.todayEntries, key = { it.id }) { entry ->
                    WorkoutEntrySetCard(
                        entry = entry,
                        onEdit = { onEditEntry(entry) },
                        onDelete = { onDeleteEntry(entry.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            // Recent Workout History
            item {
                Text(
                    text = "Recent Workout History",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (summary.recentHistory.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.CalendarToday,
                        title = "No workout history yet",
                        subtitle = "Your completed workout days, muscle groups, and set tables will appear here."
                    )
                }
            } else {
                items(summary.recentHistory, key = { it.dateKey }) { daySummary ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                            .clickable { onNavigateToHistoryDate(daySummary.dateKey) }
                            .testTag("recent_day_${daySummary.dateKey}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${daySummary.dayOfWeek} • ${DateUtils.formatFullDate(daySummary.dateKey)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = daySummary.muscleGroups.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatVolume(daySummary.totalVolumeKg),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${daySummary.entries.size} ex • ${daySummary.totalSets} sets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
