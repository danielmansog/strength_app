package com.strength.app.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.data.local.relation.WorkoutSessionWithSets
import com.strength.app.data.repository.ExerciseRepository
import com.strength.app.data.repository.WorkoutRepository
import com.strength.app.domain.stats.DeltaTrend
import com.strength.app.domain.stats.DensityPoint
import com.strength.app.domain.stats.ExercisePRs
import com.strength.app.domain.stats.StatsCalculator
import com.strength.app.domain.stats.WeeklyTonnagePoint
import com.strength.app.ui.components.charts.ExerciseChartMetric
import com.strength.app.ui.components.charts.ExerciseMetricPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

enum class ProgressTab(val label: String) {
    GLOBAL("Global"),
    BY_EXERCISE("Por ejercicio")
}

enum class TimeRange(val label: String, val days: Long?) {
    ONE_MONTH("1M", 30L),
    THREE_MONTHS("3M", 90L),
    SIX_MONTHS("6M", 180L),
    ONE_YEAR("1A", 365L),
    ALL("Todo", null)
}

enum class MuscleGroupPeriod(val label: String, val days: Long) {
    CURRENT_WEEK("Esta semana", 7L),
    LAST_7_DAYS("7 días", 7L),
    LAST_30_DAYS("30 días", 30L)
}

data class GlobalKpis(
    val totalSessions: Int,
    val avgWeeklyFrequency: Double,
    val avgSessionDurationMin: Double,
    val avgDensity: Double
)

data class ExerciseHistoryEntry(
    val sessionId: Long,
    val sessionName: String,
    val dateFormatted: String,
    val sets: List<WorkoutSetEntity>,
    val dayVolume: Double,
    val best1RM: Double?,
    val trend: DeltaTrend
)

class ProgressViewModel(
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(ProgressTab.GLOBAL)
    val selectedTab: StateFlow<ProgressTab> = _selectedTab.asStateFlow()

    private val _selectedTimeRange = MutableStateFlow(TimeRange.THREE_MONTHS)
    val selectedTimeRange: StateFlow<TimeRange> = _selectedTimeRange.asStateFlow()

    private val _selectedMusclePeriod = MutableStateFlow(MuscleGroupPeriod.CURRENT_WEEK)
    val selectedMusclePeriod: StateFlow<MuscleGroupPeriod> = _selectedMusclePeriod.asStateFlow()

    // Exercise View State
    private val _selectedExercise = MutableStateFlow<ExerciseEntity?>(null)
    val selectedExercise: StateFlow<ExerciseEntity?> = _selectedExercise.asStateFlow()

    private val _exerciseMetric = MutableStateFlow(ExerciseChartMetric.ESTIMATED_1RM)
    val exerciseMetric: StateFlow<ExerciseChartMetric> = _exerciseMetric.asStateFlow()

    val finishedSessions: StateFlow<List<WorkoutSessionWithSets>> =
        workoutRepository.getFinishedSessionsWithSetsFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val exercisesWithHistory: StateFlow<List<ExerciseEntity>> =
        finishedSessions.combine(exerciseRepository.getAllFlow()) { sessions, allExercises ->
            val usedExerciseIds = sessions.flatMap { it.setsWithExercise.map { s -> s.exercise.id } }.toSet()
            allExercises.filter { it.id in usedExerciseIds }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun selectTab(tab: ProgressTab) {
        _selectedTab.value = tab
    }

    fun selectTimeRange(range: TimeRange) {
        _selectedTimeRange.value = range
    }

    fun selectMusclePeriod(period: MuscleGroupPeriod) {
        _selectedMusclePeriod.value = period
    }

    fun selectExercise(exercise: ExerciseEntity) {
        _selectedExercise.value = exercise
    }

    fun selectExerciseMetric(metric: ExerciseChartMetric) {
        _exerciseMetric.value = metric
    }

    fun getFilteredSessions(range: TimeRange): List<WorkoutSessionWithSets> {
        val all = finishedSessions.value
        val days = range.days ?: return all
        val cutoff = System.currentTimeMillis() - (days * 24L * 3600L * 1000L)
        return all.filter { it.session.startedAt >= cutoff }
    }

    fun calculateGlobalKpis(sessions: List<WorkoutSessionWithSets>): GlobalKpis {
        if (sessions.isEmpty()) {
            return GlobalKpis(0, 0.0, 0.0, 0.0)
        }

        val totalSessions = sessions.size

        // Frequency per week
        val oldest = sessions.minOfOrNull { it.session.startedAt } ?: System.currentTimeMillis()
        val spanWeeks = maxOf(1.0, (System.currentTimeMillis() - oldest) / (7.0 * 24 * 3600 * 1000))
        val avgWeeklyFreq = totalSessions / spanWeeks

        // Durations
        val durationsMin = sessions.map { item ->
            val finished = item.session.finishedAt ?: item.session.startedAt
            val sec = maxOf(0L, (finished - item.session.startedAt) / 1000L)
            maxOf(1.0, sec / 60.0)
        }
        val avgDuration = durationsMin.average()

        // Densities
        val densities = sessions.mapIndexed { index, item ->
            val dur = durationsMin[index]
            val effective = item.setsWithExercise.map { it.set }.filter { it.isCompleted && !it.isWarmup }
            val ton = StatsCalculator.sessionTonnage(effective)
            StatsCalculator.sessionDensity(ton, dur)
        }
        val avgDensity = densities.average()

        return GlobalKpis(
            totalSessions = totalSessions,
            avgWeeklyFrequency = avgWeeklyFreq,
            avgSessionDurationMin = avgDuration,
            avgDensity = avgDensity
        )
    }

    fun calculateHeatmapData(): Map<LocalDate, Double> {
        val sessions = finishedSessions.value
        val map = mutableMapOf<LocalDate, Double>()
        sessions.forEach { item ->
            val date = Instant.ofEpochMilli(item.session.startedAt).atZone(ZoneId.systemDefault()).toLocalDate()
            val effective = item.setsWithExercise.map { it.set }.filter { it.isCompleted && !it.isWarmup }
            val tonnage = StatsCalculator.sessionTonnage(effective)
            map[date] = (map[date] ?: 0.0) + tonnage
        }
        return map
    }

    fun calculateMuscleGroupSets(period: MuscleGroupPeriod): Map<MuscleGroup, Int> {
        val cutoff = if (period == MuscleGroupPeriod.CURRENT_WEEK) {
            // "Esta semana" empieza el lunes, no hace 7 días
            LocalDate.now()
                .with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } else {
            System.currentTimeMillis() - (period.days * 24L * 3600L * 1000L)
        }
        val sessions = finishedSessions.value.filter { it.session.startedAt >= cutoff }
        val sets = sessions.flatMap { it.setsWithExercise }
        return StatsCalculator.calculateMuscleGroupSets(sets)
    }

    fun calculateWeeklyTonnage(range: TimeRange): List<WeeklyTonnagePoint> {
        val sessions = getFilteredSessions(range)
        if (sessions.isEmpty()) return emptyList()

        val weekFormat = SimpleDateFormat("'S'w", Locale("es", "ES"))
        val groupedByWeek = sessions.groupBy { item ->
            val cal = java.util.Calendar.getInstance()
            cal.timeInMillis = item.session.startedAt
            cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY)
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.timeInMillis
        }

        return groupedByWeek.map { (weekEpoch, sessionList) ->
            val totalTon = sessionList.sumOf { s ->
                val eff = s.setsWithExercise.map { it.set }.filter { it.isCompleted && !it.isWarmup }
                StatsCalculator.sessionTonnage(eff)
            }
            val label = weekFormat.format(Date(weekEpoch))
            WeeklyTonnagePoint(weekEpoch, label, totalTon)
        }.sortedBy { it.weekStartEpochMillis }
    }

    fun calculateDensityTrend(range: TimeRange): List<DensityPoint> {
        val sessions = getFilteredSessions(range).sortedBy { it.session.startedAt }
        return sessions.map { item ->
            val durSec = maxOf(0L, ((item.session.finishedAt ?: item.session.startedAt) - item.session.startedAt) / 1000L)
            val durMin = maxOf(1.0, durSec / 60.0)
            val eff = item.setsWithExercise.map { it.set }.filter { it.isCompleted && !it.isWarmup }
            val ton = StatsCalculator.sessionTonnage(eff)
            val density = StatsCalculator.sessionDensity(ton, durMin)
            DensityPoint(item.session.startedAt, item.session.name, density)
        }
    }

    // Exercise View Calculations
    fun getExerciseHistory(exerciseId: Long): List<ExerciseHistoryEntry> {
        val sessions = finishedSessions.value.sortedBy { it.session.startedAt }
        val entries = mutableListOf<ExerciseHistoryEntry>()
        val dateFormat = SimpleDateFormat("d MMM yyyy", Locale("es", "ES"))

        var previousSets: List<WorkoutSetEntity> = emptyList()

        sessions.forEach { s ->
            val exSets = s.setsWithExercise
                .filter { it.exercise.id == exerciseId && it.set.isCompleted }
                .map { it.set }
                .sortedBy { it.setOrder }

            if (exSets.isNotEmpty()) {
                val effective = exSets.filter { !it.isWarmup }
                val dayVol = effective.sumOf { StatsCalculator.setVolume(it.weightKg, it.reps) }
                val best1RM = effective.mapNotNull { StatsCalculator.estimate1RM(it.weightKg, it.reps) }.maxOrNull()
                val trend = StatsCalculator.calculateSessionDelta(exSets, previousSets)

                entries.add(
                    ExerciseHistoryEntry(
                        sessionId = s.session.id,
                        sessionName = s.session.name,
                        dateFormatted = dateFormat.format(Date(s.session.startedAt)),
                        sets = exSets,
                        dayVolume = dayVol,
                        best1RM = best1RM,
                        trend = trend
                    )
                )
                previousSets = exSets
            }
        }
        return entries
    }

    fun calculateExercisePRs(exerciseId: Long): ExercisePRs {
        val sets = finishedSessions.value
            .flatMap { it.setsWithExercise }
            .filter { it.exercise.id == exerciseId && it.set.isCompleted && !it.set.isWarmup }
            .map { it.set }

        return StatsCalculator.calculateExercisePRs(sets)
    }

    fun calculateExerciseChartPoints(exerciseId: Long, metric: ExerciseChartMetric): List<ExerciseMetricPoint> {
        val history = getExerciseHistory(exerciseId)
        return history.mapNotNull { entry ->
            val value = when (metric) {
                ExerciseChartMetric.ESTIMATED_1RM -> entry.best1RM ?: 0.0
                ExerciseChartMetric.MAX_WEIGHT -> entry.sets.filter { !it.isWarmup }.maxOfOrNull { it.weightKg } ?: 0.0
                ExerciseChartMetric.SESSION_VOLUME -> entry.dayVolume
            }
            if (value > 0.0) {
                ExerciseMetricPoint(
                    dateLabel = entry.dateFormatted,
                    epochMillis = entry.sessionId,
                    value = value
                )
            } else null
        }
    }
}
