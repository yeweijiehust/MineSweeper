package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.InventoryPreferences
import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.domain.model.ItemType
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InventoryRepositoryImplTest {

    @Test
    fun `syncInventory fetches from API and overwrites local preferences`() = runTest {
        val prefs = mockk<InventoryPreferences>(relaxed = true)
        val userPrefs = mockk<UserPreferences>()
        val api = mockk<MinesweeperApi>()

        every { userPrefs.userData } returns flowOf(Pair("Player1", "token123"))

        // The API returns a Map<String, Int> to represent JSON e.g., {"SHIELD": 2, "SCANNER": 1}
        val remoteMap = mapOf("SHIELD" to 2, "SCANNER" to 1)
        coEvery { api.getInventory("Bearer token123") } returns remoteMap

        val repository = InventoryRepositoryImpl(prefs, userPrefs, api)
        repository.syncInventory()

        // Verify local DataStore is updated with Remote data
        coVerify(exactly = 1) {
            prefs.setInventory(match {
                it[ItemType.SHIELD] == 2 && it[ItemType.SCANNER] == 1
            })
        }
    }

    @Test
    fun `addItem updates local preferences and pushes to API`() = runTest {
        val prefs = mockk<InventoryPreferences>(relaxed = true)
        val userPrefs = mockk<UserPreferences>()
        val api = mockk<MinesweeperApi>(relaxed = true)

        every { userPrefs.userData } returns flowOf(Pair("Player1", "token123"))

        // Mock the local state after the item is added
        coEvery { prefs.getInventorySync() } returns mapOf(ItemType.SHIELD to 2)

        val repository = InventoryRepositoryImpl(prefs, userPrefs, api)
        repository.addItem(ItemType.SHIELD, 1)

        // Verify local is updated
        coVerify(exactly = 1) { prefs.addItem(ItemType.SHIELD, 1) }

        // Verify remote is updated with the new Map
        coVerify(exactly = 1) {
            api.updateInventory("Bearer token123", mapOf("SHIELD" to 2))
        }
    }

    @Test
    fun `getInventory reads flow from preferences`() = runTest {
        val prefs = mockk<InventoryPreferences>()
        val userPrefs = mockk<UserPreferences>()
        val api = mockk<MinesweeperApi>()

        val expectedMap = mapOf(ItemType.SHIELD to 2, ItemType.SCANNER to 5)
        every { prefs.inventory } returns flowOf(expectedMap)

        val repository = InventoryRepositoryImpl(prefs, userPrefs, api)
        val inventory = repository.getInventory().first()

        assertEquals(2, inventory[ItemType.SHIELD])
        assertEquals(5, inventory[ItemType.SCANNER])
    }
}