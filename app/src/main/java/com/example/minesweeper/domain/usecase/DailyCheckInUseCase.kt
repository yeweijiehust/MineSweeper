package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.DailyCheckInResult
import com.example.minesweeper.domain.repository.EconomyRepository
import java.util.concurrent.TimeUnit

class DailyCheckInUseCase(
    private val repository: EconomyRepository
) {
    suspend operator fun invoke(currentTimeMillis: Long = System.currentTimeMillis()): DailyCheckInResult {
        val lastCheckIn = repository.getLastCheckInTimestamp()
        val currentStreak = repository.getCheckInStreak()

        if (lastCheckIn == 0L) {
            repository.saveCheckIn(currentTimeMillis, 1)
            repository.addCoins(50)
            return DailyCheckInResult(success = true, coinsRewarded = 50)
        }

        val millisPerDay = TimeUnit.DAYS.toMillis(1)
        val currentDay = currentTimeMillis / millisPerDay
        val lastDay = lastCheckIn / millisPerDay

        if (currentDay == lastDay) {
            return DailyCheckInResult(success = false, coinsRewarded = 0)
        }

        val newStreak = if (currentDay == lastDay + 1L) currentStreak + 1 else 1
        val reward = 50 + (newStreak - 1) * 10

        repository.saveCheckIn(currentTimeMillis, newStreak)
        repository.addCoins(reward)

        return DailyCheckInResult(success = true, coinsRewarded = reward)
    }
}