package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.repository.EconomyRepository
import com.example.minesweeper.domain.repository.InventoryRepository

class PurchaseItemUseCase(
    private val economyRepository: EconomyRepository,
    private val inventoryRepository: InventoryRepository
) {
    suspend operator fun invoke(itemType: ItemType): Boolean {
        val currentCoins = economyRepository.getCoins()
        if (currentCoins >= itemType.cost) {
            economyRepository.removeCoins(itemType.cost)
            inventoryRepository.addItem(itemType, 1)
            return true
        }
        return false
    }
}