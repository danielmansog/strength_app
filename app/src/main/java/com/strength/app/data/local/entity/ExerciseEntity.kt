package com.strength.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.strength.app.data.local.model.MuscleGroup

@Entity(
    tableName = "exercises",
    indices = [
        Index(value = ["normalizedName"], unique = true)
    ]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val normalizedName: String = normalize(name),
    val muscleGroup: MuscleGroup = MuscleGroup.OTHER,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        fun normalize(name: String): String = name.trim().lowercase()
    }
}
