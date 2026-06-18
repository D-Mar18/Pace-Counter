package com.rizkidamararum0002.pacecounter.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rizkidamararum0002.pacecounter.ui.screen.*
import com.rizkidamararum0002.pacecounter.util.AuthSession

@Composable
fun SetupNavGraph(
    authSession: AuthSession,
    isDarkMode: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Main.route,
        modifier = modifier
    ) {
        composable(route = Screen.Main.route) {
            MainScreen(navController = navController)
        }
        composable(route = Screen.Profile.route) {
            ProfileScreen(
                navController = navController,
                authSession = authSession,
                isDarkMode = isDarkMode,
                onLogout = onLogout
            )
        }
        composable(route = Screen.RunningRoute.route) {
            RunningRouteScreen(
                navController = navController,
                authSession = authSession
            )
        }
        composable(route = Screen.About.route) {
            AboutScreen(navController = navController)
        }
        composable(route = Screen.History.route) {
            HistoryScreen(navController = navController)
        }
        composable(route = Screen.RecycleBin.route) {
            RecycleBinScreen(navController = navController)
        }
        composable(
            route = "${Screen.EditHistory.route}?$HISTORY_ID={$HISTORY_ID}",
            arguments = listOf(
                navArgument(HISTORY_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val historyId = backStackEntry.arguments?.getLong(HISTORY_ID) ?: -1L
            EditHistoryScreen(
                navController = navController,
                historyId = if (historyId != -1L) historyId else null
            )
        }
    }
}
