package com.example.minesweeper.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameRecord
import com.example.minesweeper.domain.model.GameStatus
import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.usecase.CheckGameStatusUseCase
import com.example.minesweeper.domain.usecase.ConsumeItemUseCase
import com.example.minesweeper.domain.usecase.GenerateBoardUseCase
import com.example.minesweeper.domain.usecase.ObserveInventoryUseCase
import com.example.minesweeper.domain.usecase.RevealCellUseCase
import com.example.minesweeper.domain.usecase.SaveGameRecordUseCase
import com.example.minesweeper.domain.usecase.ToggleFlagUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val generateBoardUseCase: GenerateBoardUseCase,
    private val revealCellUseCase: RevealCellUseCase,
    private val toggleFlagUseCase: ToggleFlagUseCase,
    private val checkGameStatusUseCase: CheckGameStatusUseCase,
    private val saveGameRecordUseCase: SaveGameRecordUseCase,
    private val observeInventoryUseCase: ObserveInventoryUseCase,
    private val consumeItemUseCase: ConsumeItemUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        GameState(
            board = createEmptyBoard(GameMode.BEGINNER.width, GameMode.BEGINNER.height)
        )
    )
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var isFirstClick = true
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            observeInventoryUseCase().collect { inventory ->
                _state.value = _state.value.copy(inventory = inventory)
            }
        }
    }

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
            startTimer()
        }

        val targetCell = currentBoard.cells[y][x]
        if (targetCell.isRevealed || targetCell.isFlagged) return

        // SCANNER ITEM LOGIC: Reveal cell safely
        if (currentState.isScannerActive) {
            val newBoard = if (targetCell.isMine) {
                toggleFlagUseCase(currentBoard, x, y)
            } else {
                revealCellUseCase(currentBoard, x, y)
            }
            val newStatus = checkGameStatusUseCase(newBoard)
            if (newStatus != GameStatus.ONGOING) {
                stopTimer()
                saveRecord(newStatus)
            }
            _state.value = currentState.copy(
                board = newBoard,
                isScannerActive = false,
                status = newStatus,
                flagsPlaced = newBoard.cells.flatten().count { it.isFlagged }
            )
            return
        }

        // SHIELD ITEM LOGIC: Protects from exactly one mine explosion
        if (currentState.isShieldActive && targetCell.isMine) {
            val newBoard = toggleFlagUseCase(currentBoard, x, y)
            _state.value = currentState.copy(
                board = newBoard,
                isShieldActive = false,
                flagsPlaced = newBoard.cells.flatten().count { it.isFlagged }
            )
            return
        }

        // NORMAL CLICK LOGIC
        val revealedBoard = revealCellUseCase(currentBoard, x, y)
        val newStatus = checkGameStatusUseCase(revealedBoard)

        if (newStatus != GameStatus.ONGOING) {
            stopTimer()
            saveRecord(newStatus)
        }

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

    fun onItemClicked(itemType: ItemType) {
        val currentState = _state.value
        if (currentState.status != GameStatus.ONGOING) return

        val ownedCount = currentState.inventory[itemType] ?: 0
        if (ownedCount > 0) {
            viewModelScope.launch {
                consumeItemUseCase(itemType)

                var shieldActive = currentState.isShieldActive
                var scannerActive = currentState.isScannerActive

                when (itemType) {
                    ItemType.SHIELD -> shieldActive = true
                    ItemType.SCANNER -> scannerActive = true
                }

                _state.value = _state.value.copy(
                    isShieldActive = shieldActive,
                    isScannerActive = scannerActive,
                    usedItem = true // Marks game as ineligible for Global Leaderboards
                )
            }
        }
    }

    fun onDifficultyChanged(mode: GameMode) {
        stopTimer()
        isFirstClick = true
        val currentInv = _state.value.inventory
        _state.value = GameState(
            board = createEmptyBoard(mode.width, mode.height),
            mode = mode,
            elapsedSeconds = 0,
            inventory = currentInv,
            isShieldActive = false,
            isScannerActive = false,
            usedItem = false
        )
    }

    fun onRestartClicked() {
        stopTimer()
        isFirstClick = true
        val currentMode = _state.value.mode
        val currentInv = _state.value.inventory
        _state.value = GameState(
            board = createEmptyBoard(currentMode.width, currentMode.height),
            mode = currentMode,
            elapsedSeconds = 0,
            inventory = currentInv,
            isShieldActive = false,
            isScannerActive = false,
            usedItem = false
        )
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _state.value = _state.value.copy(
                    elapsedSeconds = _state.value.elapsedSeconds + 1
                )
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    private fun saveRecord(status: GameStatus) {
        // As per requirements: Even if usedItem = true, we still save it locally.
        // It will only be excluded from Global Leaderboard uploads in the future.
        viewModelScope.launch {
            val record = GameRecord(
                dateTimestamp = System.currentTimeMillis(),
                durationSeconds = _state.value.elapsedSeconds,
                isWin = status == GameStatus.WON,
                difficulty = _state.value.mode
            )
            saveGameRecordUseCase(record)
        }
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