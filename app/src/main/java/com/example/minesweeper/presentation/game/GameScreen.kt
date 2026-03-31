package com.example.minesweeper.presentation.game

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minesweeper.domain.model.Cell
import com.example.minesweeper.domain.model.GameMode

@Composable
fun GameScreen(
    state: GameState,
    onCellClicked: (Int, Int) -> Unit,
    onCellLongPressed: (Int, Int) -> Unit,
    onRestartClicked: () -> Unit,
    onDifficultyChanged: (GameMode) -> Unit,
    onHistoryClicked: () -> Unit,
    onLeaderboardClicked: () -> Unit,
    onLogoutClicked: () -> Unit
) {
    var isDropdownExpanded by remember { mutableStateOf(false) }
    val horizontalScroll = rememberScrollState()
    val verticalScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Status: ${state.status.name}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Time: ${state.elapsedSeconds}s",
                    fontSize = 14.sp
                )
                Text(
                    text = "Flags: ${state.flagsPlaced} / ${state.mode.mineCount}",
                    fontSize = 14.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Row {
                    Box {
                        Button(onClick = { isDropdownExpanded = true }) {
                            Text(text = state.mode.name)
                        }
                        DropdownMenu(
                            expanded = isDropdownExpanded,
                            onDismissRequest = { isDropdownExpanded = false }
                        ) {
                            GameMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text(text = mode.name) },
                                    onClick = {
                                        onDifficultyChanged(mode)
                                        isDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onRestartClicked) {
                        Text(text = "Restart")
                    }
                }
                Row(modifier = Modifier.padding(top = 8.dp)) {
                    Button(onClick = onHistoryClicked) {
                        Text(text = "History")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onLeaderboardClicked) {
                        Text(text = "Ranks")
                    }
                }
                Button(
                    onClick = onLogoutClicked,
                    modifier = Modifier.padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text(text = "Logout", color = Color.White)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(horizontalScroll)
                .verticalScroll(verticalScroll)
        ) {
            Column {
                state.board.cells.forEach { row ->
                    Row {
                        row.forEach { cell ->
                            CellItem(
                                cell = cell,
                                modifier = Modifier.size(40.dp),
                                onCellClicked = onCellClicked,
                                onCellLongPressed = onCellLongPressed
                            )
                        }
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