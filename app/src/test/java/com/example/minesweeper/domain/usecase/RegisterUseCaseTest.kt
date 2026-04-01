package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.repository.UserRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class RegisterUseCaseTest {

    @Test
    fun `register invokes repository register`() = runTest {
        val repository = mockk<UserRepository>(relaxed = true)
        val useCase = RegisterUseCase(repository)

        useCase("NewPlayer", "securePass123")

        coVerify(exactly = 1) { repository.register("NewPlayer", "securePass123") }
    }
}