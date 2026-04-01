package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.repository.EconomyRepository
import com.example.minesweeper.domain.repository.InventoryRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class SyncUserDataUseCase(
    private val economyRepository: EconomyRepository,
    private val inventoryRepository: InventoryRepository
) {
    suspend operator fun invoke() = coroutineScope {
        val economySync = async { economyRepository.syncEconomy() }
        val inventorySync = async { inventoryRepository.syncInventory() }

        economySync.await()
        inventorySync.await()
    }
}