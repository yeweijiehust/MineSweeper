package com.example.minesweeper.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
        startDestination = Screen.Game.route
    ) {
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
                onLeaderboardClicked = { navController.navigate(Screen.Leaderboard.route) }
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