package com.strength.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.local.relation.WorkoutSetWithExercise
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(set: WorkoutSetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sets: List<WorkoutSetEntity>): List<Long>

    @Update
    suspend fun update(set: WorkoutSetEntity)

    @Delete
    suspend fun delete(set: WorkoutSetEntity)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM workout_sets WHERE sessionId = :sessionId")
    suspend fun deleteBySessionId(sessionId: Long)

    @Query("DELETE FROM workout_sets WHERE sessionId = :sessionId AND exerciseId = :exerciseId")
    suspend fun deleteExerciseFromSession(sessionId: Long, exerciseId: Long)

    @Transaction
    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY exerciseOrder ASC, setOrder ASC")
    fun getSetsForSessionFlow(sessionId: Long): Flow<List<WorkoutSetWithExercise>>

    @Transaction
    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY exerciseOrder ASC, setOrder ASC")
    suspend fun getSetsForSession(sessionId: Long): List<WorkoutSetWithExercise>

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId AND exerciseId = :exerciseId ORDER BY setOrder ASC")
    suspend fun getSetsForExerciseInSession(sessionId: Long, exerciseId: Long): List<WorkoutSetEntity>

    @Query("""
        SELECT ws.* FROM workout_sets ws
        INNER JOIN workout_sessions s ON ws.sessionId = s.id
        WHERE ws.exerciseId = :exerciseId
          AND ws.sessionId != :currentSessionId
          AND s.finishedAt IS NOT NULL
          AND ws.isCompleted = 1
          AND s.finishedAt = (
              SELECT MAX(s2.finishedAt)
              FROM workout_sessions s2
              INNER JOIN workout_sets ws2 ON ws2.sessionId = s2.id
              WHERE ws2.exerciseId = :exerciseId
                AND s2.id != :currentSessionId
                AND s2.finishedAt IS NOT NULL
                AND ws2.isCompleted = 1
          )
        ORDER BY ws.setOrder ASC
    """)
    suspend fun getLastCompletedSetsForExercise(exerciseId: Long, currentSessionId: Long): List<WorkoutSetEntity>

    @Query("""
        SELECT ws.* FROM workout_sets ws
        INNER JOIN workout_sessions s ON ws.sessionId = s.id
        WHERE ws.exerciseId = :exerciseId
          AND s.finishedAt IS NOT NULL
          AND ws.isCompleted = 1
        ORDER BY s.finishedAt ASC, ws.setOrder ASC
    """)
    suspend fun getAllCompletedSetsForExercise(exerciseId: Long): List<WorkoutSetEntity>

    @Query("""
        SELECT ws.* FROM workout_sets ws
        INNER JOIN workout_sessions s ON ws.sessionId = s.id
        WHERE ws.exerciseId = :exerciseId
          AND s.finishedAt IS NOT NULL
          AND ws.isCompleted = 1
          AND ws.isWarmup = 0
        ORDER BY s.finishedAt ASC, ws.setOrder ASC
    """)
    suspend fun getAllCompletedEffectiveSetsForExercise(exerciseId: Long): List<WorkoutSetEntity>

    @Query("DELETE FROM workout_sets")
    suspend fun deleteAll()
}
