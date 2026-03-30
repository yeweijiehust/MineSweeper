package com.example.minesweeper.domain.model

data class Board(
    val width: Int,
    val height: Int,
    val cells: List<List<Cell>>
)