package com.example.minesweeper.presentation.game

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minesweeper.domain.model.Cell

@Composable
fun GameScreen(
    state: GameState,
    onCellClicked: (Int, Int) -> Unit,
    onCellLongPressed: (Int, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Status: ${state.status.name}",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = "Flags Placed: ${state.flagsPlaced}",
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            state.board.cells.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { cell ->
                        CellItem(
                            cell = cell,
                            modifier = Modifier.weight(1f),
                            onCellClicked = onCellClicked,
                            onCellLongPressed = onCellLongPressed
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CellItem(
    cell: Cell,
    modifier: Modifier = Modifier,
    onCellClicked: (Int, Int) -> Unit,
    onCellLongPressed: (Int, Int) -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .testTag("Cell_${cell.x}_${cell.y}")
            .border(1.dp, Color.Gray)
            .background(if (cell.isRevealed) Color.LightGray else Color.DarkGray)
            .combinedClickable(
                onClick = { onCellClicked(cell.x, cell.y) },
                onLongClick = { onCellLongPressed(cell.x, cell.y) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.testTag("Cell"))

        if (cell.isRevealed) {
            if (cell.isMine) {
                Text(text = "💣")
            } else if (cell.adjacentMines > 0) {
                Text(
                    text = cell.adjacentMines.toString(),
                    color = Color.Blue,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (cell.isFlagged) {
            Text(text = "🚩")
        }
    }
}