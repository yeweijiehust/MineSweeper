package com.example.minesweeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.minesweeper.presentation.game.GameScreen
import com.example.minesweeper.presentation.game.GameViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: GameViewModel = hiltViewModel()
            val state by viewModel.state.collectAsState()

            GameScreen(
                state = state,
                onCellClicked = viewModel::onCellClicked,
                onCellLongPressed = viewModel::onCellLongPressed,
                onRestartClicked = viewModel::onRestartClicked,
                onDifficultyChanged = viewModel::onDifficultyChanged
            )
        }
    }
}