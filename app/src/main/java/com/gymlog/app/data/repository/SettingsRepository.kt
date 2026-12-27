package com.gymlog.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gymlog_settings")

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

data class AppSettings(
    val defaultRestSeconds: Int = 90,
    val keepScreenAwake: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val autoStartRestTimer: Boolean = true
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DEFAULT_REST_SECONDS = intPreferencesKey("default_rest_seconds")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_START_REST = booleanPreferencesKey("auto_start_rest")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            defaultRestSeconds = prefs[Keys.DEFAULT_REST_SECONDS] ?: 90,
            keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.DARK,
            autoStartRestTimer = prefs[Keys.AUTO_START_REST] ?: true
        )
    }

    suspend fun setDefaultRestSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_REST_SECONDS] = seconds.coerceIn(15, 600) }
    }

    suspend fun setKeepScreenAwake(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAutoStartRestTimer(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_START_REST] = enabled }
    }
}
