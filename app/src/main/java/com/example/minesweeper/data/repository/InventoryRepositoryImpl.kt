package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.InventoryPreferences
import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.repository.InventoryRepository
import kotlinx.coroutines.flow.Flow

class InventoryRepositoryImpl(
    private val preferences: InventoryPreferences
) : InventoryRepository {

    override suspend fun addItem(itemType: ItemType, count: Int) {
        preferences.addItem(itemType, count)
    }

    override suspend fun consumeItem(itemType: ItemType) {
        preferences.consumeItem(itemType)
    }

    override fun getInventory(): Flow<Map<ItemType, Int>> {
        return preferences.inventory
    }
}