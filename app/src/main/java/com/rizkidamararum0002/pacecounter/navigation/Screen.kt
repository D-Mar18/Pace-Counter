package com.rizkidamararum0002.pacecounter.navigation

sealed class Screen(val route: String) {
    data object Main : Screen("main_screen")
    data object Profile : Screen("profile_screen")
    data object RunningRoute : Screen("running_route_screen")
    data object About : Screen("about_screen")
    data object History : Screen("history_screen")
    data object EditHistory : Screen("edit_history_screen")
    data object RecycleBin : Screen("recycle_bin_screen")
}

const val HISTORY_ID = "historyId"
