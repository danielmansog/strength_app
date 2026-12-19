package com.strength.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.strength.app.data.json.BackupPayload
import com.strength.app.data.json.ImportMode
import com.strength.app.data.json.ImportSummary
import com.strength.app.data.json.JsonBackupManager
import com.strength.app.data.local.AppDatabase
import com.strength.app.data.preferences.AppThemeMode
import com.strength.app.data.preferences.UserPreferences
import com.strength.app.data.preferences.UserPreferencesRepository
import com.strength.app.data.repository.ExerciseRepository
import com.strength.app.data.repository.TemplateRepository
import com.strength.app.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val database: AppDatabase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val exerciseRepository: ExerciseRepository,
    private val templateRepository: TemplateRepository,
    private val workoutRepository: WorkoutRepository,
    private val jsonBackupManager: JsonBackupManager
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> =
        userPreferencesRepository.userPreferencesFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserPreferences())

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.setThemeMode(mode)
        }
    }

    fun setQuickWeightIncrement(increment: Double) {
        viewModelScope.launch {
            userPreferencesRepository.setQuickWeightIncrement(increment)
        }
    }

    fun setDefaultRestSeconds(seconds: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setDefaultRestSeconds(seconds)
        }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setKeepScreenOn(enabled)
        }
    }

    fun setSoundVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setSoundVibrationEnabled(enabled)
        }
    }

    suspend fun getExportTemplatesJson(): String {
        val templates = templateRepository.getAllWithExercises()
        val exercises = exerciseRepository.getAll()
        return jsonBackupManager.exportTemplatesJson(templates, exercises)
    }

    suspend fun getExportFullBackupJson(): String {
        val exercises = exerciseRepository.getAll()
        val templates = templateRepository.getAllWithExercises()
        val sessions = workoutRepository.getAllFinishedSessionsWithSets()
        return jsonBackupManager.exportFullBackupJson(exercises, templates, sessions)
    }

    fun parseImportJson(content: String): Result<BackupPayload> {
        return jsonBackupManager.parseAndValidate(content)
    }

    suspend fun executeImport(payload: BackupPayload, mode: ImportMode): Result<ImportSummary> {
        return jsonBackupManager.importPayload(database, payload, mode)
    }
}
