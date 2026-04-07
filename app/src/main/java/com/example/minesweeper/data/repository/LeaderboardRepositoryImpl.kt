package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.data.remote.dto.SubmitScoreRequestDto
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.LeaderboardEntry
import com.example.minesweeper.domain.repository.LeaderboardRepository
import kotlinx.coroutines.flow.firstOrNull

class LeaderboardRepositoryImpl(
    private val api: MinesweeperApi,
    private val userPreferences: UserPreferences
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

    override suspend fun submitScore(difficulty: GameMode, durationSeconds: Int, dateTimestamp: Long) {
        val token = userPreferences.userData.firstOrNull()?.second ?: return
        try {
            api.submitScore(
                "Bearer $token",
                SubmitScoreRequestDto(difficulty.name, durationSeconds, dateTimestamp)
            )
        } catch (e: Exception) {
        }
    }
}