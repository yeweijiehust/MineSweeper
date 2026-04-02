package com.example.minesweeper.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minesweeper.domain.audio.AudioController
import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.domain.usecase.ChangeLanguageUseCase
import com.example.minesweeper.domain.usecase.DailyCheckInUseCase
import com.example.minesweeper.domain.usecase.LogoutUseCase
import com.example.minesweeper.domain.usecase.ObserveCurrentUserUseCase
import com.example.minesweeper.domain.usecase.ObserveLanguageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    private val observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val dailyCheckInUseCase: DailyCheckInUseCase,
    private val changeLanguageUseCase: ChangeLanguageUseCase,
    observeLanguageUseCase: ObserveLanguageUseCase,
    private val audioController: AudioController
) : ViewModel() {

    val currentUser = observeCurrentUserUseCase()
    val currentLanguage: Flow<AppLanguage> = observeLanguageUseCase()

    val isBgmEnabled: Flow<Boolean> = audioController.isBgmEnabled
    val isSfxEnabled: Flow<Boolean> = audioController.isSfxEnabled

    private val _uiEvent = Channel<SettingsUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onLogoutClicked() {
        viewModelScope.launch {
            logoutUseCase()
        }
    }

    fun onCheckInClicked() {
        viewModelScope.launch {
            val user = observeCurrentUserUseCase().firstOrNull()

            if (user == null) {
                _uiEvent.send(SettingsUiEvent.ShowSnackbar("You must be logged in to check in!"))
                return@launch
            }

            val result = dailyCheckInUseCase()
            if (result.success) {
                _uiEvent.send(SettingsUiEvent.ShowSnackbar("Checked in successfully! +${result.coinsRewarded} Coins"))
            } else {
                _uiEvent.send(SettingsUiEvent.ShowSnackbar("You have already checked in today."))
            }
        }
    }

    fun onLanguageSelected(language: AppLanguage) {
        viewModelScope.launch {
            changeLanguageUseCase(language)
        }
    }

    fun onToggleBgm() {
        viewModelScope.launch {
            audioController.toggleBgm()
        }
    }

    fun onToggleSfx() {
        viewModelScope.launch {
            audioController.toggleSfx()
        }
    }
}