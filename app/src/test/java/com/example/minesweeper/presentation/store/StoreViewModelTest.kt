package com.example.minesweeper.presentation.store

import app.cash.turbine.test
import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.usecase.ObserveCoinsUseCase
import com.example.minesweeper.domain.usecase.ObserveInventoryUseCase
import com.example.minesweeper.domain.usecase.PurchaseItemUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StoreViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state seamlessly combines coins and inventory`() = runTest {
        val observeCoins = mockk<ObserveCoinsUseCase>()
        val observeInventory = mockk<ObserveInventoryUseCase>()
        val purchaseItem = mockk<PurchaseItemUseCase>()

        every { observeCoins() } returns flowOf(250)
        every { observeInventory() } returns flowOf(mapOf(ItemType.SHIELD to 2))

        val viewModel = StoreViewModel(observeCoins, observeInventory, purchaseItem)

        viewModel.state.test {
            val state = awaitItem()

            assertEquals(250, state.coins)
            assertEquals(2, state.inventory[ItemType.SHIELD])

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `purchase success emits success message`() = runTest {
        val observeCoins = mockk<ObserveCoinsUseCase>()
        val observeInventory = mockk<ObserveInventoryUseCase>()
        val purchaseItem = mockk<PurchaseItemUseCase>()

        every { observeCoins() } returns flowOf(250)
        every { observeInventory() } returns flowOf(emptyMap())
        coEvery { purchaseItem(ItemType.SCANNER) } returns true

        val viewModel = StoreViewModel(observeCoins, observeInventory, purchaseItem)

        viewModel.uiEvent.test {
            viewModel.onPurchaseClicked(ItemType.SCANNER)

            val event = awaitItem() as StoreUiEvent.ShowSnackbar
            assertEquals("Successfully purchased SCANNER!", event.message)
        }
    }

    @Test
    fun `purchase failure emits error message`() = runTest {
        val observeCoins = mockk<ObserveCoinsUseCase>()
        val observeInventory = mockk<ObserveInventoryUseCase>()
        val purchaseItem = mockk<PurchaseItemUseCase>()

        every { observeCoins() } returns flowOf(10)
        every { observeInventory() } returns flowOf(emptyMap())
        coEvery { purchaseItem(ItemType.SHIELD) } returns false

        val viewModel = StoreViewModel(observeCoins, observeInventory, purchaseItem)

        viewModel.uiEvent.test {
            viewModel.onPurchaseClicked(ItemType.SHIELD)

            val event = awaitItem() as StoreUiEvent.ShowSnackbar
            assertEquals("Not enough coins to purchase SHIELD.", event.message)
        }
    }
}