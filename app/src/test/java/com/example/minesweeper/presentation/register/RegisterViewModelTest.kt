package com.example.minesweeper.presentation.register

import app.cash.turbine.test
import com.example.minesweeper.domain.usecase.ObserveCurrentUserUseCase
import com.example.minesweeper.domain.usecase.RegisterUseCase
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
class RegisterViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var registerUseCase: RegisterUseCase
    private lateinit var observeCurrentUserUseCase: ObserveCurrentUserUseCase
    private lateinit var syncUserDataUseCase: SyncUserDataUseCase

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        registerUseCase = mockk()
        observeCurrentUserUseCase = mockk()
        syncUserDataUseCase = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `register emits loading then success state and triggers sync`() = runTest {
        every { observeCurrentUserUseCase() } returns flowOf(null)
        coEvery { registerUseCase("NewPlayer", "pass123") } coAnswers { delay(10) }

        val viewModel = RegisterViewModel(registerUseCase, observeCurrentUserUseCase, syncUserDataUseCase)

        viewModel.state.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isLoading)

            viewModel.register("NewPlayer", "pass123")

            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)
            assertEquals(null, loadingState.error)

            val successState = awaitItem()
            assertEquals(false, successState.isLoading)
            assertEquals(true, successState.isSuccess)

            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { syncUserDataUseCase() }
    }

    @Test
    fun `register emits error state when username already exists and does not sync`() = runTest {
        every { observeCurrentUserUseCase() } returns flowOf(null)
        coEvery { registerUseCase("ExistingPlayer", "pass123") } coAnswers {
            delay(10)
            throw RuntimeException("Username already exists")
        }

        val viewModel = RegisterViewModel(registerUseCase, observeCurrentUserUseCase, syncUserDataUseCase)

        viewModel.state.test {
            awaitItem()

            viewModel.register("ExistingPlayer", "pass123")

            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)

            val errorState = awaitItem()
            assertEquals(false, errorState.isLoading)
            assertEquals("Username already exists", errorState.error)

            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 0) { syncUserDataUseCase() }
    }
}