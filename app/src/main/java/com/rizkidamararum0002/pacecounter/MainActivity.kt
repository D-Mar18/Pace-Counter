package com.rizkidamararum0002.pacecounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizkidamararum0002.pacecounter.database.PaceDb
import com.rizkidamararum0002.pacecounter.navigation.SetupNavGraph
import com.rizkidamararum0002.pacecounter.ui.screen.LoginScreen
import com.rizkidamararum0002.pacecounter.ui.theme.PaceCounterTheme
import com.rizkidamararum0002.pacecounter.util.SettingsPreferences
import com.rizkidamararum0002.pacecounter.util.ViewModelFactory
import com.rizkidamararum0002.pacecounter.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val database = PaceDb.getInstance(applicationContext)
            val preferences = SettingsPreferences(applicationContext)
            val factory = ViewModelFactory(database.dao, preferences)
            val viewModel: MainViewModel = viewModel(factory = factory)

            val isDarkMode by viewModel.isDarkMode.collectAsState()
            val authSession by viewModel.authSession.collectAsState()

            PaceCounterTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (authSession.isLoggedIn) {
                        SetupNavGraph(
                            authSession = authSession,
                            isDarkMode = isDarkMode,
                            onLogout = viewModel::logout
                        )
                    } else {
                        LoginScreen(onLogin = viewModel::login)
                    }
                }
            }
        }
    }
}
