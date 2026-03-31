package com.example.minesweeper.presentation.game

import app.cash.turbine.test
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameStatus
import com.example.minesweeper.domain.usecase.CheckGameStatusUseCase
import com.example.minesweeper.domain.usecase.GenerateBoardUseCase
import com.example.minesweeper.domain.usecase.LogoutUseCase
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
import org.junit.After
import org.junit.Assert.assertEquals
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
    private lateinit var logoutUseCase: LogoutUseCase

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        generateBoardUseCase = GenerateBoardUseCase()
        revealCellUseCase = RevealCellUseCase()
        toggleFlagUseCase = ToggleFlagUseCase()
        checkGameStatusUseCase = CheckGameStatusUseCase()
        saveGameRecordUseCase = mockk(relaxed = true)
        logoutUseCase = mockk(relaxed = true)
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
        logoutUseCase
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
}