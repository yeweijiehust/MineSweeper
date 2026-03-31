package com.example.minesweeper.domain.repository

import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.LeaderboardEntry

interface LeaderboardRepository {
    suspend fun getLeaderboard(mode: GameMode): List<LeaderboardEntry>
}