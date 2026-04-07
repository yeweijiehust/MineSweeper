package com.example.minesweeper.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minesweeper.domain.audio.AudioController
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
import com.example.minesweeper.domain.usecase.SubmitLeaderboardScoreUseCase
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
    observeInventoryUseCase: ObserveInventoryUseCase,
    private val consumeItemUseCase: ConsumeItemUseCase,
    private val audioController: AudioController,
    private val submitLeaderboardScoreUseCase: SubmitLeaderboardScoreUseCase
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

        if (currentState.isScannerActive) {
            audioController.playClick()
            val newBoard = if (targetCell.isMine) {
                toggleFlagUseCase(currentBoard, x, y)
            } else {
                revealCellUseCase(currentBoard, x, y)
            }
            processBoardUpdate(currentState.copy(isScannerActive = false), newBoard)
            return
        }

        if (currentState.isShieldActive && targetCell.isMine) {
            audioController.playExplosion()
            val newBoard = toggleFlagUseCase(currentBoard, x, y)
            _state.value = currentState.copy(
                board = newBoard,
                isShieldActive = false,
                flagsPlaced = newBoard.cells.flatten().count { it.isFlagged }
            )
            return
        }

        val revealedBoard = revealCellUseCase(currentBoard, x, y)
        processBoardUpdate(currentState, revealedBoard)
    }

    private fun processBoardUpdate(currentState: GameState, newBoard: Board) {
        var finalBoard = newBoard
        val newStatus = checkGameStatusUseCase(finalBoard)

        if (newStatus == GameStatus.WON) {
            audioController.playWin()
            val flaggedCells = finalBoard.cells.map { row ->
                row.map { cell ->
                    if (cell.isMine && !cell.isFlagged) cell.copy(isFlagged = true) else cell
                }
            }
            finalBoard = finalBoard.copy(cells = flaggedCells)
        } else if (newStatus == GameStatus.LOST) {
            audioController.playExplosion()
        } else {
            audioController.playClick()
        }

        val isGameOver = newStatus != GameStatus.ONGOING

        if (isGameOver) {
            stopTimer()
            saveRecord(newStatus)
        }

        _state.value = currentState.copy(
            board = finalBoard,
            status = newStatus,
            isGameOverDialogVisible = isGameOver,
            flagsPlaced = finalBoard.cells.flatten().count { it.isFlagged }
        )
    }

    fun onCellLongPressed(x: Int, y: Int) {
        val currentState = _state.value
        if (currentState.status != GameStatus.ONGOING) return

        audioController.playFlag()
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
                audioController.playClick()

                var shieldActive = currentState.isShieldActive
                var scannerActive = currentState.isScannerActive

                when (itemType) {
                    ItemType.SHIELD -> shieldActive = true
                    ItemType.SCANNER -> scannerActive = true
                }

                _state.value = _state.value.copy(
                    isShieldActive = shieldActive,
                    isScannerActive = scannerActive,
                    usedItem = true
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
            usedItem = false,
            isGameOverDialogVisible = false
        )
    }

    fun onRestartClicked() {
        audioController.playClick()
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
            usedItem = false,
            isGameOverDialogVisible = false
        )
    }

    fun onDismissGameOverDialog() {
        _state.value = _state.value.copy(isGameOverDialogVisible = false)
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
        viewModelScope.launch {
            val timestamp = System.currentTimeMillis()
            val record = GameRecord(
                dateTimestamp = timestamp,
                durationSeconds = _state.value.elapsedSeconds,
                isWin = status == GameStatus.WON,
                difficulty = _state.value.mode
            )
            saveGameRecordUseCase(record)

            if (status == GameStatus.WON && !_state.value.usedItem) {
                try {
                    submitLeaderboardScoreUseCase(_state.value.mode, _state.value.elapsedSeconds, timestamp)
                } catch (e: Exception) {
                }
            }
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