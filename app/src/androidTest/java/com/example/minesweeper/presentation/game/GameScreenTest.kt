package com.example.minesweeper.presentation.game

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GameScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun gameScreenDisplaysCorrectNumberOfCells() {
        val board = createTestBoard(9, 9)
        val state = GameState(board = board)

        composeTestRule.setContent {
            GameScreen(
                state = state,
                onCellClicked = { _, _ -> },
                onCellLongPressed = { _, _ -> },
                onRestartClicked = {},
                onDifficultyChanged = {},
                onSettingsClicked = {},
                onItemClicked = {},
                onDismissGameOverDialog = {}
            )
        }

        composeTestRule.onAllNodesWithTag("Cell", useUnmergedTree = true).assertCountEquals(81)
    }

    @Test
    fun clickingCellTriggersCallbackWithCorrectCoordinates() {
        val board = createTestBoard(2, 2)
        val state = GameState(board = board)
        var clickedX = -1
        var clickedY = -1

        composeTestRule.setContent {
            GameScreen(
                state = state,
                onCellClicked = { x, y ->
                    clickedX = x
                    clickedY = y
                },
                onCellLongPressed = { _, _ -> },
                onRestartClicked = {},
                onDifficultyChanged = {},
                onSettingsClicked = {},
                onItemClicked = {},
                onDismissGameOverDialog = {}
            )
        }

        composeTestRule.onNodeWithTag("Cell_1_1").performClick()

        assertEquals(1, clickedX)
        assertEquals(1, clickedY)
    }

    @Test
    fun longPressingCellTriggersLongPressCallback() {
        val board = createTestBoard(2, 2)
        val state = GameState(board = board)
        var longPressedX = -1
        var longPressedY = -1

        composeTestRule.setContent {
            GameScreen(
                state = state,
                onCellClicked = { _, _ -> },
                onCellLongPressed = { x, y ->
                    longPressedX = x
                    longPressedY = y
                },
                onRestartClicked = {},
                onDifficultyChanged = {},
                onSettingsClicked = {},
                onItemClicked = {},
                onDismissGameOverDialog = {}
            )
        }

        composeTestRule.onNodeWithTag("Cell_0_0").performTouchInput {
            longClick()
        }

        assertEquals(0, longPressedX)
        assertEquals(0, longPressedY)
    }

    private fun createTestBoard(width: Int, height: Int): Board {
        val cells = List(height) { y ->
            List(width) { x ->
                Cell(x = x, y = y)
            }
        }
        return Board(width = width, height = height, cells = cells)
    }
}