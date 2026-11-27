package com.strength.app.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {

    @Serializable
    data object Train : Screen

    @Serializable
    data object History : Screen

    @Serializable
    data object Progress : Screen

    @Serializable
    data object Settings : Screen

    @Serializable
    data class ActiveWorkout(val sessionId: Long) : Screen

    @Serializable
    data class SessionDetail(val sessionId: Long) : Screen

    @Serializable
    data class TemplateEditor(val templateId: Long = 0L) : Screen

    @Serializable
    data object ExerciseCatalog : Screen

    @Serializable
    data class ExerciseDetail(val exerciseId: Long) : Screen
}
