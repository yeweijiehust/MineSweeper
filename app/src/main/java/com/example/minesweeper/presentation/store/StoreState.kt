package com.example.minesweeper.presentation.store

import com.example.minesweeper.domain.model.ItemType

data class StoreState(
    val coins: Int = 0,
    val inventory: Map<ItemType, Int> = emptyMap()
)