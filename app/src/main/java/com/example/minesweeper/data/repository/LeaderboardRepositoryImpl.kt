package com.example.minesweeper.data.repository

import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.LeaderboardEntry
import com.example.minesweeper.domain.repository.LeaderboardRepository

class LeaderboardRepositoryImpl(
    private val api: MinesweeperApi
) : LeaderboardRepository {

    override suspend fun getLeaderboard(difficulty: GameMode): List<LeaderboardEntry> {
        val dtos = api.getLeaderboard(difficulty.name)
        return dtos.map { dto ->
            LeaderboardEntry(
                username = dto.username,
                durationSeconds = dto.durationSeconds,
                dateTimestamp = dto.dateTimestamp
            )
        }
    }
}