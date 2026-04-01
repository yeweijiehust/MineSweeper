package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.EconomyPreferences
import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.data.remote.dto.EconomyDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class EconomyRepositoryImplTest {

    @Test
    fun `syncEconomy fetches from API and overwrites local preferences`() = runTest {
        val prefs = mockk<EconomyPreferences>(relaxed = true)
        val userPrefs = mockk<UserPreferences>()
        val api = mockk<MinesweeperApi>()

        every { userPrefs.userData } returns flowOf(Pair("Player1", "token123"))
        val remoteDto = EconomyDto(coins = 500, lastCheckIn = 1600000000L, streak = 5)
        coEvery { api.getEconomy("Bearer token123") } returns remoteDto

        val repository = EconomyRepositoryImpl(prefs, userPrefs, api)
        repository.syncEconomy()

        // Verify local DataStore is updated with Remote data
        coVerify(exactly = 1) { prefs.setCoins(500) }
        coVerify(exactly = 1) { prefs.saveCheckIn(1600000000L, 5) }
    }

    @Test
    fun `addCoins updates local preferences and pushes to API`() = runTest {
        val prefs = mockk<EconomyPreferences>(relaxed = true)
        val userPrefs = mockk<UserPreferences>()
        val api = mockk<MinesweeperApi>(relaxed = true)

        every { userPrefs.userData } returns flowOf(Pair("Player1", "token123"))
        coEvery { prefs.getCoins() } returns 150
        coEvery { prefs.getLastCheckInTimestamp() } returns 1000L
        coEvery { prefs.getCheckInStreak() } returns 1

        val repository = EconomyRepositoryImpl(prefs, userPrefs, api)
        repository.addCoins(50)

        // Verify local is updated
        coVerify(exactly = 1) { prefs.addCoins(50) }
        // Verify remote is updated with the new total (150 + 50 = 200)
        coVerify(exactly = 1) {
            api.updateEconomy(
                "Bearer token123",
                EconomyDto(coins = 200, lastCheckIn = 1000L, streak = 1)
            )
        }
    }

    @Test
    fun `getCoins reads from local preferences instantly`() = runTest {
        val prefs = mockk<EconomyPreferences>()
        val userPrefs = mockk<UserPreferences>()
        val api = mockk<MinesweeperApi>()

        coEvery { prefs.getCoins() } returns 150

        val repository = EconomyRepositoryImpl(prefs, userPrefs, api)
        val coins = repository.getCoins()

        assertEquals(150, coins)
    }
}