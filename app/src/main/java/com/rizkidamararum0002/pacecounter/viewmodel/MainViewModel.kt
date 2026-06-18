package com.rizkidamararum0002.pacecounter.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizkidamararum0002.pacecounter.database.PaceDao
import com.rizkidamararum0002.pacecounter.model.PaceHistory
import com.rizkidamararum0002.pacecounter.model.RoutePost
import com.rizkidamararum0002.pacecounter.model.RunningRoute
import com.rizkidamararum0002.pacecounter.network.NoInternetException
import com.rizkidamararum0002.pacecounter.network.RoutePostService
import com.rizkidamararum0002.pacecounter.network.RunningRouteService
import com.rizkidamararum0002.pacecounter.util.AuthSession
import com.rizkidamararum0002.pacecounter.util.SettingsPreferences
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RunningRouteUiState(
    val isLoading: Boolean = false,
    val items: List<RunningRoute> = emptyList(),
    val isOffline: Boolean = false,
    val hasError: Boolean = false
)

data class RoutePostRequestState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val isNoInternet: Boolean = false,
    val hasError: Boolean = false
)

class MainViewModel(
    private val paceDao: PaceDao,
    private val preferences: SettingsPreferences,
    private val runningRouteService: RunningRouteService = RunningRouteService(),
    private val routePostService: RoutePostService = RoutePostService()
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

    private val _runningRoutes = MutableStateFlow(RunningRouteUiState())
    val runningRoutes: StateFlow<RunningRouteUiState> = _runningRoutes.asStateFlow()

    private val _routePostRequestState = MutableStateFlow(RoutePostRequestState())
    val routePostRequestState: StateFlow<RoutePostRequestState> = _routePostRequestState.asStateFlow()

    fun getRoutePosts(ownerEmail: String): Flow<List<RoutePost>> {
        return paceDao.getRoutePosts(ownerEmail)
    }

    fun loadBandungRunningRoutes(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val cachedRoutes = paceDao.getCachedRunningRoutes()
            _runningRoutes.value = RunningRouteUiState(
                isLoading = cachedRoutes.isEmpty(),
                items = cachedRoutes
            )

            try {
                val items = runningRouteService.getBandungRoutes(context.applicationContext)
                paceDao.clearRunningRoutes()
                paceDao.insertRunningRoutes(items)
                _runningRoutes.value = RunningRouteUiState(
                    items = items,
                    isOffline = !routePostService.hasInternet(context.applicationContext),
                    hasError = items.isEmpty()
                )
            } catch (_: NoInternetException) {
                _runningRoutes.value = RunningRouteUiState(
                    items = cachedRoutes,
                    isOffline = true,
                    hasError = cachedRoutes.isEmpty()
                )
            } catch (_: RuntimeException) {
                _runningRoutes.value = RunningRouteUiState(
                    items = cachedRoutes,
                    isOffline = !routePostService.hasInternet(context.applicationContext),
                    hasError = cachedRoutes.isEmpty()
                )
            }
        }
    }

    fun login(name: String, email: String, avatarUrl: String, idToken: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val generatedName = name.ifBlank {
                email.substringBefore("@").replaceFirstChar { char -> char.uppercase() }
            }
            preferences.saveAuthSession(generatedName, email, avatarUrl, idToken)
        }
    }

    fun submitRoutePost(
        context: Context,
        ownerEmail: String,
        note: String,
        distanceKm: Double,
        startPoint: String,
        city: String,
        imageUri: Uri
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _routePostRequestState.value = RoutePostRequestState(isLoading = true)

            try {
                routePostService.uploadPost(context.applicationContext)
                val savedImageUri = copyImageToAppStorage(context.applicationContext, imageUri)
                paceDao.insertRoutePost(
                    RoutePost(
                        ownerEmail = ownerEmail,
                        note = note.trim(),
                        distanceKm = distanceKm,
                        startPoint = startPoint.trim(),
                        city = city.trim(),
                        imageUri = savedImageUri
                    )
                )
                _routePostRequestState.value = RoutePostRequestState(isSuccess = true)
            } catch (_: NoInternetException) {
                _routePostRequestState.value = RoutePostRequestState(isNoInternet = true)
            } catch (_: RuntimeException) {
                _routePostRequestState.value = RoutePostRequestState(hasError = true)
            }
        }
    }

    fun updateRoutePost(
        context: Context,
        post: RoutePost,
        note: String,
        distanceKm: Double,
        startPoint: String,
        city: String,
        imageUri: Uri?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _routePostRequestState.value = RoutePostRequestState(isLoading = true)

            try {
                routePostService.uploadPost(context.applicationContext)
                val savedImageUri = imageUri?.let {
                    copyImageToAppStorage(context.applicationContext, it)
                } ?: post.imageUri
                paceDao.updateRoutePost(
                    post.copy(
                        note = note.trim(),
                        distanceKm = distanceKm,
                        startPoint = startPoint.trim(),
                        city = city.trim(),
                        imageUri = savedImageUri
                    )
                )
                _routePostRequestState.value = RoutePostRequestState(isSuccess = true)
            } catch (_: NoInternetException) {
                _routePostRequestState.value = RoutePostRequestState(isNoInternet = true)
            } catch (_: RuntimeException) {
                _routePostRequestState.value = RoutePostRequestState(hasError = true)
            }
        }
    }

    fun deleteRoutePost(context: Context, post: RoutePost) {
        viewModelScope.launch(Dispatchers.IO) {
            _routePostRequestState.value = RoutePostRequestState(isLoading = true)

            try {
                routePostService.deletePost(context.applicationContext)
                paceDao.deleteRoutePost(post)
                _routePostRequestState.value = RoutePostRequestState(isSuccess = true)
            } catch (_: NoInternetException) {
                _routePostRequestState.value = RoutePostRequestState(isNoInternet = true)
            } catch (_: RuntimeException) {
                _routePostRequestState.value = RoutePostRequestState(hasError = true)
            }
        }
    }

    fun clearRoutePostRequestState() {
        _routePostRequestState.value = RoutePostRequestState()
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

    private fun copyImageToAppStorage(context: Context, imageUri: Uri): String {
        val directory = File(context.filesDir, "route_posts")
        if (!directory.exists()) directory.mkdirs()

        val destination = File(directory, "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(imageUri).use { input ->
            destination.outputStream().use { output ->
                requireNotNull(input).copyTo(output)
            }
        }
        return Uri.fromFile(destination).toString()
    }
}
