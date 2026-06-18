package com.rizkidamararum0002.pacecounter.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class AuthSession(
    val isLoggedIn: Boolean = false,
    val name: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val idToken: String = ""
)

class SettingsPreferences(private val context: Context) {
    companion object {
        private val IS_GRID_VIEW = booleanPreferencesKey("is_grid_view")
        private val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val PROFILE_NAME = stringPreferencesKey("profile_name")
        private val PROFILE_EMAIL = stringPreferencesKey("profile_email")
        private val PROFILE_AVATAR_URL = stringPreferencesKey("profile_avatar_url")
        private val PROFILE_ID_TOKEN = stringPreferencesKey("profile_id_token")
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

    fun getAuthSession(): Flow<AuthSession> {
        return context.dataStore.data.map { preferences ->
            AuthSession(
                isLoggedIn = preferences[IS_LOGGED_IN] ?: false,
                name = preferences[PROFILE_NAME] ?: "",
                email = preferences[PROFILE_EMAIL] ?: "",
                avatarUrl = preferences[PROFILE_AVATAR_URL] ?: "",
                idToken = preferences[PROFILE_ID_TOKEN] ?: ""
            )
        }
    }

    suspend fun saveAuthSession(name: String, email: String, avatarUrl: String, idToken: String) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[PROFILE_NAME] = name
            preferences[PROFILE_EMAIL] = email
            preferences[PROFILE_AVATAR_URL] = avatarUrl
            preferences[PROFILE_ID_TOKEN] = idToken
        }
    }

    suspend fun clearAuthSession() {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences.remove(PROFILE_NAME)
            preferences.remove(PROFILE_EMAIL)
            preferences.remove(PROFILE_AVATAR_URL)
            preferences.remove(PROFILE_ID_TOKEN)
        }
    }
}
