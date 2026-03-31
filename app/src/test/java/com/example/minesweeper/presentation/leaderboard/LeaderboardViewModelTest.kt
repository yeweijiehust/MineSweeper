package com.example.minesweeper.presentation.leaderboard

import app.cash.turbine.test
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.LeaderboardEntry
import com.example.minesweeper.domain.usecase.GetLeaderboardUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LeaderboardViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var getLeaderboardUseCase: GetLeaderboardUseCase

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getLeaderboardUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchLeaderboard emits loading then success state`() = runTest {
        val mockEntries = listOf(
            LeaderboardEntry(username = "Player1", durationSeconds = 50, dateTimestamp = 1000L)
        )
        // FIX: Use coAnswers + delay to force suspension, allowing the loading state to be emitted!
        coEvery { getLeaderboardUseCase(GameMode.BEGINNER) } coAnswers {
            delay(10)
            mockEntries
        }

        val viewModel = LeaderboardViewModel(getLeaderboardUseCase)

        viewModel.state.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isLoading)

            viewModel.fetchLeaderboard(GameMode.BEGINNER)

            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)

            val successState = awaitItem()
            assertEquals(false, successState.isLoading)
            assertEquals(1, successState.entries.size)
            assertEquals("Player1", successState.entries[0].username)
            assertEquals(null, successState.error)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `fetchLeaderboard emits error state on exception`() = runTest {
        // FIX: Use coAnswers + delay to force suspension
        coEvery { getLeaderboardUseCase(GameMode.EXPERT) } coAnswers {
            delay(10)
            throw RuntimeException("Network Error")
        }

        val viewModel = LeaderboardViewModel(getLeaderboardUseCase)

        viewModel.state.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isLoading)

            viewModel.fetchLeaderboard(GameMode.EXPERT)

            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)

            val errorState = awaitItem()
            assertEquals(false, errorState.isLoading)
            assertEquals("Network Error", errorState.error)
            assertEquals(0, errorState.entries.size)

            cancelAndIgnoreRemainingEvents()
        }
    }
}