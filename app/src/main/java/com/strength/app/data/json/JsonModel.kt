package com.strength.app.data.json

import kotlinx.serialization.Serializable

@Serializable
data class BackupPayload(
    val schemaVersion: Int = 1,
    val type: String,
    val exportedAt: String,
    val exercises: List<JsonExercise> = emptyList(),
    val templates: List<JsonTemplate> = emptyList(),
    val sessions: List<JsonSession> = emptyList()
)

@Serializable
data class JsonExercise(
    val name: String,
    val muscleGroup: String = "OTHER",
    val isArchived: Boolean = false
)

@Serializable
data class JsonTemplate(
    val name: String,
    val sortOrder: Int = 0,
    val exercises: List<JsonTemplateExercise> = emptyList()
)

@Serializable
data class JsonTemplateExercise(
    val name: String,
    val muscleGroup: String = "OTHER",
    val restSeconds: Int = 120,
    val targetSets: Int = 3,
    val targetRepsMin: Int = 8,
    val targetRepsMax: Int = 12
)

@Serializable
data class JsonSession(
    val name: String,
    val templateName: String? = null,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val notes: String = "",
    val sets: List<JsonWorkoutSet> = emptyList()
)

@Serializable
data class JsonWorkoutSet(
    val exerciseName: String,
    val muscleGroup: String = "OTHER",
    val exerciseOrder: Int = 0,
    val setOrder: Int = 1,
    val weightKg: Double,
    val reps: Int,
    val isWarmup: Boolean = false,
    val isCompleted: Boolean = true,
    val completedAt: Long? = null,
    val rpe: Float? = null
)

enum class ImportMode {
    MERGE,
    REPLACE
}

data class ImportSummary(
    val type: String,
    val exerciseCount: Int,
    val templateCount: Int,
    val sessionCount: Int
)
