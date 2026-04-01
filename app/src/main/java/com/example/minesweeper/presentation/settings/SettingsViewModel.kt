package com.example.minesweeper.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minesweeper.domain.usecase.DailyCheckInUseCase
import com.example.minesweeper.domain.usecase.LogoutUseCase
import com.example.minesweeper.domain.usecase.ObserveCurrentUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    private val observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val dailyCheckInUseCase: DailyCheckInUseCase
) : ViewModel() {

    val currentUser = observeCurrentUserUseCase()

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
}