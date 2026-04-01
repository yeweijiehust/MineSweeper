package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.repository.InventoryRepository

class ConsumeItemUseCase(
    private val repository: InventoryRepository
) {
    suspend operator fun invoke(itemType: ItemType) {
        repository.consumeItem(itemType)
    }
}