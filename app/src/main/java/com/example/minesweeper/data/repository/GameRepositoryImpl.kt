package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.dao.GameRecordDao
import com.example.minesweeper.data.local.entity.GameRecordEntity
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameRecord
import com.example.minesweeper.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepositoryImpl(
    private val dao: GameRecordDao
) : GameRepository {

    override fun getGameRecords(): Flow<List<GameRecord>> {
        return dao.getAllRecords().map { entities ->
            entities.map { entity ->
                GameRecord(
                    id = entity.id,
                    dateTimestamp = entity.dateTimestamp,
                    durationSeconds = entity.durationSeconds,
                    isWin = entity.isWin,
                    difficulty = try {
                        GameMode.valueOf(entity.difficulty)
                    } catch (e: IllegalArgumentException) {
                        GameMode.BEGINNER
                    }
                )
            }
        }
    }

    override suspend fun saveGameRecord(record: GameRecord) {
        val entity = GameRecordEntity(
            id = record.id,
            dateTimestamp = record.dateTimestamp,
            durationSeconds = record.durationSeconds,
            isWin = record.isWin,
            difficulty = record.difficulty.name
        )
        dao.insertRecord(entity)
    }
}