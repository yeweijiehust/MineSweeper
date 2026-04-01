package com.example.minesweeper.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.example.minesweeper.domain.model.ItemType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class InventoryPreferences(
    private val dataStore: DataStore<Preferences>
) {
    val inventory: Flow<Map<ItemType, Int>> = dataStore.data.map { preferences ->
        ItemType.entries.associateWith { itemType ->
            preferences[intPreferencesKey(itemType.name)] ?: 0
        }
    }

    suspend fun getInventorySync(): Map<ItemType, Int> {
        return inventory.first()
    }

    suspend fun setInventory(newInventory: Map<ItemType, Int>) {
        dataStore.edit { preferences ->
            newInventory.forEach { (itemType, count) ->
                preferences[intPreferencesKey(itemType.name)] = count
            }
        }
    }

    suspend fun addItem(itemType: ItemType, count: Int) {
        dataStore.edit { preferences ->
            val key = intPreferencesKey(itemType.name)
            val currentCount = preferences[key] ?: 0
            preferences[key] = currentCount + count
        }
    }

    suspend fun consumeItem(itemType: ItemType) {
        dataStore.edit { preferences ->
            val key = intPreferencesKey(itemType.name)
            val currentCount = preferences[key] ?: 0
            preferences[key] = (currentCount - 1).coerceAtLeast(0)
        }
    }
}