package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.data.remote.dto.LeaderboardEntryDto
import com.example.minesweeper.data.remote.dto.SubmitScoreRequestDto
import com.example.minesweeper.domain.model.GameMode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LeaderboardRepositoryImplTest {

    @Test
    fun `getLeaderboard fetches DTOs and maps to Domain Models`() = runTest {
        val mockApi = mockk<MinesweeperApi>()
        val mockPrefs = mockk<UserPreferences>(relaxed = true)
        val mockDtoList = listOf(
            LeaderboardEntryDto(
                username = "SpeedRunner99",
                durationSeconds = 35,
                dateTimestamp = 1700000000L
            )
        )

        coEvery { mockApi.getLeaderboard("BEGINNER") } returns mockDtoList

        val repository = LeaderboardRepositoryImpl(mockApi, mockPrefs)
        val result = repository.getLeaderboard(GameMode.BEGINNER)

        assertEquals(1, result.size)
        assertEquals("SpeedRunner99", result[0].username)
        assertEquals(35, result[0].durationSeconds)
        assertEquals(1700000000L, result[0].dateTimestamp)
    }

    @Test
    fun `submitScore sends correct DTO to API when user is logged in`() = runTest {
        val mockApi = mockk<MinesweeperApi>(relaxed = true)
        val mockPrefs = mockk<UserPreferences>()

        every { mockPrefs.userData } returns flowOf(Pair("Player1", "token123"))

        val repository = LeaderboardRepositoryImpl(mockApi, mockPrefs)
        repository.submitScore(GameMode.EXPERT, 150, 1700000000L)

        coVerify(exactly = 1) {
            mockApi.submitScore(
                "Bearer token123",
                SubmitScoreRequestDto("EXPERT", 150, 1700000000L)
            )
        }
    }

    @Test
    fun `submitScore aborts when user is not logged in`() = runTest {
        val mockApi = mockk<MinesweeperApi>(relaxed = true)
        val mockPrefs = mockk<UserPreferences>()

        every { mockPrefs.userData } returns flowOf(null)

        val repository = LeaderboardRepositoryImpl(mockApi, mockPrefs)
        repository.submitScore(GameMode.EXPERT, 150, 1700000000L)

        coVerify(exactly = 0) { mockApi.submitScore(any(), any()) }
    }
}