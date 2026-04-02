package com.example.minesweeper.presentation.game

import app.cash.turbine.test
import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameStatus
import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.usecase.CheckGameStatusUseCase
import com.example.minesweeper.domain.usecase.ConsumeItemUseCase
import com.example.minesweeper.domain.usecase.GenerateBoardUseCase
import com.example.minesweeper.domain.usecase.ObserveInventoryUseCase
import com.example.minesweeper.domain.usecase.RevealCellUseCase
import com.example.minesweeper.domain.usecase.SaveGameRecordUseCase
import com.example.minesweeper.domain.usecase.ToggleFlagUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var generateBoardUseCase: GenerateBoardUseCase
    private lateinit var revealCellUseCase: RevealCellUseCase
    private lateinit var toggleFlagUseCase: ToggleFlagUseCase
    private lateinit var checkGameStatusUseCase: CheckGameStatusUseCase
    private lateinit var saveGameRecordUseCase: SaveGameRecordUseCase
    private lateinit var observeInventoryUseCase: ObserveInventoryUseCase
    private lateinit var consumeItemUseCase: ConsumeItemUseCase

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        generateBoardUseCase = GenerateBoardUseCase()
        revealCellUseCase = RevealCellUseCase()
        toggleFlagUseCase = ToggleFlagUseCase()
        checkGameStatusUseCase = CheckGameStatusUseCase()
        saveGameRecordUseCase = mockk(relaxed = true)
        observeInventoryUseCase = mockk()
        consumeItemUseCase = mockk(relaxed = true)

        every { observeInventoryUseCase() } returns flowOf(mapOf(ItemType.SHIELD to 1, ItemType.SCANNER to 1))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = GameViewModel(
        generateBoardUseCase,
        revealCellUseCase,
        toggleFlagUseCase,
        checkGameStatusUseCase,
        saveGameRecordUseCase,
        observeInventoryUseCase,
        consumeItemUseCase
    )
    @Test
    fun `initial state emits empty board and beginner mode`() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            val initialState = awaitItem()

            assertEquals(9, initialState.board.width)
            assertEquals(9, initialState.board.height)
            assertEquals(GameStatus.ONGOING, initialState.status)
            assertEquals(GameMode.BEGINNER, initialState.mode)
            assertEquals(0, initialState.flagsPlaced)
            assertEquals(0, initialState.elapsedSeconds)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clicking mine changes status to LOST and saves record`() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            awaitItem()

            viewModel.onCellClicked(0, 0)
            val stateAfterFirstClick = awaitItem()

            val mineCell = stateAfterFirstClick.board.cells.flatten().first { it.isMine }

            viewModel.onCellClicked(mineCell.x, mineCell.y)
            val lostState = awaitItem()

            assertEquals(GameStatus.LOST, lostState.status)

            coVerify(exactly = 1) { saveGameRecordUseCase(any()) }

            cancelAndIgnoreRemainingEvents()
        }
        viewModel.onRestartClicked()
    }
    @Test
    fun `activating shield consumes item, marks game unranked, and activates shield state`() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            awaitItem() // Initial state

            viewModel.onItemClicked(ItemType.SHIELD)

            val shieldState = awaitItem()
            assertEquals(true, shieldState.isShieldActive)
            assertEquals(true, shieldState.usedItem)

            coVerify(exactly = 1) { consumeItemUseCase(ItemType.SHIELD) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clicking mine with active shield survives game and removes shield`() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            awaitItem()

            viewModel.onCellClicked(0, 0)
            val stateAfterFirstClick = awaitItem()

            viewModel.onItemClicked(ItemType.SHIELD)
            awaitItem()

            val mineCell = stateAfterFirstClick.board.cells.flatten().first { it.isMine }
            viewModel.onCellClicked(mineCell.x, mineCell.y)

            val survivedState = awaitItem()

            assertEquals(GameStatus.ONGOING, survivedState.status)
            assertEquals(false, survivedState.isShieldActive)

            cancelAndIgnoreRemainingEvents()
        }
        viewModel.onRestartClicked() // cleanup timer
    }

    @Test
    fun `winning the game auto-flags mines and shows dialog`() = runTest {
        val mockGenerate = mockk<GenerateBoardUseCase>()
        val mockReveal = mockk<RevealCellUseCase>()
        val mockStatus = mockk<CheckGameStatusUseCase>()

        val testBoard = Board(
            width = 2, height = 1,
            cells = listOf(
                listOf(
                    Cell(0, 0, isMine = true, isFlagged = false),
                    Cell(1, 0, isMine = false, isRevealed = true)
                )
            )
        )

        every { mockGenerate.invoke(any(), any(), any(), any(), any()) } returns testBoard
        every { mockReveal.invoke(any(), any(), any()) } returns testBoard
        every { mockStatus.invoke(any()) } returns GameStatus.WON

        val viewModel = GameViewModel(
            mockGenerate,
            mockReveal,
            toggleFlagUseCase,
            mockStatus,
            saveGameRecordUseCase,
            mockk(relaxed = true),
            mockk(relaxed = true)
        )

        val job = launch {
            viewModel.state.test {
                awaitItem()

                viewModel.onCellClicked(1, 0)
                advanceUntilIdle()

                val wonState = awaitItem()

                assertEquals(GameStatus.WON, wonState.status)
                assertTrue(wonState.isGameOverDialogVisible)
                assertTrue(wonState.board.cells[0][0].isFlagged)

                cancelAndIgnoreRemainingEvents()
            }
        }

        job.cancel()
        viewModel.onRestartClicked()
    }
}