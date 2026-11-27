package com.strength.app.di

import android.content.Context
import com.strength.app.data.json.JsonBackupManager
import com.strength.app.data.local.AppDatabase
import com.strength.app.data.preferences.UserPreferencesRepository
import com.strength.app.data.repository.ExerciseRepository
import com.strength.app.data.repository.TemplateRepository
import com.strength.app.data.repository.WorkoutRepository

class AppContainer(private val context: Context) {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    val exerciseRepository: ExerciseRepository by lazy {
        ExerciseRepository(database.exerciseDao())
    }

    val templateRepository: TemplateRepository by lazy {
        TemplateRepository(database)
    }

    val workoutRepository: WorkoutRepository by lazy {
        WorkoutRepository(database)
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }

    val jsonBackupManager: JsonBackupManager by lazy {
        JsonBackupManager()
    }
}
