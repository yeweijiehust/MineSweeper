package com.example.minesweeper.domain.repository

import com.example.minesweeper.domain.model.ItemType
import kotlinx.coroutines.flow.Flow

interface InventoryRepository {
    suspend fun syncInventory()
    suspend fun addItem(itemType: ItemType, count: Int)
    suspend fun consumeItem(itemType: ItemType)
    fun getInventory(): Flow<Map<ItemType, Int>>
}