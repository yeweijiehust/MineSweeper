package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.InventoryPreferences
import com.example.minesweeper.domain.model.ItemType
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
    fun `addItem delegates to preferences`() = runTest {
        val prefs = mockk<InventoryPreferences>(relaxed = true)
        val repository = InventoryRepositoryImpl(prefs)

        repository.addItem(ItemType.SHIELD, 1)

        coVerify(exactly = 1) { prefs.addItem(ItemType.SHIELD, 1) }
    }

    @Test
    fun `consumeItem delegates to preferences`() = runTest {
        val prefs = mockk<InventoryPreferences>(relaxed = true)
        val repository = InventoryRepositoryImpl(prefs)

        repository.consumeItem(ItemType.SCANNER)

        coVerify(exactly = 1) { prefs.consumeItem(ItemType.SCANNER) }
    }

    @Test
    fun `getInventory reads flow from preferences`() = runTest {
        val prefs = mockk<InventoryPreferences>()
        val expectedMap = mapOf(ItemType.SHIELD to 2, ItemType.SCANNER to 5)
        every { prefs.inventory } returns flowOf(expectedMap)
        val repository = InventoryRepositoryImpl(prefs)

        val inventory = repository.getInventory().first()

        assertEquals(2, inventory[ItemType.SHIELD])
        assertEquals(5, inventory[ItemType.SCANNER])
    }
}