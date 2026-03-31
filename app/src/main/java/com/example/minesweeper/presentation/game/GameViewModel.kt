package com.example.minesweeper.presentation.game

import androidx.lifecycle.ViewModel
import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell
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
            board = createEmptyBoard(9, 9)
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
                width = currentBoard.width,
                height = currentBoard.height,
                mineCount = 10,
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

    private fun createEmptyBoard(width: Int, height: Int): Board {
        val cells = List(height) { y ->
            List(width) { x ->
                Cell(x = x, y = y)
            }
        }
        return Board(width = width, height = height, cells = cells)
    }
}