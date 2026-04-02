package com.example.minesweeper.presentation.game

import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameStatus
import com.example.minesweeper.domain.model.ItemType

data class GameState(
    val board: Board,
    val status: GameStatus = GameStatus.ONGOING,
    val mode: GameMode = GameMode.BEGINNER,
    val flagsPlaced: Int = 0,
    val elapsedSeconds: Int = 0,
    val inventory: Map<ItemType, Int> = emptyMap(),
    val isShieldActive: Boolean = false,
    val isScannerActive: Boolean = false,
    val usedItem: Boolean = false,
    val isGameOverDialogVisible: Boolean = false
)