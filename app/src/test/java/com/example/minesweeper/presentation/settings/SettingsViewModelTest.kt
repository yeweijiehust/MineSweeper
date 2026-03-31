package com.example.minesweeper.presentation.settings

import com.example.minesweeper.domain.usecase.LogoutUseCase
import com.example.minesweeper.domain.usecase.ObserveCurrentUserUseCase
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onLogoutClicked calls logout use case`() = runTest {
        val logoutUseCase = mockk<LogoutUseCase>(relaxed = true)
        val observeCurrentUserUseCase = mockk<ObserveCurrentUserUseCase>(relaxed = true)
        val viewModel = SettingsViewModel(logoutUseCase, observeCurrentUserUseCase)

        viewModel.onLogoutClicked()

        coVerify(exactly = 1) { logoutUseCase() }
    }
}