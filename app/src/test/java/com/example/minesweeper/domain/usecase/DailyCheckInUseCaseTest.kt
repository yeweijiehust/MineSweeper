package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.repository.EconomyRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeUnit

class DailyCheckInUseCaseTest {

    @Test
    fun `first check in grants base reward and sets streak to 1`() = runTest {
        val repository = mockk<EconomyRepository>(relaxed = true)
        coEvery { repository.getLastCheckInTimestamp() } returns 0L
        coEvery { repository.getCheckInStreak() } returns 0

        val useCase = DailyCheckInUseCase(repository)
        val result = useCase(currentTimeMillis = 1000000L)

        assertEquals(true, result.success)
        assertEquals(50, result.coinsRewarded)
        coVerify { repository.saveCheckIn(1000000L, 1) }
        coVerify { repository.addCoins(50) }
    }

    @Test
    fun `check in on next day increments streak and grants bonus`() = runTest {
        val repository = mockk<EconomyRepository>(relaxed = true)
        val yesterday = 1000000L
        val today = yesterday + TimeUnit.DAYS.toMillis(1) + 1000

        coEvery { repository.getLastCheckInTimestamp() } returns yesterday
        coEvery { repository.getCheckInStreak() } returns 2

        val useCase = DailyCheckInUseCase(repository)
        val result = useCase(currentTimeMillis = today)

        assertEquals(true, result.success)
        assertEquals(70, result.coinsRewarded)
        coVerify { repository.saveCheckIn(today, 3) }
        coVerify { repository.addCoins(70) }
    }

    @Test
    fun `check in on same day fails`() = runTest {
        val repository = mockk<EconomyRepository>(relaxed = true)
        val today = 1000000L
        coEvery { repository.getLastCheckInTimestamp() } returns today
        coEvery { repository.getCheckInStreak() } returns 1

        val useCase = DailyCheckInUseCase(repository)
        val result = useCase(currentTimeMillis = today + 1000)

        assertEquals(false, result.success)
        assertEquals(0, result.coinsRewarded)
        coVerify(exactly = 0) { repository.addCoins(any()) }
    }

    @Test
    fun `check in after missing a day resets streak`() = runTest {
        val repository = mockk<EconomyRepository>(relaxed = true)
        val pastDate = 1000000L
        val today = pastDate + TimeUnit.DAYS.toMillis(3)

        coEvery { repository.getLastCheckInTimestamp() } returns pastDate
        coEvery { repository.getCheckInStreak() } returns 5

        val useCase = DailyCheckInUseCase(repository)
        val result = useCase(currentTimeMillis = today)

        assertEquals(true, result.success)
        assertEquals(50, result.coinsRewarded)
        coVerify { repository.saveCheckIn(today, 1) }
        coVerify { repository.addCoins(50) }
    }
}