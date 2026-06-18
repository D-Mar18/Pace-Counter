package com.rizkidamararum0002.pacecounter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizkidamararum0002.pacecounter.database.PaceDao
import com.rizkidamararum0002.pacecounter.model.PaceHistory
import com.rizkidamararum0002.pacecounter.util.AuthSession
import com.rizkidamararum0002.pacecounter.util.SettingsPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val paceDao: PaceDao,
    private val preferences: SettingsPreferences
) : ViewModel() {

    val activeHistory: StateFlow<List<PaceHistory>> = paceDao.getAllActiveHistory().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val recycleBinHistory: StateFlow<List<PaceHistory>> = paceDao.getRecycleBinHistory().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val isGrid: StateFlow<Boolean> = preferences.getLayoutPreference().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val isDarkMode: StateFlow<Boolean> = preferences.getThemePreference().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val authSession: StateFlow<AuthSession> = preferences.getAuthSession().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AuthSession()
    )

    fun login(name: String, email: String, avatarUrl: String, idToken: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val generatedName = name.ifBlank {
                email.substringBefore("@").replaceFirstChar { char -> char.uppercase() }
            }
            preferences.saveAuthSession(generatedName, email, avatarUrl, idToken)
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            preferences.clearAuthSession()
        }
    }

    fun simpanHistory(jarak: Double, waktu: String, pace: String, mode: String, tanggal: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val parts = waktu.split(":")
            val mnt = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val dtk = parts.getOrNull(1)?.toIntOrNull() ?: 0

            val history = PaceHistory(
                jarak = jarak,
                menit = mnt,
                detik = dtk,
                pace = pace,
                mode = mode,
                tanggal = tanggal,
                isDeleted = false
            )
            paceDao.insertHistory(history)
        }
    }

    fun insertHistory(history: PaceHistory) {
        viewModelScope.launch(Dispatchers.IO) {
            paceDao.insertHistory(history)
        }
    }

    fun updateHistory(history: PaceHistory) {
        viewModelScope.launch(Dispatchers.IO) {
            paceDao.updateHistory(history)
        }
    }

    fun pindahkanKeRecycleBin(history: PaceHistory) {
        viewModelScope.launch(Dispatchers.IO) {
            paceDao.updateHistory(history.copy(isDeleted = true))
        }
    }

    fun puluhkanDariRecycleBin(history: PaceHistory) {
        viewModelScope.launch(Dispatchers.IO) {
            paceDao.updateHistory(history.copy(isDeleted = false))
        }
    }

    fun hapusPermanen(history: PaceHistory) {
        viewModelScope.launch(Dispatchers.IO) {
            paceDao.deleteHistoryPermanen(history)
        }
    }

    fun toggleLayout(isGrid: Boolean) {
        viewModelScope.launch(Dispatchers.Main) {
            preferences.saveLayout(isGrid)
        }
    }

    fun toggleTheme(isDark: Boolean) {
        viewModelScope.launch(Dispatchers.Main) {
            preferences.saveTheme(isDark)
        }
    }
}
