package com.example.minesweeper.presentation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.domain.model.Board
import com.example.minesweeper.domain.model.Cell
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameRecord
import com.example.minesweeper.domain.model.LeaderboardEntry
import com.example.minesweeper.domain.model.User
import com.example.minesweeper.presentation.game.GameScreen
import com.example.minesweeper.presentation.game.GameState
import com.example.minesweeper.presentation.history.HistoryScreen
import com.example.minesweeper.presentation.history.HistoryState
import com.example.minesweeper.presentation.leaderboard.LeaderboardScreen
import com.example.minesweeper.presentation.leaderboard.LeaderboardState
import com.example.minesweeper.presentation.settings.SettingsScreen
import com.example.minesweeper.presentation.theme.LocalAppStrings
import com.example.minesweeper.presentation.theme.englishStrings
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createTestBoard(width: Int, height: Int): Board {
        return Board(
            width = width,
            height = height,
            cells = List(height) { y ->
                List(width) { x ->
                    val isRevealed = (x + y) % 2 == 0
                    val adjacentMines = if (isRevealed) (x % 3) else 0
                    Cell(
                        x = x,
                        y = y,
                        isRevealed = isRevealed,
                        adjacentMines = adjacentMines
                    )
                }
            }
        )
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xhdpi")
    fun snapGameScreen_PhonePortrait() {
        var gameState by mutableStateOf(GameState(board = createTestBoard(9, 9)))

        composeRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides englishStrings) {
                GameScreen(
                    state = gameState,
                    onCellClicked = { _, _ -> },
                    onCellLongPressed = { _, _ -> },
                    onRestartClicked = {},
                    onDifficultyChanged = {},
                    onSettingsClicked = {},
                    onItemClicked = {},
                    onDismissGameOverDialog = {}
                )
            }
        }

        GameMode.entries.forEach { mode ->
            gameState = GameState(
                board = createTestBoard(mode.width, mode.height),
                mode = mode
            )
            composeRule.waitForIdle()
            composeRule.onRoot().captureRoboImage("src/test/snapshots/images/GameScreen_PhonePortrait_${mode.name}.png")
        }
    }

    @Test
    @Config(qualifiers = "w851dp-h393dp-land-xhdpi")
    fun snapGameScreen_PhoneLandscape() {
        var gameState by mutableStateOf(GameState(board = createTestBoard(9, 9)))

        composeRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides englishStrings) {
                GameScreen(
                    state = gameState,
                    onCellClicked = { _, _ -> },
                    onCellLongPressed = { _, _ -> },
                    onRestartClicked = {},
                    onDifficultyChanged = {},
                    onSettingsClicked = {},
                    onItemClicked = {},
                    onDismissGameOverDialog = {}
                )
            }
        }

        GameMode.entries.forEach { mode ->
            gameState = GameState(
                board = createTestBoard(mode.width, mode.height),
                mode = mode
            )
            composeRule.waitForIdle()
            composeRule.onRoot().captureRoboImage("src/test/snapshots/images/GameScreen_PhoneLandscape_${mode.name}.png")
        }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-xhdpi")
    fun snapGameScreen_TabletLandscape() {
        var gameState by mutableStateOf(GameState(board = createTestBoard(9, 9)))

        composeRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides englishStrings) {
                GameScreen(
                    state = gameState,
                    onCellClicked = { _, _ -> },
                    onCellLongPressed = { _, _ -> },
                    onRestartClicked = {},
                    onDifficultyChanged = {},
                    onSettingsClicked = {},
                    onItemClicked = {},
                    onDismissGameOverDialog = {}
                )
            }
        }

        GameMode.entries.forEach { mode ->
            gameState = GameState(
                board = createTestBoard(mode.width, mode.height),
                mode = mode
            )
            composeRule.waitForIdle()
            composeRule.onRoot().captureRoboImage("src/test/snapshots/images/GameScreen_TabletLandscape_${mode.name}.png")
        }
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xhdpi")
    fun snapSettingsScreen() {
        composeRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides englishStrings) {
                SettingsScreen(
                    currentUser = User("ProPlayer99", "token"),
                    currentLanguage = AppLanguage.ENGLISH,
                    uiEvent = emptyFlow(),
                    onBackClicked = {},
                    onLoginClicked = {},
                    onLogoutClicked = {},
                    onHistoryClicked = {},
                    onLeaderboardClicked = {},
                    onCheckInClicked = {},
                    onStoreClicked = {},
                    onHelperClicked = {},
                    onLanguageSelected = {},
                    isBgmEnabled = true,
                    isSfxEnabled = true,
                    onToggleBgm = {},
                    onToggleSfx = {}
                )
            }
        }

        composeRule.onRoot().captureRoboImage("src/test/snapshots/images/SettingsScreen.png")
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xhdpi")
    fun snapHistoryScreen() {
        val historyState = HistoryState(
            records = listOf(
                GameRecord(1, 1700000000000L, 45, true, GameMode.INTERMEDIATE),
                GameRecord(2, 1690000000000L, 120, false, GameMode.EXPERT),
                GameRecord(3, 1680000000000L, 15, true, GameMode.BEGINNER)
            )
        )

        composeRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides englishStrings) {
                HistoryScreen(
                    state = historyState,
                    onBackClicked = {}
                )
            }
        }

        composeRule.onRoot().captureRoboImage("src/test/snapshots/images/HistoryScreen.png")
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-port-xhdpi")
    fun snapLeaderboardScreen() {
        val leaderboardState = LeaderboardState(
            isLoading = false,
            entries = listOf(
                LeaderboardEntry("SpeedRunner99", 32, 1700000000000L),
                LeaderboardEntry("ProPlayer99", 45, 1690000000000L),
                LeaderboardEntry("Guest1234", 89, 1680000000000L)
            ),
            error = null
        )

        composeRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides englishStrings) {
                LeaderboardScreen(
                    state = leaderboardState,
                    onFetchLeaderboard = {},
                    onBackClicked = {}
                )
            }
        }

        composeRule.onRoot().captureRoboImage("src/test/snapshots/images/LeaderboardScreen.png")
    }
}