package com.example.minesweeper.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.minesweeper.presentation.auth.AuthViewModel
import com.example.minesweeper.presentation.auth.LoginScreen
import com.example.minesweeper.presentation.game.GameScreen
import com.example.minesweeper.presentation.game.GameViewModel
import com.example.minesweeper.presentation.history.HistoryScreen
import com.example.minesweeper.presentation.history.HistoryViewModel
import com.example.minesweeper.presentation.leaderboard.LeaderboardScreen
import com.example.minesweeper.presentation.leaderboard.LeaderboardViewModel

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(route = Screen.Login.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()
            val currentUser by viewModel.currentUser.collectAsState(initial = null)

            LaunchedEffect(currentUser) {
                if (currentUser != null) {
                    navController.navigate(Screen.Game.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                state = state,
                onLoginClicked = viewModel::login,
                onGuestClicked = {
                    navController.navigate(Screen.Game.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Game.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.Game.route) {
            val viewModel: GameViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()

            GameScreen(
                state = state,
                onCellClicked = viewModel::onCellClicked,
                onCellLongPressed = viewModel::onCellLongPressed,
                onRestartClicked = viewModel::onRestartClicked,
                onDifficultyChanged = viewModel::onDifficultyChanged,
                onHistoryClicked = { navController.navigate(Screen.History.route) },
                onLeaderboardClicked = { navController.navigate(Screen.Leaderboard.route) },
                onLogoutClicked = {
                    viewModel.onLogoutClicked()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0)
                    }
                }
            )
        }

        composable(route = Screen.History.route) {
            val viewModel: HistoryViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()

            HistoryScreen(
                state = state,
                onBackClicked = { navController.popBackStack() }
            )
        }

        composable(route = Screen.Leaderboard.route) {
            val viewModel: LeaderboardViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()

            LeaderboardScreen(
                state = state,
                onFetchLeaderboard = viewModel::fetchLeaderboard,
                onBackClicked = { navController.popBackStack() }
            )
        }
    }
}