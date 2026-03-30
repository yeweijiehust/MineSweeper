package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell

class GenerateBoardUseCase {
    operator fun invoke(width: Int, height: Int, mineCount: Int, safeX: Int, safeY: Int): Board {
        val totalCells = width * height
        val safeIndex = safeY * width + safeX
        val actualMineCount = mineCount.coerceAtMost(totalCells - 1)

        val possiblePositions = (0 until totalCells).filter { it != safeIndex }
        val minePositions = possiblePositions.shuffled().take(actualMineCount).toSet()

        val cells = List(height) { y ->
            List(width) { x ->
                val isMine = minePositions.contains(y * width + x)
                var adjacentMines = 0

                if (!isMine) {
                    for (dy in -1..1) {
                        for (dx in -1..1) {
                            if (dx == 0 && dy == 0) continue
                            val nx = x + dx
                            val ny = y + dy
                            if (nx in 0 until width && ny in 0 until height) {
                                if (minePositions.contains(ny * width + nx)) {
                                    adjacentMines++
                                }
                            }
                        }
                    }
                }

                Cell(
                    x = x,
                    y = y,
                    isMine = isMine,
                    adjacentMines = adjacentMines
                )
            }
        }

        return Board(
            width = width,
            height = height,
            cells = cells
        )
    }
}