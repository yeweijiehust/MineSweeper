package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.GameRecord
import com.example.minesweeper.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow

class GetGameRecordsUseCase(
    private val repository: GameRepository
) {
    operator fun invoke(): Flow<List<GameRecord>> {
        return repository.getGameRecords()
    }
}