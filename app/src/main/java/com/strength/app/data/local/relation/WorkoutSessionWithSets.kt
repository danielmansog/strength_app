package com.strength.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.strength.app.data.local.entity.WorkoutSessionEntity
import com.strength.app.data.local.entity.WorkoutSetEntity

data class WorkoutSessionWithSets(
    @Embedded
    val session: WorkoutSessionEntity,
    @Relation(
        entity = WorkoutSetEntity::class,
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val setsWithExercise: List<WorkoutSetWithExercise>
)
