package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.repository.LeaderboardRepository

class SubmitLeaderboardScoreUseCase(
    private val repository: LeaderboardRepository
) {
    suspend operator fun invoke(difficulty: GameMode, durationSeconds: Int, dateTimestamp: Long) {
        repository.submitScore(difficulty, durationSeconds, dateTimestamp)
    }
}