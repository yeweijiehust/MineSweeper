package com.example.minesweeper.presentation.game

import app.cash.turbine.test
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameStatus
import com.example.minesweeper.domain.usecase.CheckGameStatusUseCase
import com.example.minesweeper.domain.usecase.GenerateBoardUseCase
import com.example.minesweeper.domain.usecase.RevealCellUseCase
import com.example.minesweeper.domain.usecase.SaveGameRecordUseCase
import com.example.minesweeper.domain.usecase.ToggleFlagUseCase
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.yield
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

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        generateBoardUseCase = GenerateBoardUseCase()
        revealCellUseCase = RevealCellUseCase()
        toggleFlagUseCase = ToggleFlagUseCase()
        checkGameStatusUseCase = CheckGameStatusUseCase()
        saveGameRecordUseCase = mockk(relaxed = true)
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
        saveGameRecordUseCase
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

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `changing difficulty updates state and generates new empty board`() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            awaitItem()

            viewModel.onDifficultyChanged(GameMode.INTERMEDIATE)

            val newState = awaitItem()
            assertEquals(GameMode.INTERMEDIATE, newState.mode)
            assertEquals(16, newState.board.width)
            assertEquals(16, newState.board.height)
            assertEquals(GameStatus.ONGOING, newState.status)
            assertEquals(0, newState.flagsPlaced)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `restarting game resets state to ongoing and clears board`() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            awaitItem()

            viewModel.onCellClicked(0, 0)
            awaitItem()

            viewModel.onRestartClicked()

            val restartedState = awaitItem()
            assertEquals(GameStatus.ONGOING, restartedState.status)
            assertEquals(0, restartedState.board.cells.flatten().count { it.isMine })
            assertEquals(0, restartedState.flagsPlaced)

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

        viewModel.onRestartClicked()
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
    }
}