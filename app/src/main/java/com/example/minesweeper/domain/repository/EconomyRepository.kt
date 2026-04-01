package com.example.minesweeper.domain.repository

interface EconomyRepository {
    suspend fun getLastCheckInTimestamp(): Long
    suspend fun getCheckInStreak(): Int
    suspend fun saveCheckIn(timestamp: Long, streak: Int)
    suspend fun addCoins(amount: Int)
    suspend fun getCoins(): Int
}