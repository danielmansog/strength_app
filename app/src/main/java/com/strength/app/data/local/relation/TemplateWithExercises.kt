package com.strength.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.strength.app.data.local.entity.TemplateEntity
import com.strength.app.data.local.entity.TemplateExerciseEntity

data class TemplateWithExercises(
    @Embedded
    val template: TemplateEntity,
    @Relation(
        entity = TemplateExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "templateId"
    )
    val exercises: List<TemplateExerciseDetail>
)
