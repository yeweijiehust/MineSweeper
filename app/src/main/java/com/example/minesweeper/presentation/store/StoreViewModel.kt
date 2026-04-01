package com.example.minesweeper.presentation.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.domain.usecase.ObserveCoinsUseCase
import com.example.minesweeper.domain.usecase.ObserveInventoryUseCase
import com.example.minesweeper.domain.usecase.PurchaseItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreViewModel @Inject constructor(
    observeCoinsUseCase: ObserveCoinsUseCase,
    observeInventoryUseCase: ObserveInventoryUseCase,
    private val purchaseItemUseCase: PurchaseItemUseCase
) : ViewModel() {

    val state: StateFlow<StoreState> = combine(
        observeCoinsUseCase(),
        observeInventoryUseCase()
    ) { coins, inventory ->
        StoreState(coins = coins, inventory = inventory)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StoreState()
    )

    private val _uiEvent = Channel<StoreUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onPurchaseClicked(itemType: ItemType) {
        viewModelScope.launch {
            val success = purchaseItemUseCase(itemType)
            if (success) {
                _uiEvent.send(StoreUiEvent.ShowSnackbar("Successfully purchased ${itemType.name}!"))
            } else {
                _uiEvent.send(StoreUiEvent.ShowSnackbar("Not enough coins to purchase ${itemType.name}."))
            }
        }
    }
}