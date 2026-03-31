package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.GameRecord
import com.example.minesweeper.domain.repository.GameRepository

class SaveGameRecordUseCase(
    private val repository: GameRepository
) {
    suspend operator fun invoke(record: GameRecord) {
        repository.saveGameRecord(record)
    }
}