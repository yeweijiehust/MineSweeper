package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.LeaderboardEntry
import com.example.minesweeper.domain.repository.LeaderboardRepository

class GetLeaderboardUseCase(
    private val repository: LeaderboardRepository
) {
    suspend operator fun invoke(difficulty: GameMode): List<LeaderboardEntry> {
        return repository.getLeaderboard(difficulty)
    }
}