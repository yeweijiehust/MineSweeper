package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell
import com.example.minesweeper.domain.model.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CheckGameStatusUseCaseTest {

    @Test
    fun `revealed mine returns LOST`() {
        val useCase = CheckGameStatusUseCase()
        val board = Board(1, 1, listOf(listOf(Cell(0, 0, isMine = true, isRevealed = true))))

        val status = useCase(board)

        assertEquals(GameStatus.LOST, status)
    }

    @Test
    fun `all safe cells revealed returns WON`() {
        val useCase = CheckGameStatusUseCase()
        val board = Board(
            width = 2,
            height = 1,
            cells = listOf(listOf(
                Cell(0, 0, isMine = true, isRevealed = false),
                Cell(1, 0, isMine = false, isRevealed = true)
            ))
        )

        val status = useCase(board)

        assertEquals(GameStatus.WON, status)
    }

    @Test
    fun `safe cells remaining returns ONGOING`() {
        val useCase = CheckGameStatusUseCase()
        val board = Board(
            width = 2,
            height = 1,
            cells = listOf(listOf(
                Cell(0, 0, isMine = true, isRevealed = false),
                Cell(1, 0, isMine = false, isRevealed = false)
            ))
        )

        val status = useCase(board)

        assertEquals(GameStatus.ONGOING, status)
    }
}