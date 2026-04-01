package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.repository.InventoryRepository
import kotlinx.coroutines.flow.Flow

class ObserveInventoryUseCase(
    private val repository: InventoryRepository
) {
    operator fun invoke(): Flow<Map<ItemType, Int>> {
        return repository.getInventory()
    }
}