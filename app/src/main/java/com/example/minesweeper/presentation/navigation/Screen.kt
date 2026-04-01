package com.example.minesweeper.presentation.navigation

sealed class Screen(val route: String) {
    object Game : Screen("game")
    object Settings : Screen("settings")
    object Login : Screen("login")
    object History : Screen("history")
    object Leaderboard : Screen("leaderboard")
    object Store : Screen("store")
}