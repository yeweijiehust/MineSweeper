package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.Board

class ToggleFlagUseCase {
    operator fun invoke(board: Board, x: Int, y: Int): Board {
        if (x !in 0 until board.width || y !in 0 until board.height) return board

        val targetCell = board.cells[y][x]
        if (targetCell.isRevealed) return board

        val mutableCells = board.cells.map { it.toMutableList() }.toMutableList()
        mutableCells[y][x] = targetCell.copy(isFlagged = !targetCell.isFlagged)

        return board.copy(cells = mutableCells)
    }
}