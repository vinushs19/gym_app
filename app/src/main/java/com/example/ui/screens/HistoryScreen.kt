package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.DateUtils
import com.example.domain.DayWorkoutSummary
import com.example.model.MuscleGroup
import com.example.model.WorkoutEntry
import com.example.ui.components.DateSelectorDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.WorkoutEntrySetCard
import com.example.ui.components.formatVolume
import com.example.ui.components.rememberPressScale

@Composable
fun HistoryScreen(
    selectedDateKey: String,
    daySummaries: List<DayWorkoutSummary>,
    allEntries: List<WorkoutEntry>,
    onSelectDate: (String) -> Unit,
    onEditEntry: (WorkoutEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onNavigateToWorkout: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var muscleFilter by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    if (showDatePicker) {
        DateSelectorDialog(
            initialDateKey = selectedDateKey,
            onDateSelected = onSelectDate,
            onDismiss = { showDatePicker = false }
        )
    }

    val entriesForSelectedDate = remember(allEntries, selectedDateKey, muscleFilter, searchQuery) {
        allEntries.filter { entry ->
            entry.dateKey == selectedDateKey &&
                (muscleFilter == null || entry.muscleGroup.equals(muscleFilter, ignoreCase = true)) &&
                (searchQuery.isBlank() || entry.exerciseName.contains(searchQuery.trim(), ignoreCase = true))
        }
    }
    val groupedSelected = remember(entriesForSelectedDate) {
        entriesForSelectedDate.groupBy { it.muscleGroup }
    }

    val filteredDaySummaries = remember(daySummaries, muscleFilter, searchQuery) {
        daySummaries.filter { day ->
            (muscleFilter == null || day.muscleGroups.any { it.equals(muscleFilter, ignoreCase = true) }) &&
                (searchQuery.isBlank() || day.entries.any { it.exerciseName.contains(searchQuery.trim(), ignoreCase = true) })
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Date & Muscle Logs",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Workout History",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    val (pickInteraction, pickScale) = rememberPressScale()
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        interactionSource = pickInteraction,
                        modifier = pickScale
                            .minimumInteractiveComponentSize()
                            .testTag("history_date_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Pick date",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick Date")
                    }
                }
            }

            // Quick date chips from logged sessions
            if (daySummaries.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        daySummaries.take(12).forEach { summary ->
                            FilterChip(
                                selected = summary.dateKey == selectedDateKey,
                                onClick = { onSelectDate(summary.dateKey) },
                                label = {
                                    Text("${DateUtils.formatShortDate(summary.dateKey)} (${summary.dayOfWeek.take(3)})")
                                },
                                modifier = Modifier.testTag("history_date_chip_${summary.dateKey}")
                            )
                        }
                    }
                }
            }

            // Search & Muscle Group Filter
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        label = { Text("Search exercise") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = muscleFilter == null,
                            onClick = { muscleFilter = null },
                            label = { Text("All Muscles") }
                        )
                        MuscleGroup.entries.forEach { group ->
                            FilterChip(
                                selected = muscleFilter == group.label,
                                onClick = {
                                    muscleFilter = if (muscleFilter == group.label) null else group.label
                                },
                                label = { Text(group.label) }
                            )
                        }
                    }
                }
            }

            // Selected Date Summary Header
            item {
                val totalSets = entriesForSelectedDate.sumOf { it.totalSets }
                val totalReps = entriesForSelectedDate.sumOf { it.totalReps }
                val totalVol = entriesForSelectedDate.sumOf { it.totalVolumeKg }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), MaterialTheme.shapes.medium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${DateUtils.dayOfWeekFromKey(selectedDateKey)} • ${DateUtils.formatFullDate(selectedDateKey)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (entriesForSelectedDate.isEmpty()) {
                            Text(
                                text = "No workouts recorded for this date" +
                                    (muscleFilter?.let { " ($it)" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "Muscles: ${groupedSelected.keys.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${entriesForSelectedDate.size} exercises • $totalSets sets • $totalReps reps • ${formatVolume(totalVol)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (entriesForSelectedDate.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.History,
                        title = "Nothing logged on ${DateUtils.formatShortDate(selectedDateKey)}",
                        subtitle = "Select another highlighted date chip or tap below to log a workout.",
                        actionLabel = "Log Workout",
                        onAction = onNavigateToWorkout
                    )
                }
            } else {
                groupedSelected.forEach { (muscle, entries) ->
                    item(key = "selected_muscle_$muscle") {
                        Text(
                            text = muscle.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    items(entries, key = { it.id }) { entry ->
                        WorkoutEntrySetCard(
                            entry = entry,
                            onEdit = { onEditEntry(entry) },
                            onDelete = { onDeleteEntry(entry.id) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }

            // All Past Workout Dates Directory
            if (filteredDaySummaries.isNotEmpty()) {
                item {
                    Text(
                        text = "All Workout Days (${filteredDaySummaries.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(filteredDaySummaries, key = { "all_${it.dateKey}" }) { day ->
                    val isSelected = day.dateKey == selectedDateKey
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        animationSpec = tween(220),
                        label = "history_day_border"
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .border(
                                width = 1.dp,
                                color = borderColor,
                                shape = MaterialTheme.shapes.medium
                            )
                            .clickable { onSelectDate(day.dateKey) },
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
                                    text = "${day.dayOfWeek} • ${DateUtils.formatFullDate(day.dateKey)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = day.muscleGroups.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatVolume(day.totalVolumeKg),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${day.entries.size} ex • ${day.totalSets} sets • ${day.totalReps} reps",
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
