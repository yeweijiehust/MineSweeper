package com.example.minesweeper.presentation.game

import androidx.lifecycle.ViewModel
import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameStatus
import com.example.minesweeper.domain.usecase.CheckGameStatusUseCase
import com.example.minesweeper.domain.usecase.GenerateBoardUseCase
import com.example.minesweeper.domain.usecase.RevealCellUseCase
import com.example.minesweeper.domain.usecase.ToggleFlagUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val generateBoardUseCase: GenerateBoardUseCase,
    private val revealCellUseCase: RevealCellUseCase,
    private val toggleFlagUseCase: ToggleFlagUseCase,
    private val checkGameStatusUseCase: CheckGameStatusUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        GameState(
            board = createEmptyBoard(GameMode.BEGINNER.width, GameMode.BEGINNER.height)
        )
    )
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var isFirstClick = true

    fun onCellClicked(x: Int, y: Int) {
        val currentState = _state.value
        if (currentState.status != GameStatus.ONGOING) return

        var currentBoard = currentState.board

        if (isFirstClick) {
            currentBoard = generateBoardUseCase(
                width = currentState.mode.width,
                height = currentState.mode.height,
                mineCount = currentState.mode.mineCount,
                safeX = x,
                safeY = y
            )
            isFirstClick = false
        }

        val revealedBoard = revealCellUseCase(currentBoard, x, y)
        val newStatus = checkGameStatusUseCase(revealedBoard)

        _state.value = currentState.copy(
            board = revealedBoard,
            status = newStatus
        )
    }

    fun onCellLongPressed(x: Int, y: Int) {
        val currentState = _state.value
        if (currentState.status != GameStatus.ONGOING) return

        val newBoard = toggleFlagUseCase(currentState.board, x, y)
        val flagsPlaced = newBoard.cells.flatten().count { it.isFlagged }

        _state.value = currentState.copy(
            board = newBoard,
            flagsPlaced = flagsPlaced
        )
    }

    fun onDifficultyChanged(mode: GameMode) {
        isFirstClick = true
        _state.value = GameState(
            board = createEmptyBoard(mode.width, mode.height),
            mode = mode
        )
    }

    fun onRestartClicked() {
        isFirstClick = true
        val currentMode = _state.value.mode
        _state.value = GameState(
            board = createEmptyBoard(currentMode.width, currentMode.height),
            mode = currentMode
        )
    }

    private fun createEmptyBoard(width: Int, height: Int): Board {
        val cells = List(height) { y ->
            List(width) { x ->
                Cell(x = x, y = y)
            }
        }
        return Board(width = width, height = height, cells = cells)
    }
}