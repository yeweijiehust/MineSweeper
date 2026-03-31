package com.example.minesweeper.presentation.history

import com.example.minesweeper.domain.model.GameRecord

data class HistoryState(
    val records: List<GameRecord> = emptyList()
)