package com.strength.app.data.repository

import com.strength.app.data.local.dao.ExerciseDao
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.model.MuscleGroup
import kotlinx.coroutines.flow.Flow

class ExerciseRepository(private val exerciseDao: ExerciseDao) {

    fun getAllNonArchivedFlow(): Flow<List<ExerciseEntity>> = exerciseDao.getAllNonArchivedFlow()

    fun getAllFlow(): Flow<List<ExerciseEntity>> = exerciseDao.getAllFlow()

    suspend fun getAll(): List<ExerciseEntity> = exerciseDao.getAll()

    suspend fun getById(id: Long): ExerciseEntity? = exerciseDao.getById(id)

    fun getByIdFlow(id: Long): Flow<ExerciseEntity?> = exerciseDao.getByIdFlow(id)

    fun searchNonArchivedFlow(query: String, muscleGroup: MuscleGroup?): Flow<List<ExerciseEntity>> {
        val trimmed = query.trim().lowercase()
        return exerciseDao.searchNonArchivedFlow(trimmed, muscleGroup?.name)
    }

    suspend fun createExercise(name: String, muscleGroup: MuscleGroup): Long {
        val normalized = ExerciseEntity.normalize(name)
        val existing = exerciseDao.getByNormalizedName(normalized)
        if (existing != null) {
            if (existing.isArchived) {
                exerciseDao.setArchived(existing.id, false)
            }
            return existing.id
        }
        val entity = ExerciseEntity(
            name = name.trim(),
            normalizedName = normalized,
            muscleGroup = muscleGroup,
            isArchived = false
        )
        return exerciseDao.insert(entity)
    }

    suspend fun updateExercise(exercise: ExerciseEntity) {
        val updated = exercise.copy(
            name = exercise.name.trim(),
            normalizedName = ExerciseEntity.normalize(exercise.name)
        )
        exerciseDao.update(updated)
    }

    suspend fun setArchived(id: Long, isArchived: Boolean) {
        exerciseDao.setArchived(id, isArchived)
    }
}
