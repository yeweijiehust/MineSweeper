package com.example.minesweeper.presentation.history

import app.cash.turbine.test
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameRecord
import com.example.minesweeper.domain.usecase.GetGameRecordsUseCase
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
class HistoryViewModelTest {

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
    fun `initial state loads records from use case`() = runTest {
        val getGameRecordsUseCase = mockk<GetGameRecordsUseCase>()
        val mockRecords = listOf(
            GameRecord(
                id = 1,
                dateTimestamp = 1600000000L,
                durationSeconds = 60,
                isWin = true,
                difficulty = GameMode.BEGINNER
            )
        )
        every { getGameRecordsUseCase() } returns flowOf(mockRecords)

        val viewModel = HistoryViewModel(getGameRecordsUseCase)

        viewModel.state.test {
            val state = awaitItem()

            assertEquals(1, state.records.size)
            assertEquals(true, state.records[0].isWin)
            assertEquals(60, state.records[0].durationSeconds)
            assertEquals(GameMode.BEGINNER, state.records[0].difficulty)

            cancelAndIgnoreRemainingEvents()
        }
    }
}