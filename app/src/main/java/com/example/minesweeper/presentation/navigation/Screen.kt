package com.example.minesweeper.presentation.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Game : Screen("game")
    object History : Screen("history")
    object Leaderboard : Screen("leaderboard")
}