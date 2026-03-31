package com.example.minesweeper.presentation.leaderboard

import com.example.minesweeper.domain.model.LeaderboardEntry

data class LeaderboardState(
    val isLoading: Boolean = false,
    val entries: List<LeaderboardEntry> = emptyList(),
    val error: String? = null
)