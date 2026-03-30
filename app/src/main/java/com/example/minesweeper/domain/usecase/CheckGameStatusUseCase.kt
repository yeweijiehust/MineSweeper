package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.GameStatus

class CheckGameStatusUseCase {
    operator fun invoke(board: Board): GameStatus {
        val flattenedCells = board.cells.flatten()

        val isMineRevealed = flattenedCells.any { it.isMine && it.isRevealed }
        if (isMineRevealed) return GameStatus.LOST

        val areAllSafeCellsRevealed = flattenedCells.none { !it.isMine && !it.isRevealed }
        if (areAllSafeCellsRevealed) return GameStatus.WON

        return GameStatus.ONGOING
    }
}