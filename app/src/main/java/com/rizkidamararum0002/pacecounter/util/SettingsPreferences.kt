package com.rizkidamararum0002.pacecounter.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsPreferences(private val context: Context) {
    companion object {
        private val IS_GRID_VIEW = booleanPreferencesKey("is_grid_view")
        private val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    }

    fun getLayoutPreference(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[IS_GRID_VIEW] ?: false
        }
    }

    suspend fun saveLayout(isGridView: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_GRID_VIEW] = isGridView
        }
    }

    fun getThemePreference(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[IS_DARK_MODE] ?: false
        }
    }

    suspend fun saveTheme(isDarkMode: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_DARK_MODE] = isDarkMode
        }
    }
}