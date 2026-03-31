package com.example.minesweeper.presentation.game

import app.cash.turbine.test
import com.example.minesweeper.domain.model.GameStatus
import com.example.minesweeper.domain.usecase.CheckGameStatusUseCase
import com.example.minesweeper.domain.usecase.GenerateBoardUseCase
import com.example.minesweeper.domain.usecase.RevealCellUseCase
import com.example.minesweeper.domain.usecase.ToggleFlagUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        generateBoardUseCase = GenerateBoardUseCase()
        revealCellUseCase = RevealCellUseCase()
        toggleFlagUseCase = ToggleFlagUseCase()
        checkGameStatusUseCase = CheckGameStatusUseCase()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = GameViewModel(
        generateBoardUseCase,
        revealCellUseCase,
        toggleFlagUseCase,
        checkGameStatusUseCase
    )

    @Test
    fun `initial state emits empty board and ongoing status`() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            val initialState = awaitItem()

            assertEquals(9, initialState.board.width)
            assertEquals(9, initialState.board.height)
            assertEquals(GameStatus.ONGOING, initialState.status)
            assertEquals(0, initialState.flagsPlaced)
            assertEquals(0, initialState.board.cells.flatten().count { it.isMine })

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onCellClicked on first turn generates board and reveals cell`() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            awaitItem()

            viewModel.onCellClicked(4, 4)

            val newState = awaitItem()

            assertEquals(10, newState.board.cells.flatten().count { it.isMine })
            assertTrue(newState.board.cells[4][4].isRevealed)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onCellLongPressed toggles flag and updates flag count`() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            awaitItem()

            viewModel.onCellLongPressed(0, 0)

            val stateWithFlag = awaitItem()
            assertTrue(stateWithFlag.board.cells[0][0].isFlagged)
            assertEquals(1, stateWithFlag.flagsPlaced)

            viewModel.onCellLongPressed(0, 0)

            val stateWithoutFlag = awaitItem()
            assertEquals(false, stateWithoutFlag.board.cells[0][0].isFlagged)
            assertEquals(0, stateWithoutFlag.flagsPlaced)

            cancelAndIgnoreRemainingEvents()
        }
    }
}