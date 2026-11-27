package com.strength.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.strength.app.data.local.entity.WorkoutSessionEntity
import com.strength.app.data.local.relation.WorkoutSessionWithSets
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: WorkoutSessionEntity): Long

    @Update
    suspend fun update(session: WorkoutSessionEntity)

    @Delete
    suspend fun delete(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM workout_sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE id = :id LIMIT 1")
    fun getByIdFlow(id: Long): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NULL LIMIT 1")
    suspend fun getActiveSession(): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NULL LIMIT 1")
    fun getActiveSessionFlow(): Flow<WorkoutSessionEntity?>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NULL LIMIT 1")
    fun getActiveSessionWithSetsFlow(): Flow<WorkoutSessionWithSets?>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NULL LIMIT 1")
    suspend fun getActiveSessionWithSets(): WorkoutSessionWithSets?

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NOT NULL ORDER BY finishedAt DESC")
    fun getFinishedSessionsWithSetsFlow(): Flow<List<WorkoutSessionWithSets>>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NOT NULL ORDER BY finishedAt DESC")
    suspend fun getAllFinishedSessionsWithSets(): List<WorkoutSessionWithSets>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionWithSetsById(id: Long): WorkoutSessionWithSets?

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :id LIMIT 1")
    fun getSessionWithSetsByIdFlow(id: Long): Flow<WorkoutSessionWithSets?>

    @Query("""
        SELECT * FROM workout_sessions 
        WHERE templateId = :templateId AND finishedAt IS NOT NULL 
        ORDER BY finishedAt DESC 
        LIMIT 1
    """)
    suspend fun getLastFinishedSessionForTemplate(templateId: Long): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE name = :name AND startedAt = :startedAt LIMIT 1")
    suspend fun getByNameAndStartedAt(name: String, startedAt: Long): WorkoutSessionEntity?

    @Query("DELETE FROM workout_sessions")
    suspend fun deleteAll()
}
