package com.strength.app.data.repository

import androidx.room.withTransaction
import com.strength.app.data.local.AppDatabase
import com.strength.app.data.local.entity.TemplateEntity
import com.strength.app.data.local.entity.TemplateExerciseEntity
import com.strength.app.data.local.entity.WorkoutSessionEntity
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.local.relation.WorkoutSessionWithSets
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(private val database: AppDatabase) {

    private val sessionDao = database.workoutSessionDao()
    private val setDao = database.workoutSetDao()
    private val templateDao = database.templateDao()
    private val templateExerciseDao = database.templateExerciseDao()

    fun getActiveSessionWithSetsFlow(): Flow<WorkoutSessionWithSets?> =
        sessionDao.getActiveSessionWithSetsFlow()

    suspend fun getActiveSessionWithSets(): WorkoutSessionWithSets? =
        sessionDao.getActiveSessionWithSets()

    fun getFinishedSessionsWithSetsFlow(): Flow<List<WorkoutSessionWithSets>> =
        sessionDao.getFinishedSessionsWithSetsFlow()

    suspend fun getAllFinishedSessionsWithSets(): List<WorkoutSessionWithSets> =
        sessionDao.getAllFinishedSessionsWithSets()

    fun getSessionWithSetsByIdFlow(id: Long): Flow<WorkoutSessionWithSets?> =
        sessionDao.getSessionWithSetsByIdFlow(id)

    suspend fun getSessionWithSetsById(id: Long): WorkoutSessionWithSets? =
        sessionDao.getSessionWithSetsById(id)

    suspend fun getLastCompletedSetsForExercise(exerciseId: Long, currentSessionId: Long): List<WorkoutSetEntity> =
        setDao.getLastCompletedSetsForExercise(exerciseId, currentSessionId)

    suspend fun getAllCompletedSetsForExercise(exerciseId: Long): List<WorkoutSetEntity> =
        setDao.getAllCompletedSetsForExercise(exerciseId)

    suspend fun getAllCompletedEffectiveSetsForExercise(exerciseId: Long): List<WorkoutSetEntity> =
        setDao.getAllCompletedEffectiveSetsForExercise(exerciseId)

    suspend fun startEmptySession(name: String = "Entrenamiento libre"): Long {
        return database.withTransaction {
            val active = sessionDao.getActiveSession()
            if (active != null) return@withTransaction active.id

            sessionDao.insert(
                WorkoutSessionEntity(
                    templateId = null,
                    name = name,
                    startedAt = System.currentTimeMillis(),
                    finishedAt = null,
                    notes = ""
                )
            )
        }
    }

    suspend fun startSessionFromTemplate(templateId: Long): Long {
        return database.withTransaction {
            val active = sessionDao.getActiveSession()
            if (active != null) return@withTransaction active.id

            val templateWithExercises = templateDao.getWithExercisesById(templateId)
                ?: return@withTransaction 0L

            val sessionId = sessionDao.insert(
                WorkoutSessionEntity(
                    templateId = templateId,
                    name = templateWithExercises.template.name,
                    startedAt = System.currentTimeMillis(),
                    finishedAt = null,
                    notes = ""
                )
            )

            val sortedExercises = templateWithExercises.exercises.sortedBy { it.templateExercise.orderIndex }
            val setsToInsert = mutableListOf<WorkoutSetEntity>()

            sortedExercises.forEachIndexed { exIndex, item ->
                val targetSets = maxOf(1, item.templateExercise.targetSets)
                for (setIndex in 1..targetSets) {
                    setsToInsert.add(
                        WorkoutSetEntity(
                            sessionId = sessionId,
                            exerciseId = item.exercise.id,
                            exerciseOrder = exIndex,
                            setOrder = setIndex,
                            weightKg = 0.0,
                            reps = 0,
                            isWarmup = false,
                            isCompleted = false
                        )
                    )
                }
            }

            if (setsToInsert.isNotEmpty()) {
                setDao.insertAll(setsToInsert)
            }

            sessionId
        }
    }

    suspend fun updateSessionName(sessionId: Long, newName: String) {
        val session = sessionDao.getById(sessionId) ?: return
        sessionDao.update(session.copy(name = newName.trim()))
    }

    suspend fun addExerciseToSession(
        sessionId: Long,
        exerciseId: Long,
        targetSets: Int = 3
    ) {
        database.withTransaction {
            val currentSets = setDao.getSetsForSession(sessionId)
            val nextExerciseOrder = (currentSets.maxOfOrNull { it.set.exerciseOrder } ?: -1) + 1
            val sets = (1..maxOf(1, targetSets)).map { setIndex ->
                WorkoutSetEntity(
                    sessionId = sessionId,
                    exerciseId = exerciseId,
                    exerciseOrder = nextExerciseOrder,
                    setOrder = setIndex,
                    weightKg = 0.0,
                    reps = 0,
                    isWarmup = false,
                    isCompleted = false
                )
            }
            setDao.insertAll(sets)
        }
    }

    suspend fun removeExerciseFromSession(sessionId: Long, exerciseId: Long) {
        setDao.deleteExerciseFromSession(sessionId, exerciseId)
    }

    suspend fun addSetToExercise(sessionId: Long, exerciseId: Long, exerciseOrder: Int) {
        database.withTransaction {
            val existingSets = setDao.getSetsForExerciseInSession(sessionId, exerciseId)
            val nextSetOrder = (existingSets.maxOfOrNull { it.setOrder } ?: 0) + 1
            val lastSet = existingSets.lastOrNull()
            setDao.insert(
                WorkoutSetEntity(
                    sessionId = sessionId,
                    exerciseId = exerciseId,
                    exerciseOrder = exerciseOrder,
                    setOrder = nextSetOrder,
                    weightKg = lastSet?.weightKg ?: 0.0,
                    reps = lastSet?.reps ?: 0,
                    isWarmup = false,
                    isCompleted = false
                )
            )
        }
    }

    suspend fun deleteSet(setId: Long) {
        setDao.deleteById(setId)
    }

    suspend fun restoreSet(set: WorkoutSetEntity) {
        setDao.insert(set)
    }

    suspend fun updateSet(set: WorkoutSetEntity) {
        setDao.update(set)
    }

    suspend fun confirmSet(
        set: WorkoutSetEntity,
        enteredWeightKg: Double?,
        enteredReps: Int?,
        ghostWeightKg: Double?,
        ghostReps: Int?
    ) {
        val finalWeight = when {
            enteredWeightKg != null && enteredWeightKg > 0.0 -> enteredWeightKg
            set.weightKg > 0.0 -> set.weightKg
            ghostWeightKg != null && ghostWeightKg > 0.0 -> ghostWeightKg
            else -> 0.0
        }

        val finalReps = when {
            enteredReps != null && enteredReps > 0 -> enteredReps
            set.reps > 0 -> set.reps
            ghostReps != null && ghostReps > 0 -> ghostReps
            else -> 0
        }

        val toggledCompleted = !set.isCompleted
        val completedAt = if (toggledCompleted) System.currentTimeMillis() else null

        val updated = set.copy(
            weightKg = finalWeight,
            reps = finalReps,
            isCompleted = toggledCompleted,
            completedAt = completedAt
        )
        setDao.update(updated)
    }

    suspend fun finishSession(
        sessionId: Long,
        notes: String,
        updateTemplate: Boolean = false,
        restSecondsByExercise: Map<Long, Int> = emptyMap()
    ) {
        database.withTransaction {
            val session = sessionDao.getById(sessionId) ?: return@withTransaction
            val sets = setDao.getSetsForSession(sessionId)

            // Remove uncompleted sets on finish
            sets.filter { !it.set.isCompleted }.forEach {
                setDao.delete(it.set)
            }

            sessionDao.update(
                session.copy(
                    finishedAt = System.currentTimeMillis(),
                    notes = notes.trim()
                )
            )

            // Optional template update
            if (updateTemplate && session.templateId != null) {
                val completedSets = sets.filter { it.set.isCompleted }
                val groupedExercises = completedSets.groupBy { it.set.exerciseId }
                val previousRest = templateDao.getWithExercisesById(session.templateId)
                    ?.exercises
                    ?.associate { it.exercise.id to it.templateExercise.restSeconds }
                    .orEmpty()
                val updatedTemplateExercises = groupedExercises.entries.mapIndexed { index, entry ->
                    val exId = entry.key
                    val exSets = entry.value
                    val workSets = exSets.filter { !it.set.isWarmup }.ifEmpty { exSets }
                    val minReps = workSets.minOfOrNull { it.set.reps }?.takeIf { it > 0 } ?: 8
                    val maxReps = workSets.maxOfOrNull { it.set.reps }?.takeIf { it > 0 } ?: 12
                    TemplateExerciseEntity(
                        templateId = session.templateId,
                        exerciseId = exId,
                        orderIndex = index,
                        targetSets = maxOf(1, workSets.size),
                        targetRepsMin = minReps,
                        targetRepsMax = maxReps,
                        restSeconds = restSecondsByExercise[exId] ?: previousRest[exId] ?: 120
                    )
                }

                templateExerciseDao.deleteByTemplateId(session.templateId)
                templateExerciseDao.insertAll(updatedTemplateExercises)
                templateDao.getById(session.templateId)?.let {
                    templateDao.update(it.copy(updatedAt = System.currentTimeMillis()))
                }
            }
        }
    }

    /** Descansos y objetivos de la plantilla de origen, por ejercicio. */
    suspend fun getTemplateTargets(templateId: Long): Map<Long, TemplateExerciseEntity> =
        templateDao.getWithExercisesById(templateId)
            ?.exercises
            ?.associate { it.exercise.id to it.templateExercise }
            .orEmpty()

    /**
     * Mueve un ejercicio de la sesión una posición arriba (-1) o abajo (+1)
     * intercambiando su exerciseOrder con el vecino.
     */
    suspend fun moveExerciseInSession(sessionId: Long, exerciseId: Long, direction: Int) {
        database.withTransaction {
            val sets = setDao.getSetsForSession(sessionId).map { it.set }
            val orderByExercise = sets
                .groupBy { it.exerciseId }
                .mapValues { entry -> entry.value.minOf { it.exerciseOrder } }
                .entries
                .sortedBy { it.value }
                .map { it.key }
            val index = orderByExercise.indexOf(exerciseId)
            val target = index + direction
            if (index < 0 || target !in orderByExercise.indices) return@withTransaction

            val reordered = orderByExercise.toMutableList()
            reordered.add(target, reordered.removeAt(index))
            val newOrder = reordered.withIndex().associate { it.value to it.index }
            sets.forEach { set ->
                val order = newOrder[set.exerciseId] ?: return@forEach
                if (set.exerciseOrder != order) setDao.update(set.copy(exerciseOrder = order))
            }
        }
    }

    /**
     * Inicia una sesión nueva con la misma estructura (ejercicios y número de series)
     * que una sesión finalizada. Devuelve la sesión activa si ya existe una.
     */
    suspend fun startSessionFromPrevious(previousSessionId: Long): Long {
        return database.withTransaction {
            val active = sessionDao.getActiveSession()
            if (active != null) return@withTransaction active.id

            val previous = sessionDao.getSessionWithSetsById(previousSessionId)
                ?: return@withTransaction 0L

            val sessionId = sessionDao.insert(
                WorkoutSessionEntity(
                    templateId = previous.session.templateId,
                    name = previous.session.name,
                    startedAt = System.currentTimeMillis()
                )
            )
            val newSets = previous.setsWithExercise
                .map { it.set }
                .sortedWith(compareBy({ it.exerciseOrder }, { it.setOrder }))
                .map { old ->
                    WorkoutSetEntity(
                        sessionId = sessionId,
                        exerciseId = old.exerciseId,
                        exerciseOrder = old.exerciseOrder,
                        setOrder = old.setOrder,
                        weightKg = 0.0,
                        reps = 0,
                        isWarmup = old.isWarmup,
                        isCompleted = false
                    )
                }
            if (newSets.isNotEmpty()) setDao.insertAll(newSets)
            sessionId
        }
    }

    /** Crea una plantilla nueva a partir de los ejercicios de una sesión. */
    suspend fun createTemplateFromSession(sessionId: Long, name: String): Long {
        return database.withTransaction {
            val session = sessionDao.getSessionWithSetsById(sessionId) ?: return@withTransaction 0L
            val byExercise = session.setsWithExercise
                .map { it.set }
                .groupBy { it.exerciseId }
                .entries
                .sortedBy { entry -> entry.value.minOf { it.exerciseOrder } }

            val templateId = templateDao.insert(
                TemplateEntity(name = name.trim().ifEmpty { session.session.name })
            )
            val exercises = byExercise.mapIndexed { index, entry ->
                val work = entry.value.filter { !it.isWarmup }.ifEmpty { entry.value }
                val minReps = work.minOfOrNull { it.reps }?.takeIf { it > 0 } ?: 8
                val maxReps = work.maxOfOrNull { it.reps }?.takeIf { it > 0 } ?: 12
                TemplateExerciseEntity(
                    templateId = templateId,
                    exerciseId = entry.key,
                    orderIndex = index,
                    targetSets = maxOf(1, work.size),
                    targetRepsMin = minReps,
                    targetRepsMax = maxReps
                )
            }
            templateExerciseDao.insertAll(exercises)
            templateId
        }
    }

    suspend fun discardSession(sessionId: Long) {
        database.withTransaction {
            setDao.deleteBySessionId(sessionId)
            sessionDao.deleteById(sessionId)
        }
    }

    suspend fun deleteSession(sessionId: Long) {
        database.withTransaction {
            setDao.deleteBySessionId(sessionId)
            sessionDao.deleteById(sessionId)
        }
    }

    suspend fun updateSessionNotes(sessionId: Long, notes: String) {
        val session = sessionDao.getById(sessionId) ?: return
        sessionDao.update(session.copy(notes = notes.trim()))
    }
}
