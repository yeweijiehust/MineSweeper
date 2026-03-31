package com.example.minesweeper.data.repository

import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.data.remote.dto.LeaderboardEntryDto
import com.example.minesweeper.domain.model.GameMode
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LeaderboardRepositoryImplTest {

    @Test
    fun `getLeaderboard fetches DTOs and maps to Domain Models`() = runTest {
        val mockApi = mockk<MinesweeperApi>()
        val mockDtoList = listOf(
            LeaderboardEntryDto(
                username = "SpeedRunner99",
                durationSeconds = 35,
                dateTimestamp = 1700000000L
            )
        )

        coEvery { mockApi.getLeaderboard("BEGINNER") } returns mockDtoList

        val repository = LeaderboardRepositoryImpl(mockApi)
        val result = repository.getLeaderboard(GameMode.BEGINNER)

        assertEquals(1, result.size)
        assertEquals("SpeedRunner99", result[0].username)
        assertEquals(35, result[0].durationSeconds)
        assertEquals(1700000000L, result[0].dateTimestamp)
    }
}