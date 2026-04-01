package com.example.minesweeper.domain.repository

import kotlinx.coroutines.flow.Flow

interface EconomyRepository {
    suspend fun syncEconomy()
    suspend fun getLastCheckInTimestamp(): Long
    suspend fun getCheckInStreak(): Int
    suspend fun saveCheckIn(timestamp: Long, streak: Int)
    suspend fun addCoins(amount: Int)
    suspend fun removeCoins(amount: Int)
    suspend fun getCoins(): Int
    fun observeCoins(): Flow<Int>
}