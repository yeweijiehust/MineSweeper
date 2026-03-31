package com.example.minesweeper.domain.repository

import com.example.minesweeper.domain.model.GameRecord
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun getGameRecords(): Flow<List<GameRecord>>
    suspend fun saveGameRecord(record: GameRecord)
}