package com.example.minesweeper.domain.model

enum class GameMode(val width: Int, val height: Int, val mineCount: Int) {
    BEGINNER(9, 9, 10),
    INTERMEDIATE(16, 16, 40),
    EXPERT(30, 16, 99)
}