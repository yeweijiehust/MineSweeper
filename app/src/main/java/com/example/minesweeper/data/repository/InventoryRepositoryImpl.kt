package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.InventoryPreferences
import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.repository.InventoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class InventoryRepositoryImpl(
    private val preferences: InventoryPreferences,
    private val userPreferences: UserPreferences,
    private val api: MinesweeperApi
) : InventoryRepository {

    override suspend fun syncInventory() {
        val token = userPreferences.userData.firstOrNull()?.second ?: return
        try {
            val remoteMap = api.getInventory("Bearer $token")
            val newLocalMap = remoteMap.mapNotNull { (key, value) ->
                try {
                    ItemType.valueOf(key) to value
                } catch (e: Exception) {
                    null
                }
            }.toMap()
            preferences.setInventory(newLocalMap)
        } catch (e: Exception) {
            // Ignore network errors, fallback to local cache
        }
    }

    override suspend fun addItem(itemType: ItemType, count: Int) {
        preferences.addItem(itemType, count)
        pushToRemote()
    }

    override suspend fun consumeItem(itemType: ItemType) {
        preferences.consumeItem(itemType)
        pushToRemote()
    }

    override fun getInventory(): Flow<Map<ItemType, Int>> {
        return preferences.inventory
    }

    private suspend fun pushToRemote() {
        val token = userPreferences.userData.firstOrNull()?.second ?: return
        try {
            val currentInventory = preferences.getInventorySync()
            val remoteMap = currentInventory.mapKeys { it.key.name }
            api.updateInventory("Bearer $token", remoteMap)
        } catch (e: Exception) {
            // Ignore network errors, will sync next time
        }
    }
}