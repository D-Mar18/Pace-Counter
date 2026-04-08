package com.rizkidamararum0002.pacecounter.navigation

sealed class Screen(val route: String) {
    data object Main : Screen("main_screen")
    data object About : Screen("about_screen")
}