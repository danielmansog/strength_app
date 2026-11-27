package com.strength.app.data.repository

import androidx.room.withTransaction
import com.strength.app.data.local.AppDatabase
import com.strength.app.data.local.entity.TemplateEntity
import com.strength.app.data.local.entity.TemplateExerciseEntity
import com.strength.app.data.local.relation.TemplateWithExercises
import kotlinx.coroutines.flow.Flow

class TemplateRepository(private val database: AppDatabase) {

    private val templateDao = database.templateDao()
    private val templateExerciseDao = database.templateExerciseDao()

    fun getAllWithExercisesFlow(): Flow<List<TemplateWithExercises>> =
        templateDao.getAllWithExercisesFlow()

    suspend fun getAllWithExercises(): List<TemplateWithExercises> =
        templateDao.getAllWithExercises()

    suspend fun getWithExercisesById(id: Long): TemplateWithExercises? =
        templateDao.getWithExercisesById(id)

    fun getWithExercisesByIdFlow(id: Long): Flow<TemplateWithExercises?> =
        templateDao.getWithExercisesByIdFlow(id)

    suspend fun saveTemplate(
        template: TemplateEntity,
        exercises: List<TemplateExerciseEntity>
    ): Long {
        return database.withTransaction {
            val templateId = if (template.id > 0) {
                templateDao.update(template.copy(updatedAt = System.currentTimeMillis()))
                templateExerciseDao.deleteByTemplateId(template.id)
                template.id
            } else {
                templateDao.insert(
                    template.copy(
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }

            val indexedExercises = exercises.mapIndexed { index, item ->
                item.copy(templateId = templateId, orderIndex = index)
            }
            templateExerciseDao.insertAll(indexedExercises)
            templateId
        }
    }

    suspend fun duplicateTemplate(templateId: Long): Long {
        return database.withTransaction {
            val original = templateDao.getWithExercisesById(templateId)
                ?: return@withTransaction 0L

            val newTemplateId = templateDao.insert(
                TemplateEntity(
                    name = "${original.template.name} (Copia)",
                    sortOrder = original.template.sortOrder + 1,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )

            val duplicatedExercises = original.exercises.map { item ->
                TemplateExerciseEntity(
                    templateId = newTemplateId,
                    exerciseId = item.exercise.id,
                    orderIndex = item.templateExercise.orderIndex,
                    targetSets = item.templateExercise.targetSets,
                    targetRepsMin = item.templateExercise.targetRepsMin,
                    targetRepsMax = item.templateExercise.targetRepsMax,
                    restSeconds = item.templateExercise.restSeconds
                )
            }
            templateExerciseDao.insertAll(duplicatedExercises)
            newTemplateId
        }
    }

    suspend fun deleteTemplate(id: Long) {
        templateDao.deleteById(id)
    }
}
