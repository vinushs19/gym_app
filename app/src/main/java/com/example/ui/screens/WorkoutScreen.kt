package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.DateUtils
import com.example.model.MuscleGroup
import com.example.model.WorkoutEntry
import com.example.ui.WorkoutEditorState
import com.example.ui.components.DateSelectorDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.WorkoutEntrySetCard
import com.example.ui.components.formatVolume
import com.example.ui.components.rememberPressScale
import kotlin.math.roundToInt

@Composable
fun WorkoutScreen(
    editor: WorkoutEditorState,
    allEntries: List<WorkoutEntry>,
    onDateChange: (String) -> Unit,
    onMuscleChange: (MuscleGroup) -> Unit,
    onExerciseChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Long) -> Unit,
    onWeightChange: (Long, String) -> Unit,
    onRepsChange: (Long, String) -> Unit,
    onSave: () -> Unit,
    onCancelEdit: () -> Unit,
    onEditEntry: (WorkoutEntry) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedDateEntries = remember(allEntries, editor.dateKey) {
        allEntries.filter { it.dateKey == editor.dateKey }
    }
    val groupedByMuscle = remember(selectedDateEntries) {
        selectedDateEntries.groupBy { it.muscleGroup }
    }

    if (showDatePicker) {
        DateSelectorDialog(
            initialDateKey = editor.dateKey,
            onDateSelected = onDateChange,
            onDismiss = { showDatePicker = false }
        )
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (editor.editingEntryId != null) "Editing Saved Exercise" else "Quick Workout Entry",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${DateUtils.dayOfWeekFromKey(editor.dateKey)} • ${DateUtils.formatFullDate(editor.dateKey)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("workout_date_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Select workout date",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Date")
                    }
                }
            }

            // Main Workout Entry Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 1. Muscle Group Selector
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "1. Target Muscle Group",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MuscleGroup.entries.forEach { group ->
                                    val loggedCount = selectedDateEntries.count {
                                        it.muscleGroup.equals(group.label, ignoreCase = true)
                                    }
                                    val selected = editor.muscleGroup == group
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onMuscleChange(group) },
                                        label = {
                                            Text(
                                                text = if (loggedCount > 0) "${group.label} ($loggedCount)" else group.label
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("muscle_chip_${group.label.lowercase()}")
                                    )
                                }
                            }
                        }

                        // 2. Exercise Name + Presets
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "2. Exercise",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = editor.exerciseName,
                                onValueChange = onExerciseChange,
                                label = { Text("Exercise name (e.g., Bench Press)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("exercise_name_input")
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                editor.muscleGroup.presetExercises.forEach { preset ->
                                    SuggestionChip(
                                        onClick = { onExerciseChange(preset) },
                                        label = { Text(preset) }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // 3. Individual Set Table (Weight kg & Reps per Set)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "3. Individual Sets",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Enter weight (kg) and reps separately for each set",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val (addSetInteraction, addSetScale) = rememberPressScale()
                                OutlinedButton(
                                    onClick = onAddSet,
                                    interactionSource = addSetInteraction,
                                    modifier = addSetScale
                                        .fillMaxWidth()
                                        .testTag("add_set_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add Set")
                                }
                            }

                            // Table Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SET",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(50.dp)
                                )
                                Text(
                                    text = "WEIGHT (KG)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "REPS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(0.85f)
                                )
                                Spacer(modifier = Modifier.width(44.dp))
                            }

                            editor.sets.forEachIndexed { idx, setDraft ->
                                val w = setDraft.weightText.toDoubleOrNull() ?: 0.0
                                val r = setDraft.repsText.toIntOrNull() ?: 0
                                val vol = w * r

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.width(50.dp)) {
                                        Text(
                                            text = "Set ${idx + 1}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${vol.roundToInt()}kg",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    OutlinedTextField(
                                        value = setDraft.weightText,
                                        onValueChange = { onWeightChange(setDraft.id, it) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        placeholder = { Text("kg") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("set_${idx + 1}_weight_input")
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    OutlinedTextField(
                                        value = setDraft.repsText,
                                        onValueChange = { onRepsChange(setDraft.id, it) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        placeholder = { Text("reps") },
                                        modifier = Modifier
                                            .weight(0.85f)
                                            .testTag("set_${idx + 1}_reps_input")
                                    )

                                    IconButton(
                                        onClick = { onRemoveSet(setDraft.id) },
                                        enabled = editor.sets.size > 1,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("remove_set_${idx + 1}_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remove set ${idx + 1}",
                                            tint = if (editor.sets.size > 1) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                            }
                                        )
                                    }
                                }
                            }

                            // Live Summary Strip
                            val draftVolume = editor.sets.sumOf {
                                (it.weightText.toDoubleOrNull() ?: 0.0) * (it.repsText.toIntOrNull() ?: 0)
                            }
                            val draftReps = editor.sets.sumOf { it.repsText.toIntOrNull() ?: 0 }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${editor.sets.size} Sets • $draftReps Reps",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Session Vol: ${formatVolume(draftVolume)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Notes
                        OutlinedTextField(
                            value = editor.notes,
                            onValueChange = onNotesChange,
                            label = { Text("Optional notes (form cues, RPE, rest)") },
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("workout_notes_input")
                        )

                        // Save / Cancel Actions
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnimatedVisibility(
                                visible = editor.editingEntryId != null,
                                enter = expandHorizontally(tween(220)) + fadeIn(tween(220)),
                                exit = shrinkHorizontally(tween(180)) + fadeOut(tween(160)),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                val (cancelInteraction, cancelScale) = rememberPressScale()
                                OutlinedButton(
                                    onClick = onCancelEdit,
                                    interactionSource = cancelInteraction,
                                    modifier = cancelScale
                                        .height(50.dp)
                                        .testTag("cancel_edit_button")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Cancel")
                                }
                            }
                            val (saveInteraction, saveScale) = rememberPressScale()
                            Button(
                                onClick = onSave,
                                enabled = !editor.isSaving,
                                interactionSource = saveInteraction,
                                modifier = saveScale
                                    .weight(1.4f)
                                    .height(50.dp)
                                    .testTag("save_exercise_button")
                            ) {
                                AnimatedContent(
                                    targetState = editor.isSaving,
                                    transitionSpec = {
                                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                                    },
                                    label = "save_workout_button_content"
                                ) { isSaving ->
                                    if (isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Check, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (editor.editingEntryId != null) "Update Exercise" else "Save Exercise",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Logged Exercises for Selected Day grouped by Muscle Group
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Logged on ${DateUtils.formatShortDate(editor.dateKey)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${selectedDateEntries.size} exercises across ${groupedByMuscle.size} muscle groups",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (editor.dateKey != DateUtils.todayKey()) {
                        TextButton(onClick = { onDateChange(DateUtils.todayKey()) }) {
                            Text("Jump to Today")
                        }
                    }
                }
            }

            if (selectedDateEntries.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.FitnessCenter,
                        title = "No exercises saved for ${DateUtils.formatShortDate(editor.dateKey)}",
                        subtitle = "Fill in your muscle group, exercise, and per-set weights/reps above, then tap Save Exercise."
                    )
                }
            } else {
                groupedByMuscle.forEach { (muscle, entries) ->
                    item(key = "header_$muscle") {
                        Text(
                            text = muscle.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 4.dp)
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

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}
