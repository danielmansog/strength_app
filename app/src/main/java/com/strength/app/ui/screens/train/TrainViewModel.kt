package com.strength.app.ui.screens.train

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.strength.app.data.json.JsonBackupManager
import com.strength.app.data.local.relation.TemplateWithExercises
import com.strength.app.data.local.relation.WorkoutSessionWithSets
import com.strength.app.data.repository.ExerciseRepository
import com.strength.app.data.repository.TemplateRepository
import com.strength.app.data.repository.WorkoutRepository
import com.strength.app.domain.stats.StatsCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

data class WeekSummary(
    val sessionsThisWeek: Int = 0,
    val volumeThisWeekKg: Double = 0.0,
    val streakWeeks: Int = 0,
    val lastSessionName: String? = null,
    val lastSessionAt: Long? = null,
    val trainedDaysThisWeek: Set<DayOfWeek> = emptySet()
)

class TrainViewModel(
    private val templateRepository: TemplateRepository,
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val jsonBackupManager: JsonBackupManager
) : ViewModel() {

    val templates: StateFlow<List<TemplateWithExercises>> =
        templateRepository.getAllWithExercisesFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeSession: StateFlow<WorkoutSessionWithSets?> = workoutRepository.getActiveSessionWithSetsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val finishedSessions = workoutRepository.getFinishedSessionsWithSetsFlow()

    /** templateId -> fecha de la última sesión finalizada con esa plantilla. */
    val lastPerformedDates: StateFlow<Map<Long, Long>> = finishedSessions
        .map { sessions ->
            val dates = mutableMapOf<Long, Long>()
            sessions.forEach { item ->
                val tId = item.session.templateId ?: return@forEach
                val finished = item.session.finishedAt ?: return@forEach
                if (finished > (dates[tId] ?: 0L)) dates[tId] = finished
            }
            dates
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val weekSummary: StateFlow<WeekSummary> = finishedSessions
        .map { sessions -> buildWeekSummary(sessions) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), WeekSummary())

    private fun buildWeekSummary(sessions: List<WorkoutSessionWithSets>): WeekSummary {
        if (sessions.isEmpty()) return WeekSummary()
        val zone = ZoneId.systemDefault()
        fun weekStart(epoch: Long): LocalDate =
            Instant.ofEpochMilli(epoch).atZone(zone).toLocalDate()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        val currentWeek = LocalDate.now(zone).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val thisWeek = sessions.filter { weekStart(it.session.startedAt) == currentWeek }

        val volume = thisWeek.sumOf { s -> StatsCalculator.sessionTonnage(s.setsWithExercise.map { it.set }) }
        val days = thisWeek.map {
            Instant.ofEpochMilli(it.session.startedAt).atZone(zone).dayOfWeek
        }.toSet()

        // Racha: semanas consecutivas con al menos una sesión. La semana actual
        // cuenta si ya tiene sesión; si no, la racha se mide desde la anterior.
        val weeksWithSessions = sessions.map { weekStart(it.session.startedAt) }.toSet()
        var cursor = if (currentWeek in weeksWithSessions) currentWeek else currentWeek.minusWeeks(1)
        var streak = 0
        while (cursor in weeksWithSessions) {
            streak++
            cursor = cursor.minusWeeks(1)
        }

        val last = sessions.maxByOrNull { it.session.finishedAt ?: it.session.startedAt }
        return WeekSummary(
            sessionsThisWeek = thisWeek.size,
            volumeThisWeekKg = volume,
            streakWeeks = streak,
            lastSessionName = last?.session?.name,
            lastSessionAt = last?.session?.finishedAt ?: last?.session?.startedAt,
            trainedDaysThisWeek = days
        )
    }

    fun startEmptyWorkout(onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            onStarted(workoutRepository.startEmptySession())
        }
    }

    fun startTemplateWorkout(templateId: Long, onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = workoutRepository.startSessionFromTemplate(templateId)
            if (sessionId > 0) onStarted(sessionId)
        }
    }

    fun duplicateTemplate(templateId: Long) {
        viewModelScope.launch {
            templateRepository.duplicateTemplate(templateId)
        }
    }

    fun deleteTemplate(templateId: Long) {
        viewModelScope.launch {
            templateRepository.deleteTemplate(templateId)
        }
    }

    suspend fun getExportJsonForTemplate(templateId: Long): String {
        val tmpl = templateRepository.getWithExercisesById(templateId) ?: return ""
        val allExercises = exerciseRepository.getAll()
        return jsonBackupManager.exportTemplatesJson(listOf(tmpl), allExercises)
    }
}
