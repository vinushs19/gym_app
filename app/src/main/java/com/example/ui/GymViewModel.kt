package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GymRepository
import com.example.domain.AnalyticsEngine
import com.example.domain.DashboardSummary
import com.example.domain.DateUtils
import com.example.domain.DayWorkoutSummary
import com.example.domain.ExerciseProgressReport
import com.example.domain.MuscleGrowthReport
import com.example.model.BodyMeasurement
import com.example.model.MuscleGroup
import com.example.model.UiState
import com.example.model.WorkoutEntry
import com.example.model.WorkoutSet
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SetDraft(
    val id: Long,
    val weightText: String,
    val repsText: String
)

data class WorkoutEditorState(
    val editingEntryId: String? = null,
    val dateKey: String = DateUtils.todayKey(),
    val muscleGroup: MuscleGroup = MuscleGroup.CHEST,
    val exerciseName: String = "",
    val sets: List<SetDraft> = listOf(
        SetDraft(id = 1L, weightText = "20", repsText = "12"),
        SetDraft(id = 2L, weightText = "25", repsText = "10")
    ),
    val notes: String = "",
    val nextSetId: Long = 3L,
    val isSaving: Boolean = false
)

class GymViewModel(
    private val repository: GymRepository,
    private val currentUserId: String
) : ViewModel() {

    val workoutEntriesState: StateFlow<UiState<List<WorkoutEntry>>> =
        repository.observeWorkoutEntries(currentUserId)
            .map<List<WorkoutEntry>, UiState<List<WorkoutEntry>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing workouts", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load workouts"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val measurementsState: StateFlow<UiState<List<BodyMeasurement>>> =
        repository.observeBodyMeasurements(currentUserId)
            .map<List<BodyMeasurement>, UiState<List<BodyMeasurement>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing body measurements", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load body measurements"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val dashboardSummary: StateFlow<DashboardSummary> = workoutEntriesState
        .map { state ->
            val list = (state as? UiState.Success)?.data.orEmpty()
            AnalyticsEngine.buildDashboardSummary(list)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AnalyticsEngine.buildDashboardSummary(emptyList())
        )

    val daySummaries: StateFlow<List<DayWorkoutSummary>> = workoutEntriesState
        .map { state ->
            val list = (state as? UiState.Success)?.data.orEmpty()
            AnalyticsEngine.buildDaySummaries(list)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val growthReport: StateFlow<MuscleGrowthReport> = combine(
        workoutEntriesState,
        measurementsState
    ) { wState, mState ->
        val entries = (wState as? UiState.Success)?.data.orEmpty()
        val measurements = (mState as? UiState.Success)?.data.orEmpty()
        AnalyticsEngine.buildMuscleGrowthReport(entries, measurements)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = AnalyticsEngine.buildMuscleGrowthReport(emptyList(), emptyList())
    )

    private val _editorState = MutableStateFlow(WorkoutEditorState())
    val editorState: StateFlow<WorkoutEditorState> = _editorState.asStateFlow()

    private val _selectedHistoryDate = MutableStateFlow(DateUtils.todayKey())
    val selectedHistoryDate: StateFlow<String> = _selectedHistoryDate.asStateFlow()

    private val _selectedProgressExercise = MutableStateFlow<String?>(null)
    val selectedProgressExercise: StateFlow<String?> = _selectedProgressExercise.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val availableExercises: StateFlow<List<String>> = workoutEntriesState
        .map { state ->
            val list = (state as? UiState.Success)?.data.orEmpty()
            list.map { it.exerciseName.trim() }
                .filter { it.isNotEmpty() }
                .distinctBy { it.lowercase() }
                .sorted()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val selectedExerciseProgress: StateFlow<ExerciseProgressReport?> = combine(
        workoutEntriesState,
        selectedProgressExercise,
        availableExercises
    ) { wState, chosen, allExercises ->
        val entries = (wState as? UiState.Success)?.data.orEmpty()
        val target = chosen?.takeIf { c -> allExercises.any { it.equals(c, ignoreCase = true) } }
            ?: allExercises.firstOrNull()
        if (target == null) null
        else AnalyticsEngine.buildExerciseProgress(entries, target)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = null
    )

    fun selectHistoryDate(dateKey: String) {
        _selectedHistoryDate.value = dateKey
    }

    fun selectProgressExercise(name: String) {
        _selectedProgressExercise.value = name
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun updateEditorDate(dateKey: String) {
        _editorState.update { it.copy(dateKey = dateKey) }
    }

    fun updateEditorMuscle(muscle: MuscleGroup) {
        _editorState.update { state ->
            val updatedExercise = if (state.editingEntryId == null && state.exerciseName.isBlank()) {
                ""
            } else state.exerciseName
            state.copy(muscleGroup = muscle, exerciseName = updatedExercise)
        }
    }

    fun updateEditorExercise(name: String) {
        _editorState.update { it.copy(exerciseName = name) }
    }

    fun updateEditorNotes(notes: String) {
        _editorState.update { it.copy(notes = notes) }
    }

    fun addSetRow() {
        _editorState.update { state ->
            if (state.sets.size >= 30) return@update state
            val last = state.sets.lastOrNull()
            val newSet = SetDraft(
                id = state.nextSetId,
                weightText = last?.weightText ?: "20",
                repsText = last?.repsText ?: "10"
            )
            state.copy(
                sets = state.sets + newSet,
                nextSetId = state.nextSetId + 1L
            )
        }
    }

    fun removeSetRow(setId: Long) {
        _editorState.update { state ->
            if (state.sets.size <= 1) return@update state
            state.copy(sets = state.sets.filterNot { it.id == setId })
        }
    }

    fun updateSetWeight(setId: Long, value: String) {
        _editorState.update { state ->
            state.copy(
                sets = state.sets.map { s ->
                    if (s.id == setId) s.copy(weightText = value) else s
                }
            )
        }
    }

    fun updateSetReps(setId: Long, value: String) {
        _editorState.update { state ->
            state.copy(
                sets = state.sets.map { s ->
                    if (s.id == setId) s.copy(repsText = value) else s
                }
            )
        }
    }

    fun startEditingEntry(entry: WorkoutEntry) {
        val group = MuscleGroup.fromLabel(entry.muscleGroup) ?: MuscleGroup.CHEST
        val drafts = entry.sets.mapIndexed { idx, s ->
            val weightStr = if (s.weightKg % 1.0 == 0.0) {
                s.weightKg.toInt().toString()
            } else {
                s.weightKg.toString()
            }
            SetDraft(
                id = (idx + 1).toLong(),
                weightText = weightStr,
                repsText = s.reps.toString()
            )
        }.ifEmpty { listOf(SetDraft(1L, "20", "10")) }

        _editorState.value = WorkoutEditorState(
            editingEntryId = entry.id,
            dateKey = entry.dateKey,
            muscleGroup = group,
            exerciseName = entry.exerciseName,
            sets = drafts,
            notes = entry.notes.orEmpty(),
            nextSetId = (drafts.size + 1).toLong(),
            isSaving = false
        )
    }

    fun cancelEditing() {
        _editorState.update { current ->
            WorkoutEditorState(
                dateKey = current.dateKey,
                muscleGroup = current.muscleGroup
            )
        }
    }

    fun saveCurrentWorkoutEntry() {
        val current = _editorState.value
        val exercise = current.exerciseName.trim()
        if (exercise.isEmpty()) {
            _feedbackMessage.value = "Please enter or select an exercise name."
            return
        }

        val parsedSets = mutableListOf<WorkoutSet>()
        for ((index, draft) in current.sets.withIndex()) {
            val weight = draft.weightText.trim().toDoubleOrNull()
            val reps = draft.repsText.trim().toIntOrNull()
            if (weight == null || weight < 0.0 || weight > 1000.0) {
                _feedbackMessage.value = "Set ${index + 1}: enter a valid weight (0–1000 kg)."
                return
            }
            if (reps == null || reps < 1 || reps > 500) {
                _feedbackMessage.value = "Set ${index + 1}: enter valid reps (1–500)."
                return
            }
            parsedSets.add(WorkoutSet(setNumber = index + 1, weightKg = weight, reps = reps))
        }

        _editorState.update { it.copy(isSaving = true) }
        val dayOfWeek = DateUtils.dayOfWeekFromKey(current.dateKey)

        viewModelScope.launch {
            val result = repository.saveWorkoutEntry(
                userId = currentUserId,
                entryId = current.editingEntryId,
                dateKey = current.dateKey,
                dayOfWeek = dayOfWeek,
                muscleGroup = current.muscleGroup.label,
                exerciseName = exercise,
                sets = parsedSets,
                notes = current.notes
            )
            result.onSuccess {
                _selectedHistoryDate.value = current.dateKey
                _selectedProgressExercise.value = exercise
                val wasEditing = current.editingEntryId != null
                _editorState.value = WorkoutEditorState(
                    dateKey = current.dateKey,
                    muscleGroup = current.muscleGroup
                )
                _feedbackMessage.value = if (wasEditing) {
                    "Updated $exercise (${parsedSets.size} sets)"
                } else {
                    "Saved $exercise (${parsedSets.size} sets)"
                }
            }.onFailure { err ->
                _editorState.update { it.copy(isSaving = false) }
                _feedbackMessage.value = err.localizedMessage ?: "Failed to save workout"
            }
        }
    }

    fun deleteWorkoutEntry(entryId: String) {
        viewModelScope.launch {
            val result = repository.deleteWorkoutEntry(currentUserId, entryId)
            result.onSuccess {
                if (_editorState.value.editingEntryId == entryId) {
                    cancelEditing()
                }
                _feedbackMessage.value = "Workout exercise deleted"
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Failed to delete workout"
            }
        }
    }

    fun saveBodyMeasurement(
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
    ) {
        viewModelScope.launch {
            val result = repository.saveBodyMeasurement(
                userId = currentUserId,
                measurementId = measurementId,
                dateKey = dateKey,
                bodyWeightKg = bodyWeightKg,
                chestCm = chestCm,
                waistCm = waistCm,
                bicepsCm = bicepsCm,
                forearmCm = forearmCm,
                shoulderCm = shoulderCm,
                thighCm = thighCm,
                calfCm = calfCm,
                notes = notes
            )
            result.onSuccess {
                _feedbackMessage.value = if (measurementId == null) {
                    "Body measurement saved"
                } else {
                    "Body measurement updated"
                }
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Failed to save measurement"
            }
        }
    }

    fun deleteBodyMeasurement(measurementId: String) {
        viewModelScope.launch {
            val result = repository.deleteBodyMeasurement(currentUserId, measurementId)
            result.onSuccess {
                _feedbackMessage.value = "Measurement deleted"
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Failed to delete measurement"
            }
        }
    }

    private companion object {
        const val TAG = "GymViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
