package com.example.minesweeper.domain.repository

import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.LeaderboardEntry

interface LeaderboardRepository {
    suspend fun getLeaderboard(difficulty: GameMode): List<LeaderboardEntry>
    suspend fun submitScore(difficulty: GameMode, durationSeconds: Int, dateTimestamp: Long)
}