package com.example.minesweeper.presentation.game

import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.GameStatus

data class GameState(
    val board: Board,
    val status: GameStatus = GameStatus.ONGOING,
    val flagsPlaced: Int = 0
)