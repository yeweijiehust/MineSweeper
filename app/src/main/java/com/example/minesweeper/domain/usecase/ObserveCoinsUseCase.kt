package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.repository.EconomyRepository
import kotlinx.coroutines.flow.Flow

class ObserveCoinsUseCase(
    private val repository: EconomyRepository
) {
    operator fun invoke(): Flow<Int> {
        return repository.observeCoins()
    }
}