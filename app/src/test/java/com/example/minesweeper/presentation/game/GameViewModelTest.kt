package com.example.minesweeper.presentation.game

import app.cash.turbine.test
import com.example.minesweeper.domain.audio.AudioController
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameStatus
import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.usecase.CheckGameStatusUseCase
import com.example.minesweeper.domain.usecase.ConsumeItemUseCase
import com.example.minesweeper.domain.usecase.GenerateBoardUseCase
import com.example.minesweeper.domain.usecase.ObserveInventoryUseCase
import com.example.minesweeper.domain.usecase.RevealCellUseCase
import com.example.minesweeper.domain.usecase.SaveGameRecordUseCase
import com.example.minesweeper.domain.usecase.SubmitLeaderboardScoreUseCase
import com.example.minesweeper.domain.usecase.ToggleFlagUseCase
import io.mockk.coVerify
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
class GameViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var generateBoardUseCase: GenerateBoardUseCase
    private lateinit var revealCellUseCase: RevealCellUseCase
    private lateinit var toggleFlagUseCase: ToggleFlagUseCase
    private lateinit var checkGameStatusUseCase: CheckGameStatusUseCase
    private lateinit var saveGameRecordUseCase: SaveGameRecordUseCase
    private lateinit var observeInventoryUseCase: ObserveInventoryUseCase
    private lateinit var consumeItemUseCase: ConsumeItemUseCase
    private lateinit var audioController: AudioController
    private lateinit var submitLeaderboardScoreUseCase: SubmitLeaderboardScoreUseCase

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
        audioController = mockk(relaxed = true)
        submitLeaderboardScoreUseCase = mockk(relaxed = true)

        every { observeInventoryUseCase() } returns flowOf(mapOf(ItemType.SHIELD to 1, ItemType.SCANNER to 1))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        mockStatus: CheckGameStatusUseCase = checkGameStatusUseCase
    ) = GameViewModel(
        generateBoardUseCase,
        revealCellUseCase,
        toggleFlagUseCase,
        mockStatus,
        saveGameRecordUseCase,
        observeInventoryUseCase,
        consumeItemUseCase,
        audioController,
        submitLeaderboardScoreUseCase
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
    fun `clicking mine changes status to LOST and saves local record only`() = runTest {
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
            coVerify(exactly = 1) { audioController.playExplosion() }
            coVerify(exactly = 0) { submitLeaderboardScoreUseCase(any(), any(), any()) }

            cancelAndIgnoreRemainingEvents()
        }
        viewModel.onRestartClicked()
    }

    @Test
    fun `winning without items submits to global leaderboard`() = runTest {
        val mockStatus = mockk<CheckGameStatusUseCase>()
        every { mockStatus.invoke(any()) } returns GameStatus.WON

        val viewModel = createViewModel(mockStatus = mockStatus)

        viewModel.state.test {
            awaitItem()

            viewModel.onCellClicked(1, 1)

            val wonState = awaitItem()
            assertEquals(GameStatus.WON, wonState.status)
            assertEquals(false, wonState.usedItem)

            coVerify(exactly = 1) { saveGameRecordUseCase(any()) }
            coVerify(exactly = 1) { submitLeaderboardScoreUseCase(GameMode.BEGINNER, any(), any()) }

            cancelAndIgnoreRemainingEvents()
        }
        viewModel.onRestartClicked()
    }

    @Test
    fun `winning with items skips global leaderboard submission`() = runTest {
        val mockStatus = mockk<CheckGameStatusUseCase>()
        every { mockStatus.invoke(any()) } returns GameStatus.WON

        val viewModel = createViewModel(mockStatus = mockStatus)

        viewModel.state.test {
            awaitItem()

            viewModel.onItemClicked(ItemType.SCANNER)
            awaitItem() // scanner active state

            viewModel.onCellClicked(1, 1)

            val wonState = awaitItem()
            assertEquals(GameStatus.WON, wonState.status)
            assertEquals(true, wonState.usedItem)

            coVerify(exactly = 1) { saveGameRecordUseCase(any()) }
            coVerify(exactly = 0) { submitLeaderboardScoreUseCase(any(), any(), any()) }

            cancelAndIgnoreRemainingEvents()
        }
        viewModel.onRestartClicked()
    }
}