package com.strength.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

enum class AppThemeMode(val label: String) {
    LIGHT("Claro"),
    DARK("Oscuro"),
    SYSTEM("Sistema");

    companion object {
        fun fromName(raw: String?): AppThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val quickWeightIncrement: Double = 2.5,
    val defaultRestSeconds: Int = 120,
    val keepScreenOn: Boolean = true,
    val soundVibrationEnabled: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val QUICK_WEIGHT_INCREMENT = doublePreferencesKey("quick_weight_increment")
        val DEFAULT_REST_SECONDS = intPreferencesKey("default_rest_seconds")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val SOUND_VIBRATION_ENABLED = booleanPreferencesKey("sound_vibration_enabled")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { preferences ->
        UserPreferences(
            themeMode = AppThemeMode.fromName(preferences[PreferencesKeys.THEME_MODE]),
            quickWeightIncrement = preferences[PreferencesKeys.QUICK_WEIGHT_INCREMENT] ?: 2.5,
            defaultRestSeconds = preferences[PreferencesKeys.DEFAULT_REST_SECONDS] ?: 120,
            keepScreenOn = preferences[PreferencesKeys.KEEP_SCREEN_ON] ?: true,
            soundVibrationEnabled = preferences[PreferencesKeys.SOUND_VIBRATION_ENABLED] ?: true
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode.name
        }
    }

    suspend fun setQuickWeightIncrement(increment: Double) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.QUICK_WEIGHT_INCREMENT] = increment
        }
    }

    suspend fun setDefaultRestSeconds(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DEFAULT_REST_SECONDS] = seconds
        }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEEP_SCREEN_ON] = enabled
        }
    }

    suspend fun setSoundVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_VIBRATION_ENABLED] = enabled
        }
    }
}
