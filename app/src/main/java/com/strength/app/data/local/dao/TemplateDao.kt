package com.strength.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.strength.app.data.local.entity.TemplateEntity
import com.strength.app.data.local.relation.TemplateWithExercises
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: TemplateEntity): Long

    @Update
    suspend fun update(template: TemplateEntity)

    @Delete
    suspend fun delete(template: TemplateEntity)

    @Query("DELETE FROM templates WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM templates WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TemplateEntity?

    @Query("SELECT * FROM templates WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): TemplateEntity?

    @Query("SELECT * FROM templates ORDER BY sortOrder ASC, id DESC")
    fun getAllFlow(): Flow<List<TemplateEntity>>

    @Transaction
    @Query("SELECT * FROM templates ORDER BY sortOrder ASC, id DESC")
    fun getAllWithExercisesFlow(): Flow<List<TemplateWithExercises>>

    @Transaction
    @Query("SELECT * FROM templates ORDER BY sortOrder ASC, id DESC")
    suspend fun getAllWithExercises(): List<TemplateWithExercises>

    @Transaction
    @Query("SELECT * FROM templates WHERE id = :id LIMIT 1")
    suspend fun getWithExercisesById(id: Long): TemplateWithExercises?

    @Transaction
    @Query("SELECT * FROM templates WHERE id = :id LIMIT 1")
    fun getWithExercisesByIdFlow(id: Long): Flow<TemplateWithExercises?>

    @Query("DELETE FROM templates")
    suspend fun deleteAll()
}
