package com.example.minesweeper.presentation.store

sealed class StoreUiEvent {
    data class ShowSnackbar(val message: String) : StoreUiEvent()
}