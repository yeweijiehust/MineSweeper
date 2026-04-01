package com.example.minesweeper.presentation.auth

import app.cash.turbine.test
import com.example.minesweeper.domain.usecase.LoginUseCase
import com.example.minesweeper.domain.usecase.ObserveCurrentUserUseCase
import com.example.minesweeper.domain.usecase.SyncUserDataUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var loginUseCase: LoginUseCase
    private lateinit var observeCurrentUserUseCase: ObserveCurrentUserUseCase
    private lateinit var syncUserDataUseCase: SyncUserDataUseCase

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        loginUseCase = mockk()
        observeCurrentUserUseCase = mockk()
        syncUserDataUseCase = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login emits loading then success state and triggers sync`() = runTest {
        every { observeCurrentUserUseCase() } returns flowOf(null)
        coEvery { loginUseCase("Player1", "pass123") } coAnswers { delay(10) }

        val viewModel = AuthViewModel(loginUseCase, observeCurrentUserUseCase, syncUserDataUseCase)

        viewModel.state.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isLoading)

            viewModel.login("Player1", "pass123")

            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)
            assertEquals(null, loadingState.error)

            val successState = awaitItem()
            assertEquals(false, successState.isLoading)
            assertEquals(true, successState.isSuccess)

            cancelAndIgnoreRemainingEvents()
        }

        // Verify that user data is synchronized from the cloud upon successful login
        coVerify(exactly = 1) { syncUserDataUseCase() }
    }

    @Test
    fun `login emits error state on exception and does not sync`() = runTest {
        every { observeCurrentUserUseCase() } returns flowOf(null)
        coEvery { loginUseCase("Player1", "wrongpass") } coAnswers {
            delay(10)
            throw RuntimeException("Invalid credentials")
        }

        val viewModel = AuthViewModel(loginUseCase, observeCurrentUserUseCase, syncUserDataUseCase)

        viewModel.state.test {
            awaitItem()

            viewModel.login("Player1", "wrongpass")

            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)

            val errorState = awaitItem()
            assertEquals(false, errorState.isLoading)
            assertEquals("Invalid credentials", errorState.error)

            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 0) { syncUserDataUseCase() }
    }
}