package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.User
import com.example.minesweeper.domain.repository.UserRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthUseCasesTest {

    @Test
    fun `login invokes repository login`() = runTest {
        val repository = mockk<UserRepository>(relaxed = true)
        val useCase = LoginUseCase(repository)

        useCase("PlayerOne", "password123")

        coVerify { repository.login("PlayerOne", "password123") }
    }

    @Test
    fun `logout invokes repository logout`() = runTest {
        val repository = mockk<UserRepository>(relaxed = true)
        val useCase = LogoutUseCase(repository)

        useCase()

        coVerify { repository.logout() }
    }

    @Test
    fun `observe user returns flow from repository`() = runTest {
        val repository = mockk<UserRepository>()
        val expectedUser = User("PlayerOne", "token_abc123")
        every { repository.currentUser } returns flowOf(expectedUser)

        val useCase = ObserveCurrentUserUseCase(repository)
        val user = useCase().first()

        assertEquals("PlayerOne", user?.username)
        assertEquals("token_abc123", user?.token)
    }
}