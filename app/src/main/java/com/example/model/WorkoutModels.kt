package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

enum class MuscleGroup(
    val label: String,
    val shortLabel: String,
    val presetExercises: List<String>
) {
    CHEST(
        "Chest",
        "Chest",
        listOf("Bench Press", "Incline Dumbbell Press", "Chest Fly", "Cable Crossover", "Dips")
    ),
    BACK(
        "Back",
        "Back",
        listOf("Lat Pulldown", "Barbell Row", "Pull-Ups", "Seated Cable Row", "Deadlift")
    ),
    SHOULDERS(
        "Shoulders",
        "Shoulders",
        listOf("Overhead Press", "Lateral Raise", "Dumbbell Shoulder Press", "Face Pull", "Rear Delt Fly")
    ),
    BICEPS(
        "Biceps",
        "Biceps",
        listOf("Barbell Curl", "Dumbbell Hammer Curl", "Preacher Curl", "Incline Dumbbell Curl", "Cable Curl")
    ),
    TRICEPS(
        "Triceps",
        "Triceps",
        listOf("Tricep Pushdown", "Skull Crushers", "Overhead Tricep Extension", "Close-Grip Bench Press")
    ),
    FOREARMS(
        "Forearms",
        "Forearms",
        listOf("Wrist Curl", "Reverse Barbell Curl", "Farmer's Carry", "Reverse Wrist Curl")
    ),
    QUADRICEPS(
        "Quadriceps",
        "Quads",
        listOf("Squat", "Leg Press", "Leg Extension", "Bulgarian Split Squat", "Hack Squat")
    ),
    HAMSTRINGS(
        "Hamstrings",
        "Hams",
        listOf("Romanian Deadlift", "Seated Leg Curl", "Lying Leg Curl", "Stiff-Legged Deadlift")
    ),
    GLUTES(
        "Glutes",
        "Glutes",
        listOf("Hip Thrust", "Glute Bridge", "Cable Kickback", "Walking Lunge")
    ),
    CALVES(
        "Calves",
        "Calves",
        listOf("Standing Calf Raise", "Seated Calf Raise", "Leg Press Calf Raise")
    ),
    ABS(
        "Abs",
        "Abs",
        listOf("Hanging Leg Raise", "Cable Crunch", "Weighted Plank", "Ab Wheel Rollout")
    );

    companion object {
        fun fromLabel(raw: String): MuscleGroup? =
            entries.firstOrNull { it.label.equals(raw.trim(), ignoreCase = true) }
    }
}

@Keep
@IgnoreExtraProperties
data class WorkoutSet(
    val setNumber: Int = 1,
    val weightKg: Double = 0.0,
    val reps: Int = 0
) {
    val volume: Double get() = weightKg * reps

    fun toMap(): Map<String, Any> = mapOf(
        "setNumber" to setNumber,
        "weightKg" to weightKg,
        "reps" to reps
    )
}

@Keep
@IgnoreExtraProperties
data class WorkoutEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val dayOfWeek: String = "",
    val muscleGroup: String = "",
    val exerciseName: String = "",
    val sets: List<WorkoutSet> = emptyList(),
    val notes: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val totalSets: Int get() = sets.size
    val totalReps: Int get() = sets.sumOf { it.reps }
    val totalVolumeKg: Double get() = sets.sumOf { it.weightKg * it.reps }
    val maxWeightKg: Double get() = sets.maxOfOrNull { it.weightKg } ?: 0.0
    val averageWeightKg: Double
        get() = if (sets.isEmpty()) 0.0 else sets.sumOf { it.weightKg } / sets.size
}

@Keep
@IgnoreExtraProperties
data class BodyMeasurement(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val bodyWeightKg: Double = 0.0,
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val bicepsCm: Double? = null,
    val forearmCm: Double? = null,
    val shoulderCm: Double? = null,
    val thighCm: Double? = null,
    val calfCm: Double? = null,
    val notes: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
