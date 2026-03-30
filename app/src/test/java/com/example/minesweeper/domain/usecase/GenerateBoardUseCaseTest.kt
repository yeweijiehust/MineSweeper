package com.example.minesweeper.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class GenerateBoardUseCaseTest {

    @Test
    fun `generate board creates correct dimensions and mine count`() {
        val useCase = GenerateBoardUseCase()
        val board = useCase.invoke(width = 9, height = 9, mineCount = 10, safeX = 0, safeY = 0)

        assertEquals(9, board.width)
        assertEquals(9, board.height)
        assertEquals(81, board.cells.flatten().size)
        assertEquals(10, board.cells.flatten().count { it.isMine })
    }

    @Test
    fun `generate board ensures first click is safe`() {
        val useCase = GenerateBoardUseCase()
        val safeX = 4
        val safeY = 4
        val board = useCase.invoke(width = 9, height = 9, mineCount = 80, safeX = safeX, safeY = safeY)

        val clickedCell = board.cells[safeY][safeX]
        assertFalse(clickedCell.isMine)
    }

    @Test
    fun `generate board calculates adjacent mines correctly`() {
        val useCase = GenerateBoardUseCase()
        val board = useCase.invoke(width = 9, height = 9, mineCount = 80, safeX = 4, safeY = 4)

        val safeCell = board.cells[4][4]
        assertEquals(8, safeCell.adjacentMines)
    }
}