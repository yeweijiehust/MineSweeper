package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.Board

class RevealCellUseCase {
    operator fun invoke(board: Board, x: Int, y: Int): Board {
        if (x !in 0 until board.width || y !in 0 until board.height) return board

        val initialCell = board.cells[y][x]
        if (initialCell.isRevealed || initialCell.isFlagged) return board

        val mutableCells = board.cells.map { it.toMutableList() }.toMutableList()

        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.addLast(Pair(x, y))

        mutableCells[y][x] = mutableCells[y][x].copy(isRevealed = true)

        while (queue.isNotEmpty()) {
            val (cx, cy) = queue.removeFirst()
            val cell = mutableCells[cy][cx]

            if (cell.adjacentMines == 0 && !cell.isMine) {
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        if (dx == 0 && dy == 0) continue
                        val nx = cx + dx
                        val ny = cy + dy

                        if (nx in 0 until board.width && ny in 0 until board.height) {
                            val neighbor = mutableCells[ny][nx]
                            if (!neighbor.isRevealed && !neighbor.isFlagged) {
                                mutableCells[ny][nx] = neighbor.copy(isRevealed = true)

                                if (neighbor.adjacentMines == 0 && !neighbor.isMine) {
                                    queue.addLast(Pair(nx, ny))
                                }
                            }
                        }
                    }
                }
            }
        }

        return board.copy(cells = mutableCells)
    }
}