package com.example.minesweeper.presentation.game

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.minesweeper.domain.model.Cell
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameStatus
import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.presentation.theme.AppStrings
import com.example.minesweeper.presentation.theme.LocalAppStrings

@Composable
fun GameScreen(
    state: GameState,
    onCellClicked: (Int, Int) -> Unit,
    onCellLongPressed: (Int, Int) -> Unit,
    onRestartClicked: () -> Unit,
    onDifficultyChanged: (GameMode) -> Unit,
    onSettingsClicked: () -> Unit,
    onItemClicked: (ItemType) -> Unit,
    onDismissGameOverDialog: () -> Unit
) {
    val strings = LocalAppStrings.current

    if (state.isGameOverDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissGameOverDialog,
            title = { Text(text = strings.gameOver, fontWeight = FontWeight.Bold) },
            text = {
                val message = if (state.status == GameStatus.WON) strings.youWon else strings.youLost
                Text(text = message, fontSize = 18.sp)
            },
            confirmButton = {
                Button(onClick = onRestartClicked) { Text(text = strings.playAgain) }
            },
            dismissButton = {
                TextButton(onClick = onDismissGameOverDialog) { Text(text = strings.close) }
            }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Adaptive Layout Logic: If screen is wide (>= 600dp or Landscape), use Two-Pane layout
        val isLargeScreen = maxWidth >= 600.dp && maxWidth > maxHeight

        if (isLargeScreen) {
            // --- TABLET / LANDSCAPE LAYOUT ---
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Panel: Controls & Items
                Column(
                    modifier = Modifier
                        .width(250.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    GameStats(state, strings)
                    GameControls(state, strings, true, onDifficultyChanged, onSettingsClicked, onRestartClicked)
                    PowerUps(state, strings, onItemClicked)
                }

                // Right Panel: The Board
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    GameBoard(state, onCellClicked, onCellLongPressed)
                }
            }
        } else {
            // --- PHONE PORTRAIT LAYOUT ---
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    GameStats(state, strings)
                    GameControls(state, strings, false, onDifficultyChanged, onSettingsClicked, onRestartClicked)
                }

                Box(modifier = Modifier.padding(bottom = 16.dp)) {
                    PowerUps(state, strings, onItemClicked)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    GameBoard(state, onCellClicked, onCellLongPressed)
                }
            }
        }
    }
}

@Composable
fun GameStats(state: GameState, strings: AppStrings) {
    Column {
        Text(text = "${strings.status}: ${state.status.name}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = "${strings.time}: ${state.elapsedSeconds}s", fontSize = 14.sp)
        Text(text = "${strings.flags}: ${state.flagsPlaced} / ${state.mode.mineCount}", fontSize = 14.sp)
        if (state.usedItem) {
            Text(text = strings.rankedOff, fontSize = 14.sp, color = Color.Red, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GameControls(
    state: GameState,
    strings: AppStrings,
    isLargeScreen: Boolean,
    onDifficultyChanged: (GameMode) -> Unit,
    onSettingsClicked: () -> Unit,
    onRestartClicked: () -> Unit
) {
    var isDropdownExpanded by remember { mutableStateOf(false) }

    // Align to the left on large screens, align to the right on small portrait screens
    val alignment = if (isLargeScreen) Alignment.Start else Alignment.End

    Column(horizontalAlignment = alignment) {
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
            Button(onClick = onSettingsClicked) {
                Text(text = strings.menu)
            }
        }
        Button(
            onClick = onRestartClicked,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(text = strings.restart)
        }
    }
}

@Composable
fun PowerUps(state: GameState, strings: AppStrings, onItemClicked: (ItemType) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val shieldCount = state.inventory[ItemType.SHIELD] ?: 0
        val scannerCount = state.inventory[ItemType.SCANNER] ?: 0

        Button(
            onClick = { onItemClicked(ItemType.SHIELD) },
            enabled = shieldCount > 0 && !state.isShieldActive,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.isShieldActive) Color.Blue else Color.DarkGray
            ),
            modifier = Modifier.weight(1f)
        ) {
            Text(text = if (state.isShieldActive) strings.shieldOn else "${strings.shield} ($shieldCount)")
        }

        Button(
            onClick = { onItemClicked(ItemType.SCANNER) },
            enabled = scannerCount > 0 && !state.isScannerActive,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.isScannerActive) Color.Blue else Color.DarkGray
            ),
            modifier = Modifier.weight(1f)
        ) {
            Text(text = if (state.isScannerActive) strings.scannerOn else "${strings.scan} ($scannerCount)")
        }
    }
}

@Composable
fun GameBoard(
    state: GameState,
    onCellClicked: (Int, Int) -> Unit,
    onCellLongPressed: (Int, Int) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val isPortrait = maxWidth < maxHeight
        val isBoardLandscape = state.board.width > state.board.height
        val shouldTranspose = isPortrait && isBoardLandscape

        val visualWidth = if (shouldTranspose) state.board.height else state.board.width
        val visualHeight = if (shouldTranspose) state.board.width else state.board.height

        val cellWidth = maxWidth / visualWidth.coerceAtLeast(1)
        val cellHeight = maxHeight / visualHeight.coerceAtLeast(1)
        val cellSize = min(cellWidth, cellHeight)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column {
                for (vY in 0 until visualHeight) {
                    Row {
                        for (vX in 0 until visualWidth) {
                            val actualX = if (shouldTranspose) vY else vX
                            val actualY = if (shouldTranspose) vX else vY
                            val cell = state.board.cells[actualY][actualX]

                            CellItem(
                                cell = cell,
                                modifier = Modifier.size(cellSize),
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
    BoxWithConstraints(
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

        val dynamicFontSize = with(LocalDensity.current) {
            (maxHeight.toPx() * 0.45f).toSp()
        }

        if (cell.isRevealed) {
            if (cell.isMine) {
                Text(text = "💣", fontSize = dynamicFontSize)
            } else if (cell.adjacentMines > 0) {
                Text(
                    text = cell.adjacentMines.toString(),
                    color = Color.Blue,
                    fontWeight = FontWeight.Bold,
                    fontSize = dynamicFontSize
                )
            }
        } else if (cell.isFlagged) {
            Text(text = "🚩", fontSize = dynamicFontSize)
        }
    }
}