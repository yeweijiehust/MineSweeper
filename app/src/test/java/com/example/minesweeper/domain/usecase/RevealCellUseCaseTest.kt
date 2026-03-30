package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RevealCellUseCaseTest {

    @Test
    fun `reveal normal safe cell only reveals target cell`() {
        val useCase = RevealCellUseCase()
        val board = createTestBoard()

        val newBoard = useCase(board, 1, 1)

        assertTrue(newBoard.cells[1][1].isRevealed)
        assertFalse(newBoard.cells[0][0].isRevealed)
        assertFalse(newBoard.cells[2][2].isRevealed)
    }

    @Test
    fun `reveal empty cell triggers flood fill`() {
        val useCase = RevealCellUseCase()
        val board = createTestBoard()

        val newBoard = useCase(board, 2, 2)

        assertTrue(newBoard.cells[2][2].isRevealed)
        assertTrue(newBoard.cells[1][2].isRevealed)
        assertTrue(newBoard.cells[2][1].isRevealed)
        assertTrue(newBoard.cells[1][1].isRevealed)
        assertTrue(newBoard.cells[0][2].isRevealed)
        assertTrue(newBoard.cells[0][1].isRevealed)
        assertTrue(newBoard.cells[2][0].isRevealed)
        assertFalse(newBoard.cells[0][0].isRevealed)
    }

    @Test
    fun `reveal flagged cell does nothing`() {
        val useCase = RevealCellUseCase()
        val board = createTestBoard().let { b ->
            val mutableCells = b.cells.map { row -> row.toMutableList() }.toMutableList()
            mutableCells[1][1] = mutableCells[1][1].copy(isFlagged = true)
            b.copy(cells = mutableCells)
        }

        val newBoard = useCase(board, 1, 1)

        assertFalse(newBoard.cells[1][1].isRevealed)
    }

    private fun createTestBoard(): Board {
        val cells = listOf(
            listOf(
                Cell(0, 0, isMine = true, adjacentMines = 0),
                Cell(1, 0, adjacentMines = 1),
                Cell(2, 0, adjacentMines = 0)
            ),
            listOf(
                Cell(0, 1, adjacentMines = 1),
                Cell(1, 1, adjacentMines = 1),
                Cell(2, 1, adjacentMines = 0)
            ),
            listOf(
                Cell(0, 2, adjacentMines = 0),
                Cell(1, 2, adjacentMines = 0),
                Cell(2, 2, adjacentMines = 0)
            )
        )
        return Board(3, 3, cells)
    }
}