package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.EconomyPreferences
import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.data.remote.dto.EconomyDto
import com.example.minesweeper.domain.repository.EconomyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class EconomyRepositoryImpl(
    private val preferences: EconomyPreferences,
    private val userPreferences: UserPreferences,
    private val api: MinesweeperApi
) : EconomyRepository {

    override suspend fun syncEconomy() {
        val token = userPreferences.userData.firstOrNull()?.second ?: return
        try {
            val remoteData = api.getEconomy("Bearer $token")
            preferences.setCoins(remoteData.coins)
            preferences.saveCheckIn(remoteData.lastCheckIn, remoteData.streak)
        } catch (e: Exception) {
        }
    }

    override suspend fun addCoins(amount: Int) {
        val currentCoins = preferences.getCoins()
        val newTotal = currentCoins + amount
        preferences.addCoins(amount)
        pushToRemote(newTotal, preferences.getLastCheckInTimestamp(), preferences.getCheckInStreak())
    }

    override suspend fun removeCoins(amount: Int) {
        val currentCoins = preferences.getCoins()
        val newTotal = (currentCoins - amount).coerceAtLeast(0)
        preferences.removeCoins(amount)
        pushToRemote(newTotal, preferences.getLastCheckInTimestamp(), preferences.getCheckInStreak())
    }

    override suspend fun getCoins(): Int {
        return preferences.getCoins()
    }

    override fun observeCoins(): Flow<Int> {
        return preferences.coinsFlow
    }

    override suspend fun saveCheckIn(timestamp: Long, streak: Int) {
        preferences.saveCheckIn(timestamp, streak)
        pushToRemote(preferences.getCoins(), timestamp, streak)
    }

    override suspend fun getLastCheckInTimestamp(): Long {
        return preferences.getLastCheckInTimestamp()
    }

    override suspend fun getCheckInStreak(): Int {
        return preferences.getCheckInStreak()
    }

    private suspend fun pushToRemote(coins: Int, lastCheckIn: Long, streak: Int) {
        val token = userPreferences.userData.firstOrNull()?.second ?: return
        try {
            api.updateEconomy(
                "Bearer $token",
                EconomyDto(coins = coins, lastCheckIn = lastCheckIn, streak = streak)
            )
        } catch (e: Exception) {
        }
    }
}