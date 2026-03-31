package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.LeaderboardEntry
import com.example.minesweeper.domain.repository.LeaderboardRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetLeaderboardUseCaseTest {

    @Test
    fun `invoke calls repository and returns entries`() = runTest {
        val repository = mockk<LeaderboardRepository>()
        val mockEntries = listOf(
            LeaderboardEntry(
                username = "SpeedRunner99",
                durationSeconds = 42,
                dateTimestamp = 1700000000L
            )
        )
        coEvery { repository.getLeaderboard(GameMode.EXPERT) } returns mockEntries

        val useCase = GetLeaderboardUseCase(repository)
        val result = useCase(GameMode.EXPERT)

        assertEquals(1, result.size)
        assertEquals("SpeedRunner99", result[0].username)
        assertEquals(42, result[0].durationSeconds)
    }
}