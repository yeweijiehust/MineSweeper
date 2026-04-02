package com.example.minesweeper.presentation.settings

import app.cash.turbine.test
import com.example.minesweeper.domain.audio.AudioController
import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.domain.model.DailyCheckInResult
import com.example.minesweeper.domain.model.User
import com.example.minesweeper.domain.usecase.ChangeLanguageUseCase
import com.example.minesweeper.domain.usecase.DailyCheckInUseCase
import com.example.minesweeper.domain.usecase.LogoutUseCase
import com.example.minesweeper.domain.usecase.ObserveCurrentUserUseCase
import com.example.minesweeper.domain.usecase.ObserveLanguageUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    private fun createViewModel(
        logoutUseCase: LogoutUseCase = mockk(relaxed = true),
        observeCurrentUserUseCase: ObserveCurrentUserUseCase = mockk(relaxed = true),
        dailyCheckInUseCase: DailyCheckInUseCase = mockk(relaxed = true),
        changeLanguageUseCase: ChangeLanguageUseCase = mockk(relaxed = true),
        observeLanguageUseCase: ObserveLanguageUseCase = mockk(),
        audioController: AudioController = mockk(relaxed = true)
    ): SettingsViewModel {
        every { observeLanguageUseCase() } returns flowOf(AppLanguage.ENGLISH)
        every { audioController.isBgmEnabled } returns flowOf(true)
        every { audioController.isSfxEnabled } returns flowOf(true)

        return SettingsViewModel(
            logoutUseCase,
            observeCurrentUserUseCase,
            dailyCheckInUseCase,
            changeLanguageUseCase,
            observeLanguageUseCase,
            audioController
        )
    }

    @Test
    fun `onLogoutClicked calls logout use case`() = runTest {
        val logoutUseCase = mockk<LogoutUseCase>(relaxed = true)
        val viewModel = createViewModel(logoutUseCase = logoutUseCase)

        viewModel.onLogoutClicked()

        coVerify(exactly = 1) { logoutUseCase() }
    }

    @Test
    fun `onCheckInClicked as guest emits login required message`() = runTest {
        val observeCurrentUserUseCase = mockk<ObserveCurrentUserUseCase>()
        val dailyCheckInUseCase = mockk<DailyCheckInUseCase>(relaxed = true)

        every { observeCurrentUserUseCase() } returns flowOf(null)

        val viewModel = createViewModel(
            observeCurrentUserUseCase = observeCurrentUserUseCase,
            dailyCheckInUseCase = dailyCheckInUseCase
        )

        viewModel.uiEvent.test {
            viewModel.onCheckInClicked()

            val event = awaitItem() as SettingsUiEvent.ShowSnackbar
            assertEquals("You must be logged in to check in!", event.message)

            coVerify(exactly = 0) { dailyCheckInUseCase() }
        }
    }

    @Test
    fun `onCheckInClicked as user on successful check in emits reward message`() = runTest {
        val observeCurrentUserUseCase = mockk<ObserveCurrentUserUseCase>()
        val dailyCheckInUseCase = mockk<DailyCheckInUseCase>()

        every { observeCurrentUserUseCase() } returns flowOf(User("Player1", "token"))
        coEvery { dailyCheckInUseCase(any()) } returns DailyCheckInResult(success = true, coinsRewarded = 50)

        val viewModel = createViewModel(
            observeCurrentUserUseCase = observeCurrentUserUseCase,
            dailyCheckInUseCase = dailyCheckInUseCase
        )

        viewModel.uiEvent.test {
            viewModel.onCheckInClicked()

            val event = awaitItem() as SettingsUiEvent.ShowSnackbar
            assertEquals("Checked in successfully! +50 Coins", event.message)

            coVerify(exactly = 1) { dailyCheckInUseCase(any()) }
        }
    }

    @Test
    fun `onCheckInClicked as user when already checked in emits error message`() = runTest {
        val observeCurrentUserUseCase = mockk<ObserveCurrentUserUseCase>()
        val dailyCheckInUseCase = mockk<DailyCheckInUseCase>()

        every { observeCurrentUserUseCase() } returns flowOf(User("Player1", "token"))
        coEvery { dailyCheckInUseCase(any()) } returns DailyCheckInResult(success = false, coinsRewarded = 0)

        val viewModel = createViewModel(
            observeCurrentUserUseCase = observeCurrentUserUseCase,
            dailyCheckInUseCase = dailyCheckInUseCase
        )

        viewModel.uiEvent.test {
            viewModel.onCheckInClicked()

            val event = awaitItem() as SettingsUiEvent.ShowSnackbar
            assertEquals("You have already checked in today.", event.message)
        }
    }

    @Test
    fun `onLanguageSelected calls change language use case`() = runTest {
        val changeLanguageUseCase = mockk<ChangeLanguageUseCase>(relaxed = true)
        val viewModel = createViewModel(changeLanguageUseCase = changeLanguageUseCase)

        viewModel.onLanguageSelected(AppLanguage.SPANISH)

        coVerify(exactly = 1) { changeLanguageUseCase(AppLanguage.SPANISH) }
    }

    @Test
    fun `onToggleBgm calls audio controller`() = runTest {
        val audioController = mockk<AudioController>(relaxed = true)
        val viewModel = createViewModel(audioController = audioController)

        viewModel.onToggleBgm()

        coVerify(exactly = 1) { audioController.toggleBgm() }
    }

    @Test
    fun `onToggleSfx calls audio controller`() = runTest {
        val audioController = mockk<AudioController>(relaxed = true)
        val viewModel = createViewModel(audioController = audioController)

        viewModel.onToggleSfx()

        coVerify(exactly = 1) { audioController.toggleSfx() }
    }
}