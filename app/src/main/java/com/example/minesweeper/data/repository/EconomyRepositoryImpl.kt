package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.EconomyPreferences
import com.example.minesweeper.domain.repository.EconomyRepository
import kotlinx.coroutines.flow.Flow

class EconomyRepositoryImpl(
    private val preferences: EconomyPreferences
) : EconomyRepository {

    override suspend fun addCoins(amount: Int) {
        preferences.addCoins(amount)
    }

    override suspend fun removeCoins(amount: Int) {
        preferences.removeCoins(amount)
    }

    override suspend fun getCoins(): Int {
        return preferences.getCoins()
    }

    override fun observeCoins(): Flow<Int> {
        return preferences.coinsFlow
    }

    override suspend fun saveCheckIn(timestamp: Long, streak: Int) {
        preferences.saveCheckIn(timestamp, streak)
    }

    override suspend fun getLastCheckInTimestamp(): Long {
        return preferences.getLastCheckInTimestamp()
    }

    override suspend fun getCheckInStreak(): Int {
        return preferences.getCheckInStreak()
    }
}