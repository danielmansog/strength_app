package com.strength.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.strength.app.data.local.relation.WorkoutSessionWithSets
import com.strength.app.data.repository.WorkoutRepository
import com.strength.app.domain.stats.StatsCalculator
import com.strength.app.ui.util.Fmt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SessionSummaryItem(
    val sessionWithSets: WorkoutSessionWithSets,
    val dayOfMonth: String,
    val weekdayShort: String,
    val timeFormatted: String,
    val durationFormatted: String,
    val tonnageKg: Double,
    val effectiveSetsCount: Int,
    val exerciseCount: Int,
    val exercisePreview: String
)

data class MonthGroup(
    val title: String,
    val sessionCount: Int,
    val tonnageKg: Double,
    val items: List<SessionSummaryItem>
)

class HistoryViewModel(
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val allItems = workoutRepository.getFinishedSessionsWithSetsFlow()

    val hasAnySession: StateFlow<Boolean> = combine(allItems, _query) { list, _ -> list.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val months: StateFlow<List<MonthGroup>> = combine(allItems, _query) { list, query ->
        val q = query.trim().lowercase()
        list
            .filter { item ->
                q.isEmpty() ||
                    item.session.name.lowercase().contains(q) ||
                    item.setsWithExercise.any { it.exercise.name.lowercase().contains(q) }
            }
            .map { it.toSummary() }
            .groupBy { Fmt.date(it.sessionWithSets.session.startedAt, "MMMM yyyy") }
            .map { (title, items) ->
                MonthGroup(
                    title = title,
                    sessionCount = items.size,
                    tonnageKg = items.sumOf { it.tonnageKg },
                    items = items
                )
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun updateQuery(value: String) {
        _query.value = value
    }

    private fun WorkoutSessionWithSets.toSummary(): SessionSummaryItem {
        val finished = session.finishedAt ?: session.startedAt
        val durationSec = maxOf(0L, (finished - session.startedAt) / 1000L)
        val effectiveSets = setsWithExercise.map { it.set }.filter { StatsCalculator.isEffective(it) }
        val exercises = setsWithExercise
            .sortedBy { it.set.exerciseOrder }
            .map { it.exercise }
            .distinctBy { it.id }

        return SessionSummaryItem(
            sessionWithSets = this,
            dayOfMonth = Fmt.date(session.startedAt, "d"),
            weekdayShort = Fmt.date(session.startedAt, "EEE").trimEnd('.').uppercase(),
            timeFormatted = Fmt.date(session.startedAt, "HH:mm"),
            durationFormatted = Fmt.duration(durationSec),
            tonnageKg = StatsCalculator.sessionTonnage(effectiveSets),
            effectiveSetsCount = effectiveSets.size,
            exerciseCount = exercises.size,
            exercisePreview = exercises.joinToString(" · ") { it.name }
        )
    }
}
