package com.example

import com.example.domain.AnalyticsEngine
import com.example.domain.GrowthPotentialLevel
import com.example.model.BodyMeasurement
import com.example.model.MuscleGroup
import com.example.model.WorkoutEntry
import com.example.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsEngineTest {

    @Test
    fun `per-set weights and reps compute exact workout volume and dashboard totals`() {
        val benchSets = listOf(
            WorkoutSet(1, 20.0, 12), // 240
            WorkoutSet(2, 25.0, 10), // 250
            WorkoutSet(3, 30.0, 8),  // 240
            WorkoutSet(4, 35.0, 6)   // 210
        )
        val entry = WorkoutEntry(
            id = "e1",
            userId = "u1",
            dateKey = "2026-11-24",
            dayOfWeek = "Tuesday",
            muscleGroup = "Chest",
            exerciseName = "Bench Press",
            sets = benchSets
        )
        assertEquals(940.0, entry.totalVolumeKg, 0.01)
        assertEquals(36, entry.totalReps)
        assertEquals(35.0, entry.maxWeightKg, 0.01)

        val summary = AnalyticsEngine.buildDashboardSummary(listOf(entry), todayKey = "2026-11-24")
        assertEquals(1, summary.todayExercisesCount)
        assertEquals(4, summary.todaySetsCount)
        assertEquals(36, summary.todayRepsCount)
        assertEquals(940.0, summary.todayVolumeKg, 0.01)
    }

    @Test
    fun `exercise progress computes personal best and progression deltas`() {
        val e1 = WorkoutEntry(
            id = "1",
            dateKey = "2026-11-01",
            dayOfWeek = "Sunday",
            muscleGroup = "Chest",
            exerciseName = "Bench Press",
            sets = listOf(WorkoutSet(1, 40.0, 10), WorkoutSet(2, 45.0, 8))
        )
        val e2 = WorkoutEntry(
            id = "2",
            dateKey = "2026-11-15",
            dayOfWeek = "Sunday",
            muscleGroup = "Chest",
            exerciseName = "Bench Press",
            sets = listOf(WorkoutSet(1, 45.0, 10), WorkoutSet(2, 52.5, 8))
        )
        val progress = AnalyticsEngine.buildExerciseProgress(listOf(e1, e2), "Bench Press")
        assertNotNull(progress)
        assertEquals(52.5, progress!!.personalBestWeightKg, 0.01)
        assertEquals(7.5, progress.weightChangeKg, 0.01)
        assertEquals(2, progress.sessionCount)
    }

    @Test
    fun `muscle growth report covers all 11 muscle groups and measurement deltas`() {
        val entries = listOf(
            WorkoutEntry(
                id = "1",
                dateKey = "2026-11-03",
                dayOfWeek = "Tuesday",
                muscleGroup = "Chest",
                exerciseName = "Bench Press",
                sets = List(4) { WorkoutSet(it + 1, 40.0, 10) }
            ),
            WorkoutEntry(
                id = "2",
                dateKey = "2026-11-10",
                dayOfWeek = "Tuesday",
                muscleGroup = "Chest",
                exerciseName = "Bench Press",
                sets = List(5) { WorkoutSet(it + 1, 45.0, 10) }
            ),
            WorkoutEntry(
                id = "3",
                dateKey = "2026-11-17",
                dayOfWeek = "Tuesday",
                muscleGroup = "Chest",
                exerciseName = "Bench Press",
                sets = List(5) { WorkoutSet(it + 1, 50.0, 10) }
            )
        )
        val measurements = listOf(
            BodyMeasurement(id = "m1", dateKey = "2026-11-01", bodyWeightKg = 74.0, chestCm = 100.0, bicepsCm = 36.0),
            BodyMeasurement(id = "m2", dateKey = "2026-11-24", bodyWeightKg = 75.5, chestCm = 101.5, bicepsCm = 36.8)
        )

        val report = AnalyticsEngine.buildMuscleGrowthReport(entries, measurements, todayKey = "2026-11-24")
        assertEquals(MuscleGroup.entries.size, report.muscleAnalytics.size)
        val chest = report.muscleAnalytics.first { it.muscleGroup == MuscleGroup.CHEST }
        assertTrue(chest.isVolumeIncreasing)
        assertTrue(chest.isStrengthImproving)
        assertTrue(
            chest.growthPotential == GrowthPotentialLevel.EXCELLENT ||
                chest.growthPotential == GrowthPotentialLevel.GOOD
        )
        val weightDelta = report.measurementDeltas.first { it.label == "Body Weight" }
        assertEquals(1.5, weightDelta.delta!!, 0.01)
    }
}
