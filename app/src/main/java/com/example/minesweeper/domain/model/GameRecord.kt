package com.example.minesweeper.domain.model

data class GameRecord(
    val id: Int = 0,
    val dateTimestamp: Long,
    val durationSeconds: Int,
    val isWin: Boolean,
    val difficulty: GameMode
)