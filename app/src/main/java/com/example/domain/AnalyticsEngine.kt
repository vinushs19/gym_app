package com.example.domain

import com.example.model.BodyMeasurement
import com.example.model.MuscleGroup
import com.example.model.WorkoutEntry
import kotlin.math.roundToInt

data class DayWorkoutSummary(
    val dateKey: String,
    val dayOfWeek: String,
    val muscleGroups: List<String>,
    val entries: List<WorkoutEntry>,
    val totalSets: Int,
    val totalReps: Int,
    val totalVolumeKg: Double
)

data class WeekDayBar(
    val dateKey: String,
    val shortDay: String,
    val totalVolumeKg: Double,
    val totalSets: Int,
    val muscleGroups: List<String>
)

data class DashboardSummary(
    val todayKey: String,
    val todayEntries: List<WorkoutEntry>,
    val todayExercisesCount: Int,
    val todaySetsCount: Int,
    val todayRepsCount: Int,
    val todayVolumeKg: Double,
    val allTimeExercisesCount: Int,
    val allTimeSetsCount: Int,
    val allTimeRepsCount: Int,
    val allTimeVolumeKg: Double,
    val weeklyDays: List<WeekDayBar>,
    val weeklyActiveDays: Int,
    val weeklyTotalVolumeKg: Double,
    val weeklyTotalSets: Int,
    val recentHistory: List<DayWorkoutSummary>
)

data class ChartPoint(
    val label: String,
    val value: Double,
    val secondaryValue: Double? = null
)

data class ExerciseProgressReport(
    val exerciseName: String,
    val muscleGroup: String,
    val sessionCount: Int,
    val personalBestWeightKg: Double,
    val estimatedOneRepMaxKg: Double,
    val bestVolumeSetKg: Double,
    val totalVolumeKg: Double,
    val weightChangeKg: Double,
    val repChange: Int,
    val weightProgression: List<ChartPoint>,
    val repProgression: List<ChartPoint>,
    val weeklyVolume: List<ChartPoint>,
    val monthlyVolume: List<ChartPoint>,
    val sessionHistory: List<WorkoutEntry>
)

enum class GrowthPotentialLevel(val label: String) {
    EXCELLENT("Excellent progress"),
    GOOD("Good progress"),
    MODERATE("Moderate progress"),
    NEEDS_IMPROVEMENT("Needs improvement"),
    INSUFFICIENT_DATA("Needs more sessions")
}

data class MuscleGroupAnalytics(
    val muscleGroup: MuscleGroup,
    val totalWorkouts: Int,
    val totalSets: Int,
    val totalReps: Int,
    val totalVolumeKg: Double,
    val weightProgressionPercent: Double?,
    val weeklyProgressPercent: Double?,
    val monthlyProgressPercent: Double?,
    val sessionsPerWeek: Double,
    val isVolumeIncreasing: Boolean,
    val isStrengthImproving: Boolean,
    val isConsistent: Boolean,
    val isFrequencySufficient: Boolean,
    val growthPotential: GrowthPotentialLevel,
    val statusNote: String,
    val weeklyVolumeChart: List<ChartPoint>,
    val monthlyStrengthChart: List<ChartPoint>,
    val developmentTrendChart: List<ChartPoint>,
    val exerciseHistory: List<WorkoutEntry>
)

data class MeasurementDelta(
    val label: String,
    val unit: String,
    val currentValue: Double?,
    val previousValue: Double?,
    val delta: Double?,
    val overallDelta: Double?
)

data class ForecastOutlook(
    val horizonLabel: String,
    val outlookTitle: String,
    val summary: String,
    val focusAreas: List<String>
)

data class FinalGrowthReport(
    val overallPerformance: String,
    val strongestMuscleGroup: String,
    val attentionMuscleGroups: List<String>,
    val topStrengthExercises: List<String>,
    val trainingConsistency: String,
    val bodyMeasurementChanges: String,
    val recommendations: List<String>
)

data class MuscleGrowthReport(
    val muscleAnalytics: List<MuscleGroupAnalytics>,
    val distributionChart: List<ChartPoint>,
    val measurementDeltas: List<MeasurementDelta>,
    val bodyWeightTrend: List<ChartPoint>,
    val forecasts: List<ForecastOutlook>,
    val finalReport: FinalGrowthReport,
    val activeWeeksCount: Int,
    val avgSessionsPerWeek: Double
)

object AnalyticsEngine {

    fun buildDashboardSummary(
        entries: List<WorkoutEntry>,
        todayKey: String = DateUtils.todayKey()
    ): DashboardSummary {
        val todayEntries = entries.filter { it.dateKey == todayKey }
        val weekKeys = DateUtils.currentWeekDateKeys(todayKey)
        val byDate = entries.groupBy { it.dateKey }

        val weeklyBars = weekKeys.map { (dateKey, shortDay) ->
            val dayList = byDate[dateKey].orEmpty()
            WeekDayBar(
                dateKey = dateKey,
                shortDay = shortDay,
                totalVolumeKg = dayList.sumOf { it.totalVolumeKg },
                totalSets = dayList.sumOf { it.totalSets },
                muscleGroups = dayList.map { it.muscleGroup }.distinct()
            )
        }

        val recentHistory = byDate.entries
            .sortedByDescending { it.key }
            .take(7)
            .map { (dateKey, dayEntries) ->
                DayWorkoutSummary(
                    dateKey = dateKey,
                    dayOfWeek = dayEntries.firstOrNull()?.dayOfWeek
                        ?: DateUtils.dayOfWeekFromKey(dateKey),
                    muscleGroups = dayEntries.map { it.muscleGroup }.distinct(),
                    entries = dayEntries,
                    totalSets = dayEntries.sumOf { it.totalSets },
                    totalReps = dayEntries.sumOf { it.totalReps },
                    totalVolumeKg = dayEntries.sumOf { it.totalVolumeKg }
                )
            }

        return DashboardSummary(
            todayKey = todayKey,
            todayEntries = todayEntries,
            todayExercisesCount = todayEntries.size,
            todaySetsCount = todayEntries.sumOf { it.totalSets },
            todayRepsCount = todayEntries.sumOf { it.totalReps },
            todayVolumeKg = todayEntries.sumOf { it.totalVolumeKg },
            allTimeExercisesCount = entries.size,
            allTimeSetsCount = entries.sumOf { it.totalSets },
            allTimeRepsCount = entries.sumOf { it.totalReps },
            allTimeVolumeKg = entries.sumOf { it.totalVolumeKg },
            weeklyDays = weeklyBars,
            weeklyActiveDays = weeklyBars.count { it.totalSets > 0 },
            weeklyTotalVolumeKg = weeklyBars.sumOf { it.totalVolumeKg },
            weeklyTotalSets = weeklyBars.sumOf { it.totalSets },
            recentHistory = recentHistory
        )
    }

    fun buildDaySummaries(entries: List<WorkoutEntry>): List<DayWorkoutSummary> {
        return entries.groupBy { it.dateKey }
            .entries
            .sortedByDescending { it.key }
            .map { (dateKey, dayEntries) ->
                DayWorkoutSummary(
                    dateKey = dateKey,
                    dayOfWeek = dayEntries.firstOrNull()?.dayOfWeek
                        ?: DateUtils.dayOfWeekFromKey(dateKey),
                    muscleGroups = dayEntries.map { it.muscleGroup }.distinct(),
                    entries = dayEntries,
                    totalSets = dayEntries.sumOf { it.totalSets },
                    totalReps = dayEntries.sumOf { it.totalReps },
                    totalVolumeKg = dayEntries.sumOf { it.totalVolumeKg }
                )
            }
    }

    fun buildExerciseProgress(
        entries: List<WorkoutEntry>,
        exerciseName: String
    ): ExerciseProgressReport? {
        val matching = entries
            .filter { it.exerciseName.equals(exerciseName, ignoreCase = true) }
            .sortedBy { it.dateKey }
        if (matching.isEmpty()) return null

        val pbWeight = matching.maxOf { it.maxWeightKg }
        val bestVolumeSet = matching.flatMap { it.sets }.maxOfOrNull { it.volume } ?: 0.0
        val estimated1Rm = matching.flatMap { it.sets }.maxOfOrNull { set ->
            if (set.reps <= 1) set.weightKg else set.weightKg * (1.0 + set.reps / 30.0)
        } ?: 0.0

        val weightPoints = matching.map { entry ->
            ChartPoint(
                label = DateUtils.formatShortDate(entry.dateKey),
                value = entry.maxWeightKg,
                secondaryValue = entry.averageWeightKg
            )
        }

        val repPoints = matching.map { entry ->
            ChartPoint(
                label = DateUtils.formatShortDate(entry.dateKey),
                value = entry.totalReps.toDouble(),
                secondaryValue = (entry.sets.maxOfOrNull { it.reps } ?: 0).toDouble()
            )
        }

        val weeklyVolume = matching
            .groupBy { DateUtils.weekBucketStartKey(it.dateKey) }
            .entries
            .sortedBy { it.key }
            .takeLast(8)
            .map { (weekStart, list) ->
                ChartPoint(
                    label = DateUtils.formatShortDate(weekStart),
                    value = list.sumOf { it.totalVolumeKg }
                )
            }

        val monthlyVolume = matching
            .groupBy { DateUtils.monthKeyFromDateKey(it.dateKey) }
            .entries
            .sortedBy { it.key }
            .takeLast(6)
            .map { (monthKey, list) ->
                ChartPoint(
                    label = DateUtils.formatMonthLabel(monthKey),
                    value = list.sumOf { it.totalVolumeKg }
                )
            }

        val firstMax = matching.first().maxWeightKg
        val lastMax = matching.last().maxWeightKg
        val firstReps = matching.first().totalReps
        val lastReps = matching.last().totalReps

        return ExerciseProgressReport(
            exerciseName = matching.last().exerciseName,
            muscleGroup = matching.last().muscleGroup,
            sessionCount = matching.size,
            personalBestWeightKg = pbWeight,
            estimatedOneRepMaxKg = estimated1Rm,
            bestVolumeSetKg = bestVolumeSet,
            totalVolumeKg = matching.sumOf { it.totalVolumeKg },
            weightChangeKg = lastMax - firstMax,
            repChange = lastReps - firstReps,
            weightProgression = weightPoints,
            repProgression = repPoints,
            weeklyVolume = weeklyVolume,
            monthlyVolume = monthlyVolume,
            sessionHistory = matching.reversed()
        )
    }

    fun buildMuscleGrowthReport(
        entries: List<WorkoutEntry>,
        measurements: List<BodyMeasurement>,
        todayKey: String = DateUtils.todayKey()
    ): MuscleGrowthReport {
        val sortedEntries = entries.sortedBy { it.dateKey }
        val activeDates = sortedEntries.map { it.dateKey }.distinct()
        val spanDays = if (activeDates.size >= 2) {
            DateUtils.daysBetween(activeDates.first(), todayKey).coerceAtLeast(7)
        } else {
            7
        }
        val spanWeeks = (spanDays / 7.0).coerceAtLeast(1.0)
        val activeWeeksCount = sortedEntries.map { DateUtils.weekBucketStartKey(it.dateKey) }.distinct().size
        val avgSessionsPerWeek = activeDates.size / spanWeeks

        val thisWeekKey = DateUtils.weekBucketStartKey(todayKey)
        val lastWeekKey = DateUtils.weekBucketStartKey(DateUtils.daysOffsetKey(-7, todayKey))
        val last30Start = DateUtils.daysOffsetKey(-29, todayKey)
        val prev30Start = DateUtils.daysOffsetKey(-59, todayKey)
        val prev30End = DateUtils.daysOffsetKey(-30, todayKey)

        val muscleAnalyticsList = MuscleGroup.entries.map { group ->
            val groupEntries = sortedEntries.filter {
                it.muscleGroup.equals(group.label, ignoreCase = true)
            }
            val uniqueDates = groupEntries.map { it.dateKey }.distinct()
            val totalWorkouts = uniqueDates.size
            val totalSets = groupEntries.sumOf { it.totalSets }
            val totalReps = groupEntries.sumOf { it.totalReps }
            val totalVolume = groupEntries.sumOf { it.totalVolumeKg }

            // Sessions per week in recent 4 weeks (or active span if shorter)
            val recent28Start = DateUtils.daysOffsetKey(-27, todayKey)
            val recent28Dates = groupEntries.filter { it.dateKey >= recent28Start }.map { it.dateKey }.distinct().size
            val sessionsPerWeek = if (spanWeeks < 4.0) {
                totalWorkouts / spanWeeks
            } else {
                recent28Dates / 4.0
            }

            // Strength progression: compare earlier half vs recent half max weights per exercise
            val weightProgressionPercent = computeStrengthDeltaPercent(groupEntries)

            // Weekly progress: this week vs last week volume
            val thisWeekVol = groupEntries
                .filter { DateUtils.weekBucketStartKey(it.dateKey) == thisWeekKey }
                .sumOf { it.totalVolumeKg }
            val lastWeekVol = groupEntries
                .filter { DateUtils.weekBucketStartKey(it.dateKey) == lastWeekKey }
                .sumOf { it.totalVolumeKg }
            val weeklyProgressPercent = if (lastWeekVol > 0.0) {
                ((thisWeekVol - lastWeekVol) / lastWeekVol) * 100.0
            } else null

            // Monthly progress: last 30 days vs prior 30 days
            val last30Vol = groupEntries
                .filter { it.dateKey in last30Start..todayKey }
                .sumOf { it.totalVolumeKg }
            val prev30Vol = groupEntries
                .filter { it.dateKey in prev30Start..prev30End }
                .sumOf { it.totalVolumeKg }
            val monthlyProgressPercent = if (prev30Vol > 0.0) {
                ((last30Vol - prev30Vol) / prev30Vol) * 100.0
            } else null

            val weeklyBuckets = groupEntries
                .groupBy { DateUtils.weekBucketStartKey(it.dateKey) }
                .entries
                .sortedBy { it.key }
                .takeLast(8)
            val weeklyVolumeChart = weeklyBuckets.map { (week, list) ->
                ChartPoint(
                    label = DateUtils.formatShortDate(week),
                    value = list.sumOf { it.totalVolumeKg }
                )
            }

            val monthlyStrengthChart = groupEntries
                .groupBy { DateUtils.monthKeyFromDateKey(it.dateKey) }
                .entries
                .sortedBy { it.key }
                .takeLast(6)
                .map { (monthKey, list) ->
                    ChartPoint(
                        label = DateUtils.formatMonthLabel(monthKey),
                        value = list.maxOfOrNull { it.maxWeightKg } ?: 0.0,
                        secondaryValue = list.map { it.averageWeightKg }.average()
                    )
                }

            // Volume progression across sessions
            val bySessionDate = groupEntries.groupBy { it.dateKey }.entries.sortedBy { it.key }
            val isVolumeIncreasing = if (bySessionDate.size >= 2) {
                val mid = bySessionDate.size / 2
                val earlierAvg = bySessionDate.take(mid).map { it.value.sumOf { e -> e.totalVolumeKg } }.average()
                val recentAvg = bySessionDate.drop(mid).map { it.value.sumOf { e -> e.totalVolumeKg } }.average()
                recentAvg >= earlierAvg * 1.03
            } else {
                false
            }
            val isStrengthImproving = (weightProgressionPercent ?: 0.0) >= 2.0
            val isFrequencySufficient = sessionsPerWeek >= 1.5 || (groupEntries.isNotEmpty() && totalSets >= 8 && sessionsPerWeek >= 1.0)
            val isConsistent = uniqueDates.size >= 3 && sessionsPerWeek >= 1.0

            val developmentTrendChart = bySessionDate.takeLast(10).mapIndexed { index, (dateKey, list) ->
                val vol = list.sumOf { it.totalVolumeKg }
                val sets = list.sumOf { it.totalSets }
                // Composite session stimulus index (volume-weighted set stimulus, scaled for chart)
                val stimulus = vol * (1.0 + (sets.coerceAtMost(12) * 0.02))
                ChartPoint(
                    label = DateUtils.formatShortDate(dateKey),
                    value = stimulus,
                    secondaryValue = index.toDouble()
                )
            }

            val potential = when {
                totalWorkouts < 2 -> GrowthPotentialLevel.INSUFFICIENT_DATA
                else -> {
                    var score = 0
                    if (isVolumeIncreasing) score += 2
                    if (isStrengthImproving) score += 2
                    if (isConsistent) score += 1
                    if (isFrequencySufficient) score += 1
                    when {
                        score >= 5 -> GrowthPotentialLevel.EXCELLENT
                        score >= 3 -> GrowthPotentialLevel.GOOD
                        score >= 2 -> GrowthPotentialLevel.MODERATE
                        else -> GrowthPotentialLevel.NEEDS_IMPROVEMENT
                    }
                }
            }

            val statusNote = when (potential) {
                GrowthPotentialLevel.EXCELLENT ->
                    "Volume, strength, and weekly frequency align well for continued adaptation."
                GrowthPotentialLevel.GOOD ->
                    "Solid stimulus; maintaining progressive overload supports steady development."
                GrowthPotentialLevel.MODERATE ->
                    "Logged sessions show baseline stimulus, but progression or frequency is uneven."
                GrowthPotentialLevel.NEEDS_IMPROVEMENT ->
                    "Low weekly frequency or flat volume; consider adding weekly sets or progressive load."
                GrowthPotentialLevel.INSUFFICIENT_DATA ->
                    if (totalWorkouts == 0) "No sessions logged yet for ${group.label}."
                    else "1 session logged; log at least 2 sessions to evaluate progression trends."
            }

            MuscleGroupAnalytics(
                muscleGroup = group,
                totalWorkouts = totalWorkouts,
                totalSets = totalSets,
                totalReps = totalReps,
                totalVolumeKg = totalVolume,
                weightProgressionPercent = weightProgressionPercent,
                weeklyProgressPercent = weeklyProgressPercent,
                monthlyProgressPercent = monthlyProgressPercent,
                sessionsPerWeek = sessionsPerWeek,
                isVolumeIncreasing = isVolumeIncreasing,
                isStrengthImproving = isStrengthImproving,
                isConsistent = isConsistent,
                isFrequencySufficient = isFrequencySufficient,
                growthPotential = potential,
                statusNote = statusNote,
                weeklyVolumeChart = weeklyVolumeChart,
                monthlyStrengthChart = monthlyStrengthChart,
                developmentTrendChart = developmentTrendChart,
                exerciseHistory = groupEntries.reversed()
            )
        }

        val distributionChart = muscleAnalyticsList
            .filter { it.totalSets > 0 }
            .sortedByDescending { it.totalSets }
            .map { ChartPoint(label = it.muscleGroup.label, value = it.totalSets.toDouble()) }

        val measurementDeltas = buildMeasurementDeltas(measurements)
        val bodyWeightTrend = measurements
            .sortedBy { it.dateKey }
            .map { ChartPoint(label = DateUtils.formatShortDate(it.dateKey), value = it.bodyWeightKg) }

        val forecasts = buildForecastOutlooks(
            muscleAnalytics = muscleAnalyticsList,
            avgSessionsPerWeek = avgSessionsPerWeek,
            measurements = measurements
        )

        val finalReport = buildFinalReport(
            entries = sortedEntries,
            muscleAnalytics = muscleAnalyticsList,
            measurements = measurements,
            measurementDeltas = measurementDeltas,
            avgSessionsPerWeek = avgSessionsPerWeek
        )

        return MuscleGrowthReport(
            muscleAnalytics = muscleAnalyticsList,
            distributionChart = distributionChart,
            measurementDeltas = measurementDeltas,
            bodyWeightTrend = bodyWeightTrend,
            forecasts = forecasts,
            finalReport = finalReport,
            activeWeeksCount = activeWeeksCount,
            avgSessionsPerWeek = avgSessionsPerWeek
        )
    }

    private fun computeStrengthDeltaPercent(groupEntries: List<WorkoutEntry>): Double? {
        if (groupEntries.size < 2) return null
        val byExercise = groupEntries.groupBy { it.exerciseName.lowercase() }
        val deltas = byExercise.values.mapNotNull { list ->
            if (list.size < 2) null
            else {
                val first = list.first().maxWeightKg
                val last = list.last().maxWeightKg
                if (first > 0.0) ((last - first) / first) * 100.0 else null
            }
        }
        return if (deltas.isEmpty()) null else deltas.average()
    }

    private fun buildMeasurementDeltas(measurements: List<BodyMeasurement>): List<MeasurementDelta> {
        val sorted = measurements.sortedBy { it.dateKey }
        val latest = sorted.lastOrNull()
        val previous = if (sorted.size >= 2) sorted[sorted.size - 2] else null
        val earliest = sorted.firstOrNull()

        fun makeDelta(
            label: String,
            unit: String,
            extractor: (BodyMeasurement) -> Double?
        ): MeasurementDelta {
            val cur = latest?.let(extractor)
            val prev = previous?.let(extractor) ?: sorted.dropLast(1).lastNotNullOrNull(extractor)
            val first = earliest?.let(extractor) ?: sorted.firstNotNullOfOrNull(extractor)
            return MeasurementDelta(
                label = label,
                unit = unit,
                currentValue = cur,
                previousValue = prev,
                delta = if (cur != null && prev != null) cur - prev else null,
                overallDelta = if (cur != null && first != null && sorted.size >= 2) cur - first else null
            )
        }

        return listOf(
            makeDelta("Body Weight", "kg") { it.bodyWeightKg },
            makeDelta("Chest", "cm") { it.chestCm },
            makeDelta("Waist", "cm") { it.waistCm },
            makeDelta("Biceps", "cm") { it.bicepsCm },
            makeDelta("Forearm", "cm") { it.forearmCm },
            makeDelta("Shoulder", "cm") { it.shoulderCm },
            makeDelta("Thigh", "cm") { it.thighCm },
            makeDelta("Calf", "cm") { it.calfCm }
        )
    }

    private fun <T, R : Any> List<T>.lastNotNullOrNull(selector: (T) -> R?): R? {
        for (i in indices.reversed()) {
            val v = selector(this[i])
            if (v != null) return v
        }
        return null
    }

    private fun buildForecastOutlooks(
        muscleAnalytics: List<MuscleGroupAnalytics>,
        avgSessionsPerWeek: Double,
        measurements: List<BodyMeasurement>
    ): List<ForecastOutlook> {
        val trainedGroups = muscleAnalytics.filter { it.totalWorkouts > 0 }
        val progressingCount = trainedGroups.count {
            it.growthPotential == GrowthPotentialLevel.EXCELLENT ||
                it.growthPotential == GrowthPotentialLevel.GOOD
        }
        val laggingNames = muscleAnalytics
            .filter {
                it.growthPotential == GrowthPotentialLevel.NEEDS_IMPROVEMENT ||
                    it.totalWorkouts == 0
            }
            .take(3)
            .map { it.muscleGroup.label }

        val hasMeasurements = measurements.size >= 2
        val weightDelta = if (hasMeasurements) {
            val sorted = measurements.sortedBy { it.dateKey }
            sorted.last().bodyWeightKg - sorted.first().bodyWeightKg
        } else null

        if (trainedGroups.isEmpty()) {
            return listOf(
                ForecastOutlook(
                    horizonLabel = "1-Month Estimate",
                    outlookTitle = "Baseline Building Phase",
                    summary = "Log at least 2–4 weeks of workouts and initial body measurements to generate personalized progression estimates.",
                    focusAreas = listOf("Log all sets & weights consistently", "Record baseline body measurements")
                ),
                ForecastOutlook(
                    horizonLabel = "3-Month Estimate",
                    outlookTitle = "Awaiting Training History",
                    summary = "With regular weekly training and progressive overload, early neuromuscular strength gains typically appear before measurable circumference changes.",
                    focusAreas = listOf("Aim for 3–5 sessions/week", "Track each muscle group weekly")
                ),
                ForecastOutlook(
                    horizonLabel = "6-Month Estimate",
                    outlookTitle = "Long-Term Horizon",
                    summary = "Consistent tracking of training volume, weight progression, and tape measurements will reveal true hypertrophy trends over 6 months.",
                    focusAreas = listOf("Update body measurements monthly", "Balance push, pull, and leg volume")
                )
            )
        }

        val consistencyTier = when {
            avgSessionsPerWeek >= 3.5 -> "High Consistency"
            avgSessionsPerWeek >= 2.0 -> "Steady Consistency"
            else -> "Building Consistency"
        }

        val weightTrendNote = when {
            weightDelta == null -> "Add 2+ body-weight entries to factor nutrition/weight trend."
            weightDelta > 0.3 -> "Body weight is trending upward (+${format1(weightDelta)} kg), supporting lean tissue recovery if waist stays stable."
            weightDelta < -0.3 -> "Body weight is trending downward (${format1(weightDelta)} kg); expect strength maintenance or slower hypertrophy."
            else -> "Body weight is stable (${format1(weightDelta)} kg), favoring body recomposition and strength refinement."
        }

        return listOf(
            ForecastOutlook(
                horizonLabel = "1-Month Estimate",
                outlookTitle = "$consistencyTier ($progressingCount groups progressing)",
                summary = "Estimated near-term focus: continue progressive overload on your ${trainedGroups.size} active muscle groups. Strength adaptations usually lead visible circumference changes in a 4-week window. $weightTrendNote",
                focusAreas = if (laggingNames.isNotEmpty()) {
                    listOf("Increase weekly focus on ${laggingNames.joinToString(", ")}", "Add 1–2 reps or small weight jumps when top sets feel controlled")
                } else {
                    listOf("Maintain current weekly set distribution", "Re-measure body circumferences in 2–4 weeks")
                }
            ),
            ForecastOutlook(
                horizonLabel = "3-Month Estimate",
                outlookTitle = if (progressingCount >= 3 && avgSessionsPerWeek >= 2.5) {
                    "Favorable Hypertrophy Trajectory (Estimate)"
                } else {
                    "Moderate Adaptation Trajectory (Estimate)"
                },
                summary = "If your current ~${format1(avgSessionsPerWeek)} sessions/week pace and progressive volume continue, measurable strength improvements and gradual circumference shifts in well-stimulated muscle groups are realistic—subject to nutrition, sleep, and recovery.",
                focusAreas = listOf(
                    "Target 10–16 weekly working sets for priority muscles",
                    "Track chest, arms, waist, and thigh measurements monthly to verify true size changes"
                )
            ),
            ForecastOutlook(
                horizonLabel = "6-Month Estimate",
                outlookTitle = "Sustained Development Outlook (Estimate)",
                summary = "Over 6 months, sustained consistency plus verified circumference and body-weight progression separates real hypertrophy from early neural strength gains. Keep lagging groups balanced to avoid plateaus.",
                focusAreas = listOf(
                    "Review 30-day volume vs prior 30 days monthly",
                    "Deload or adjust exercises if strength stalls for 3+ weeks"
                )
            )
        )
    }

    private fun buildFinalReport(
        entries: List<WorkoutEntry>,
        muscleAnalytics: List<MuscleGroupAnalytics>,
        measurements: List<BodyMeasurement>,
        measurementDeltas: List<MeasurementDelta>,
        avgSessionsPerWeek: Double
    ): FinalGrowthReport {
        if (entries.isEmpty()) {
            return FinalGrowthReport(
                overallPerformance = "No workouts logged yet. Start logging sets, weights, and reps to unlock your performance analysis.",
                strongestMuscleGroup = "Not enough data yet.",
                attentionMuscleGroups = listOf("All muscle groups awaiting baseline logs"),
                topStrengthExercises = listOf("Log exercises across 2+ sessions to detect strength progression"),
                trainingConsistency = "0 sessions logged.",
                bodyMeasurementChanges = if (measurements.isEmpty()) {
                    "No body measurements recorded yet."
                } else {
                    "Baseline recorded (${format1(measurements.last().bodyWeightKg)} kg). Add a follow-up entry later to compare changes."
                },
                recommendations = listOf(
                    "Log every working set individually with exact kg and reps.",
                    "Record baseline body weight and circumferences in the Measurements tab.",
                    "Aim for consistent weekly sessions across major muscle groups."
                )
            )
        }

        val totalSets = entries.sumOf { it.totalSets }
        val totalVol = entries.sumOf { it.totalVolumeKg }
        val uniqueDays = entries.map { it.dateKey }.distinct().size
        val overallPerformance =
            "$uniqueDays workout days, ${entries.size} exercise logs, $totalSets total sets, and ${totalVol.roundToInt()} kg cumulative volume recorded."

        val trained = muscleAnalytics.filter { it.totalWorkouts > 0 }
        val strongest = trained
            .sortedWith(
                compareByDescending<MuscleGroupAnalytics> {
                    when (it.growthPotential) {
                        GrowthPotentialLevel.EXCELLENT -> 4
                        GrowthPotentialLevel.GOOD -> 3
                        GrowthPotentialLevel.MODERATE -> 2
                        GrowthPotentialLevel.NEEDS_IMPROVEMENT -> 1
                        GrowthPotentialLevel.INSUFFICIENT_DATA -> 0
                    }
                }.thenByDescending { it.weightProgressionPercent ?: 0.0 }
                    .thenByDescending { it.totalVolumeKg }
            )
            .firstOrNull()

        val strongestText = strongest?.let {
            val deltaStr = it.weightProgressionPercent?.let { p -> " (${signedPercent(p)} top-weight trend)" } ?: ""
            "${it.muscleGroup.label} — ${it.growthPotential.label}, ${it.totalSets} sets$deltaStr"
        } ?: "Not enough data yet."

        val attentionGroups = muscleAnalytics
            .filter {
                it.growthPotential == GrowthPotentialLevel.NEEDS_IMPROVEMENT ||
                    it.totalWorkouts == 0 ||
                    !it.isFrequencySufficient
            }
            .sortedBy { it.totalSets }
            .take(4)
            .map { "${it.muscleGroup.label} (${it.totalSets} sets, ${format1(it.sessionsPerWeek)}/wk)" }

        val topExercises = entries
            .groupBy { it.exerciseName.trim() }
            .values
            .mapNotNull { list ->
                val sorted = list.sortedBy { it.dateKey }
                if (sorted.size < 2) null
                else {
                    val delta = sorted.last().maxWeightKg - sorted.first().maxWeightKg
                    if (delta > 0.0) {
                        "${sorted.last().exerciseName}: +${format1(delta)} kg (best ${format1(sorted.maxOf { it.maxWeightKg })} kg)"
                    } else null
                }
            }
            .ifEmpty {
                listOf("Log the same exercise across 2+ dates to track strength delta.")
            }

        val consistencyText =
            "Averaging ${format1(avgSessionsPerWeek)} training days/week across $uniqueDays total logged days."

        val changesList = measurementDeltas.mapNotNull { m ->
            m.overallDelta?.let { d ->
                val sign = if (d >= 0) "+" else ""
                "${m.label}: $sign${format1(d)} ${m.unit}"
            }
        }
        val measurementText = when {
            measurements.isEmpty() -> "No body measurements logged yet."
            measurements.size == 1 -> "1 baseline entry logged (${format1(measurements.first().bodyWeightKg)} kg). Add a follow-up measurement to track circumference changes."
            changesList.isEmpty() -> "Measurements logged, awaiting matching follow-up fields for comparison."
            else -> changesList.joinToString(" • ")
        }

        val recommendations = buildList {
            if (avgSessionsPerWeek < 2.5) {
                add("Increase training frequency toward 3–4 sessions/week to raise weekly muscle stimulus.")
            }
            val zeroGroups = muscleAnalytics.filter { it.totalWorkouts == 0 }.map { it.muscleGroup.label }
            if (zeroGroups.isNotEmpty()) {
                add("Include neglected groups (${zeroGroups.take(3).joinToString(", ")}) for balanced physique development.")
            }
            val flatGroups = trained.filter { !it.isVolumeIncreasing && it.totalWorkouts >= 2 }
            if (flatGroups.isNotEmpty()) {
                add("Apply progressive overload (extra rep or +1.25–2.5 kg) on ${flatGroups.first().muscleGroup.label} to restart volume growth.")
            }
            if (measurements.size < 2) {
                add("Log body weight and circumferences every 2–4 weeks so growth insights reflect physical changes, not weight lifted alone.")
            }
            if (isEmpty()) {
                add("Maintain current progressive overload, sleep 7–9 hours, and reassess measurements monthly.")
            }
        }

        return FinalGrowthReport(
            overallPerformance = overallPerformance,
            strongestMuscleGroup = strongestText,
            attentionMuscleGroups = attentionGroups.ifEmpty { listOf("All tracked groups are well balanced!") },
            topStrengthExercises = topExercises.take(4),
            trainingConsistency = consistencyText,
            bodyMeasurementChanges = measurementText,
            recommendations = recommendations
        )
    }

    private fun format1(v: Double): String = String.format(java.util.Locale.US, "%.1f", v)
    private fun signedPercent(v: Double): String {
        val sign = if (v >= 0) "+" else ""
        return "$sign${String.format(java.util.Locale.US, "%.1f", v)}%"
    }
}
