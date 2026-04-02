package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.data.remote.dto.AuthRequestDto
import com.example.minesweeper.data.remote.dto.AuthResponseDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class UserRepositoryImplTest {

    @Test
    fun `login calls api and saves user to preferences`() = runTest {
        val api = mockk<MinesweeperApi>()
        val prefs = mockk<UserPreferences>(relaxed = true)
        val request = AuthRequestDto("Player1", "pass123")
        val response = AuthResponseDto("token_123")

        coEvery { api.login(request) } returns response

        val repository = UserRepositoryImpl(api, prefs)
        repository.login("Player1", "pass123")

        coVerify { api.login(request) }
        coVerify { prefs.saveUser("Player1", "token_123") }
    }

    @Test
    fun `logout clears preferences`() = runTest {
        val api = mockk<MinesweeperApi>()
        val prefs = mockk<UserPreferences>(relaxed = true)

        val repository = UserRepositoryImpl(api, prefs)
        repository.logout()

        coVerify { prefs.clearUser() }
    }

    @Test
    fun `currentUser maps from preferences`() = runTest {
        val api = mockk<MinesweeperApi>()
        val prefs = mockk<UserPreferences>()

        every { prefs.userData } returns flowOf("Player1" to "token_123")
        every { prefs.languageFlow } returns flowOf("ENGLISH")

        val repository = UserRepositoryImpl(api, prefs)
        val user = repository.currentUser.first()

        assertEquals("Player1", user?.username)
        assertEquals("token_123", user?.token)
    }
}