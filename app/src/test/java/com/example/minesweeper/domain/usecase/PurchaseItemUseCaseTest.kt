package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.repository.EconomyRepository
import com.example.minesweeper.domain.repository.InventoryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PurchaseItemUseCaseTest {

    @Test
    fun `purchase item succeeds when user has enough coins`() = runTest {
        val economyRepository = mockk<EconomyRepository>(relaxed = true)
        val inventoryRepository = mockk<InventoryRepository>(relaxed = true)

        coEvery { economyRepository.getCoins() } returns 150

        val useCase = PurchaseItemUseCase(economyRepository, inventoryRepository)
        val success = useCase(ItemType.SCANNER)

        assertEquals(true, success)
        coVerify(exactly = 1) { economyRepository.removeCoins(100) }
        coVerify(exactly = 1) { inventoryRepository.addItem(ItemType.SCANNER, 1) }
    }

    @Test
    fun `purchase item fails when user lacks coins`() = runTest {
        val economyRepository = mockk<EconomyRepository>(relaxed = true)
        val inventoryRepository = mockk<InventoryRepository>(relaxed = true)

        coEvery { economyRepository.getCoins() } returns 50

        val useCase = PurchaseItemUseCase(economyRepository, inventoryRepository)
        val success = useCase(ItemType.SHIELD)

        assertEquals(false, success)
        coVerify(exactly = 0) { economyRepository.removeCoins(any()) }
        coVerify(exactly = 0) { inventoryRepository.addItem(any(), any()) }
    }
}