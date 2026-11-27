package com.strength.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.strength.app.data.local.entity.TemplateExerciseEntity

@Dao
interface TemplateExerciseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: TemplateExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<TemplateExerciseEntity>): List<Long>

    @Update
    suspend fun update(exercise: TemplateExerciseEntity)

    @Query("DELETE FROM template_exercises WHERE templateId = :templateId")
    suspend fun deleteByTemplateId(templateId: Long)

    @Query("DELETE FROM template_exercises WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM template_exercises WHERE templateId = :templateId ORDER BY orderIndex ASC")
    suspend fun getByTemplateId(templateId: Long): List<TemplateExerciseEntity>
}
