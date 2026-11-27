package com.strength.app.ui.screens.workout

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.entity.TemplateExerciseEntity
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.local.relation.WorkoutSessionWithSets
import com.strength.app.data.preferences.UserPreferences
import com.strength.app.data.preferences.UserPreferencesRepository
import com.strength.app.data.repository.ExerciseRepository
import com.strength.app.data.repository.WorkoutRepository
import com.strength.app.domain.stats.StatsCalculator
import com.strength.app.service.RestTimerManager
import com.strength.app.service.RestTimerState
import com.strength.app.ui.util.Fmt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExerciseSessionData(
    val exercise: ExerciseEntity,
    val exerciseOrder: Int,
    val sets: List<WorkoutSetEntity>,
    val previousSets: List<WorkoutSetEntity>,
    val restSeconds: Int = 120,
    val target: TemplateExerciseEntity? = null
)

data class WorkoutFinishSummary(
    val durationFormatted: String,
    val effectiveSetsCount: Int,
    val totalTonnageKg: Double,
    val prCount: Int,
    val isFromTemplate: Boolean,
    val exerciseCount: Int = 0,
    val pendingSetsCount: Int = 0
)

class ActiveWorkoutViewModel(
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val timerState: StateFlow<RestTimerState> = RestTimerManager.timerState

    val activeSession: StateFlow<WorkoutSessionWithSets?> =
        workoutRepository.getActiveSessionWithSetsFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val userPreferences: StateFlow<UserPreferences> = userPreferencesRepository.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserPreferences())

    // Valores "fantasma": exerciseId -> series de la última sesión finalizada
    private val _previousSetsCache = MutableStateFlow<Map<Long, List<WorkoutSetEntity>>>(emptyMap())
    val previousSetsCache: StateFlow<Map<Long, List<WorkoutSetEntity>>> = _previousSetsCache.asStateFlow()

    // Historial de series efectivas para detectar PRs: exerciseId -> series pasadas
    private val _historicalSetsCache = MutableStateFlow<Map<Long, List<WorkoutSetEntity>>>(emptyMap())
    val historicalSetsCache: StateFlow<Map<Long, List<WorkoutSetEntity>>> = _historicalSetsCache.asStateFlow()

    private val _quickHistoryExercise = MutableStateFlow<Pair<ExerciseEntity, List<WorkoutSetEntity>>?>(null)
    val quickHistoryExercise: StateFlow<Pair<ExerciseEntity, List<WorkoutSetEntity>>?> = _quickHistoryExercise.asStateFlow()

    // Descanso por ejercicio (plantilla o elegido durante la sesión): exerciseId -> segundos
    private val _customRestTimes = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val customRestTimes: StateFlow<Map<Long, Int>> = _customRestTimes.asStateFlow()

    // Objetivos de la plantilla de origen: exerciseId -> configuración
    private val _templateTargets = MutableStateFlow<Map<Long, TemplateExerciseEntity>>(emptyMap())
    val templateTargets: StateFlow<Map<Long, TemplateExerciseEntity>> = _templateTargets.asStateFlow()

    private val _livePrSetIds = MutableStateFlow<Set<Long>>(emptySet())
    val livePrSetIds: StateFlow<Set<Long>> = _livePrSetIds.asStateFlow()

    private var loadedTemplateForSessionId: Long? = null

    init {
        observeActiveSession()
    }

    private fun observeActiveSession() {
        viewModelScope.launch {
            activeSession.collect { sessionWithSets ->
                if (sessionWithSets == null) return@collect
                val currentSessionId = sessionWithSets.session.id
                val exerciseIds = sessionWithSets.setsWithExercise.map { it.exercise.id }.distinct()

                val templateId = sessionWithSets.session.templateId
                if (templateId != null && loadedTemplateForSessionId != currentSessionId) {
                    loadedTemplateForSessionId = currentSessionId
                    val targets = workoutRepository.getTemplateTargets(templateId)
                    _templateTargets.value = targets
                    // Los descansos de la plantilla son el punto de partida; lo elegido en sesión manda.
                    _customRestTimes.value = targets.mapValues { it.value.restSeconds } + _customRestTimes.value
                }

                val prevMap = _previousSetsCache.value.toMutableMap()
                val histMap = _historicalSetsCache.value.toMutableMap()
                for (exId in exerciseIds) {
                    if (!prevMap.containsKey(exId)) {
                        prevMap[exId] = workoutRepository.getLastCompletedSetsForExercise(exId, currentSessionId)
                    }
                    if (!histMap.containsKey(exId)) {
                        histMap[exId] = workoutRepository.getAllCompletedEffectiveSetsForExercise(exId)
                    }
                }
                _previousSetsCache.value = prevMap
                _historicalSetsCache.value = histMap
            }
        }
    }

    fun updateSessionName(name: String) {
        val session = activeSession.value?.session ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            workoutRepository.updateSessionName(session.id, name)
        }
    }

    fun addExercise(exerciseId: Long) {
        val session = activeSession.value?.session ?: return
        viewModelScope.launch {
            workoutRepository.addExerciseToSession(session.id, exerciseId, targetSets = 3)
        }
    }

    fun removeExercise(exerciseId: Long) {
        val session = activeSession.value?.session ?: return
        viewModelScope.launch {
            workoutRepository.removeExerciseFromSession(session.id, exerciseId)
        }
    }

    fun moveExercise(exerciseId: Long, direction: Int) {
        val session = activeSession.value?.session ?: return
        viewModelScope.launch {
            workoutRepository.moveExerciseInSession(session.id, exerciseId, direction)
        }
    }

    fun addSet(exerciseId: Long, exerciseOrder: Int) {
        val session = activeSession.value?.session ?: return
        viewModelScope.launch {
            workoutRepository.addSetToExercise(session.id, exerciseId, exerciseOrder)
        }
    }

    fun deleteSet(setId: Long) {
        _livePrSetIds.value = _livePrSetIds.value - setId
        viewModelScope.launch {
            workoutRepository.deleteSet(setId)
        }
    }

    fun restoreSet(set: WorkoutSetEntity) {
        viewModelScope.launch {
            workoutRepository.restoreSet(set)
        }
    }

    fun toggleWarmup(set: WorkoutSetEntity) {
        if (!set.isWarmup) _livePrSetIds.value = _livePrSetIds.value - set.id
        viewModelScope.launch {
            workoutRepository.updateSet(set.copy(isWarmup = !set.isWarmup))
        }
    }

    fun updateWeight(set: WorkoutSetEntity, newWeight: Double) {
        viewModelScope.launch {
            workoutRepository.updateSet(set.copy(weightKg = maxOf(0.0, newWeight)))
        }
    }

    fun adjustWeight(set: WorkoutSetEntity, delta: Double, fallbackWeight: Double? = null) {
        viewModelScope.launch {
            val base = if (set.weightKg > 0.0) set.weightKg else (fallbackWeight ?: 0.0)
            workoutRepository.updateSet(set.copy(weightKg = maxOf(0.0, base + delta)))
        }
    }

    fun updateReps(set: WorkoutSetEntity, newReps: Int) {
        viewModelScope.launch {
            workoutRepository.updateSet(set.copy(reps = maxOf(0, newReps)))
        }
    }

    fun toggleSetCompleted(
        context: Context,
        set: WorkoutSetEntity,
        exerciseName: String,
        ghostWeight: Double?,
        ghostReps: Int?,
        onPrAchieved: () -> Unit
    ) {
        viewModelScope.launch {
            val isNowCompleted = !set.isCompleted
            val finalWeight = if (set.weightKg <= 0.0 && ghostWeight != null && ghostWeight > 0.0) ghostWeight else set.weightKg
            val finalReps = if (set.reps <= 0 && ghostReps != null && ghostReps > 0) ghostReps else set.reps

            val updatedSet = set.copy(
                weightKg = finalWeight,
                reps = finalReps,
                isCompleted = isNowCompleted,
                completedAt = if (isNowCompleted) System.currentTimeMillis() else null
            )
            workoutRepository.updateSet(updatedSet)

            if (!isNowCompleted) {
                _livePrSetIds.value = _livePrSetIds.value - set.id
                return@launch
            }

            if (!updatedSet.isWarmup && updatedSet.weightKg > 0.0 && updatedSet.reps > 0) {
                val pastSets = _historicalSetsCache.value[set.exerciseId] ?: emptyList()
                if (StatsCalculator.isNewPR(updatedSet, pastSets)) {
                    _livePrSetIds.value = _livePrSetIds.value + set.id
                    onPrAchieved()
                }
            }

            val prefs = userPreferences.value
            val restSec = _customRestTimes.value[set.exerciseId] ?: prefs.defaultRestSeconds
            RestTimerManager.startTimer(context, restSec, exerciseName, prefs.soundVibrationEnabled)
        }
    }

    fun setCustomRestSeconds(exerciseId: Long, seconds: Int) {
        _customRestTimes.value = _customRestTimes.value + (exerciseId to seconds)
    }

    fun showQuickHistory(exercise: ExerciseEntity) {
        viewModelScope.launch {
            val allPast = workoutRepository.getAllCompletedSetsForExercise(exercise.id)
            _quickHistoryExercise.value = Pair(exercise, allPast.takeLast(40))
        }
    }

    fun dismissQuickHistory() {
        _quickHistoryExercise.value = null
    }

    fun calculateFinishSummary(): WorkoutFinishSummary {
        val current = activeSession.value ?: return WorkoutFinishSummary("0 min", 0, 0.0, 0, false)
        val elapsedSec = maxOf(0L, (System.currentTimeMillis() - current.session.startedAt) / 1000L)
        val allSets = current.setsWithExercise.map { it.set }
        val effectiveSets = allSets.filter { StatsCalculator.isEffective(it) }

        return WorkoutFinishSummary(
            durationFormatted = Fmt.duration(elapsedSec),
            effectiveSetsCount = effectiveSets.size,
            totalTonnageKg = StatsCalculator.sessionTonnage(effectiveSets),
            prCount = _livePrSetIds.value.size,
            isFromTemplate = current.session.templateId != null,
            exerciseCount = current.setsWithExercise
                .filter { it.set.isCompleted }
                .map { it.exercise.id }
                .distinct()
                .size,
            pendingSetsCount = allSets.count { !it.isCompleted }
        )
    }

    fun finishWorkout(notes: String, updateTemplate: Boolean, onFinished: (Long) -> Unit) {
        val session = activeSession.value?.session ?: return
        viewModelScope.launch {
            workoutRepository.finishSession(
                sessionId = session.id,
                notes = notes,
                updateTemplate = updateTemplate,
                restSecondsByExercise = _customRestTimes.value
            )
            onFinished(session.id)
        }
    }

    fun discardWorkout(onDiscarded: () -> Unit) {
        val session = activeSession.value?.session ?: return
        viewModelScope.launch {
            workoutRepository.discardSession(session.id)
            onDiscarded()
        }
    }
}
