package com.strength.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.entity.TemplateExerciseEntity

data class TemplateExerciseDetail(
    @Embedded
    val templateExercise: TemplateExerciseEntity,
    @Relation(
        parentColumn = "exerciseId",
        entityColumn = "id"
    )
    val exercise: ExerciseEntity
)
