package com.example.minesweeper.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.presentation.auth.AuthViewModel
import com.example.minesweeper.presentation.auth.LoginScreen
import com.example.minesweeper.presentation.game.GameScreen
import com.example.minesweeper.presentation.game.GameViewModel
import com.example.minesweeper.presentation.history.HistoryScreen
import com.example.minesweeper.presentation.history.HistoryViewModel
import com.example.minesweeper.presentation.leaderboard.LeaderboardScreen
import com.example.minesweeper.presentation.leaderboard.LeaderboardViewModel
import com.example.minesweeper.presentation.register.RegisterScreen
import com.example.minesweeper.presentation.register.RegisterViewModel
import com.example.minesweeper.presentation.settings.SettingsScreen
import com.example.minesweeper.presentation.settings.SettingsViewModel
import com.example.minesweeper.presentation.store.StoreScreen
import com.example.minesweeper.presentation.store.StoreViewModel
import com.example.minesweeper.presentation.helper.HelperScreen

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
                onSettingsClicked = { navController.navigate(Screen.Settings.route) },
                onItemClicked = viewModel::onItemClicked,
                onDismissGameOverDialog = viewModel::onDismissGameOverDialog
            )
        }

        composable(route = Screen.Settings.route) {
            val viewModel: SettingsViewModel = hiltViewModel()
            val currentUser by viewModel.currentUser.collectAsState(initial = null)
            val currentLanguage by viewModel.currentLanguage.collectAsState(initial = AppLanguage.ENGLISH)
            val isBgmEnabled by viewModel.isBgmEnabled.collectAsState(initial = true)
            val isSfxEnabled by viewModel.isSfxEnabled.collectAsState(initial = true)

            SettingsScreen(
                currentUser = currentUser,
                currentLanguage = currentLanguage,
                isBgmEnabled = isBgmEnabled,
                isSfxEnabled = isSfxEnabled,
                uiEvent = viewModel.uiEvent,
                onBackClicked = { navController.popBackStack() },
                onLoginClicked = { navController.navigate(Screen.Login.route) },
                onLogoutClicked = viewModel::onLogoutClicked,
                onHistoryClicked = { navController.navigate(Screen.History.route) },
                onLeaderboardClicked = { navController.navigate(Screen.Leaderboard.route) },
                onCheckInClicked = viewModel::onCheckInClicked,
                onStoreClicked = { navController.navigate(Screen.Store.route) },
                onHelperClicked = { navController.navigate(Screen.Helper.route) },
                onLanguageSelected = viewModel::onLanguageSelected,
                onToggleBgm = viewModel::onToggleBgm,
                onToggleSfx = viewModel::onToggleSfx
            )
        }

        composable(route = Screen.Helper.route) {
            HelperScreen(
                onBackClicked = { navController.popBackStack() }
            )
        }

        composable(route = Screen.Store.route) {
            val viewModel: StoreViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()

            StoreScreen(
                state = state,
                uiEvent = viewModel.uiEvent,
                onPurchaseClicked = viewModel::onPurchaseClicked,
                onBackClicked = { navController.popBackStack() }
            )
        }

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
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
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

        composable(route = Screen.Register.route) {
            val viewModel: RegisterViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()
            val currentUser by viewModel.currentUser.collectAsState(initial = null)

            LaunchedEffect(currentUser) {
                if (currentUser != null) {
                    navController.navigate(Screen.Game.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }

            RegisterScreen(
                state = state,
                onRegisterClicked = viewModel::register,
                onBackClicked = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Screen.Game.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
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