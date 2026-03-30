package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToggleFlagUseCaseTest {

    @Test
    fun `toggle unrevealed cell adds flag`() {
        val useCase = ToggleFlagUseCase()
        val board = createSingleCellBoard(isRevealed = false, isFlagged = false)

        val newBoard = useCase(board, 0, 0)

        assertTrue(newBoard.cells[0][0].isFlagged)
    }

    @Test
    fun `toggle flagged cell removes flag`() {
        val useCase = ToggleFlagUseCase()
        val board = createSingleCellBoard(isRevealed = false, isFlagged = true)

        val newBoard = useCase(board, 0, 0)

        assertFalse(newBoard.cells[0][0].isFlagged)
    }

    @Test
    fun `toggle revealed cell does nothing`() {
        val useCase = ToggleFlagUseCase()
        val board = createSingleCellBoard(isRevealed = true, isFlagged = false)

        val newBoard = useCase(board, 0, 0)

        assertFalse(newBoard.cells[0][0].isFlagged)
    }

    private fun createSingleCellBoard(isRevealed: Boolean, isFlagged: Boolean): Board {
        return Board(
            width = 1,
            height = 1,
            cells = listOf(listOf(Cell(0, 0, isRevealed = isRevealed, isFlagged = isFlagged)))
        )
    }
}