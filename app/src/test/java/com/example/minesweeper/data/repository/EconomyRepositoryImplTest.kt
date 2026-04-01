package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.EconomyPreferences
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class EconomyRepositoryImplTest {

    @Test
    fun `addCoins delegates to preferences`() = runTest {
        val prefs = mockk<EconomyPreferences>(relaxed = true)
        val repository = EconomyRepositoryImpl(prefs)

        repository.addCoins(50)

        coVerify(exactly = 1) { prefs.addCoins(50) }
    }

    @Test
    fun `getCoins reads from preferences`() = runTest {
        val prefs = mockk<EconomyPreferences>()
        coEvery { prefs.getCoins() } returns 150
        val repository = EconomyRepositoryImpl(prefs)

        val coins = repository.getCoins()

        assertEquals(150, coins)
    }

    @Test
    fun `saveCheckIn delegates to preferences`() = runTest {
        val prefs = mockk<EconomyPreferences>(relaxed = true)
        val repository = EconomyRepositoryImpl(prefs)

        repository.saveCheckIn(1000000L, 3)

        coVerify(exactly = 1) { prefs.saveCheckIn(1000000L, 3) }
    }

    @Test
    fun `getLastCheckInTimestamp reads from preferences`() = runTest {
        val prefs = mockk<EconomyPreferences>()
        coEvery { prefs.getLastCheckInTimestamp() } returns 2000000L
        val repository = EconomyRepositoryImpl(prefs)

        val timestamp = repository.getLastCheckInTimestamp()

        assertEquals(2000000L, timestamp)
    }

    @Test
    fun `getCheckInStreak reads from preferences`() = runTest {
        val prefs = mockk<EconomyPreferences>()
        coEvery { prefs.getCheckInStreak() } returns 5
        val repository = EconomyRepositoryImpl(prefs)

        val streak = repository.getCheckInStreak()

        assertEquals(5, streak)
    }
}