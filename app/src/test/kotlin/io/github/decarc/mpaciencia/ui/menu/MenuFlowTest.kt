package io.github.decarc.mpaciencia.ui.menu

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.decarc.mpaciencia.GiftOpenedRule
import io.github.decarc.mpaciencia.MainActivity
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.ui.theme.MPacienciaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w869dp-h411dp-land-xxhdpi")
class NewGameDialogTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `new game dialog hides the number but plays it`() {
        var played: Int? = null
        rule.setContent {
            MPacienciaTheme {
                NewGameDialog(DrawMode.ONE, gameInProgress = false, onPlay = { n, _ -> played = n }, onDismiss = {}, initialNumber = 220)
            }
        }
        rule.onAllNodesWithTag("game-number").assertCountEquals(0)
        rule.onAllNodesWithText("220", substring = true).assertCountEquals(0)
        rule.onAllNodes(hasSetTextAction()).assertCountEquals(0)
        rule.onAllNodesWithTag("game-number-edit").assertCountEquals(0)
        rule.onNodeWithTag("dialog-play").performClick()
        rule.waitForIdle()
        assertEquals(220, played)
    }
}

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w869dp-h411dp-land-xxhdpi")
class MenuFlowTest {
    @get:Rule(order = 0)
    val gift = GiftOpenedRule()

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    private fun startNewGame() {
        rule.onNodeWithTag("menu-new").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("dialog-play").performClick()
        rule.waitForIdle()
    }

    @Test
    fun `menu hides Continuar without a saved game`() {
        rule.onAllNodesWithTag("menu-continue").assertCountEquals(0)
        rule.onNodeWithTag("menu-new").assertExists()
    }

    @Test
    fun `Ranking button opens the ranking screen`() {
        rule.onNodeWithTag("menu-ranking").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Suas 10 melhores").assertExists()
        rule.onNodeWithTag("back").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("menu-new").assertExists()
    }

    @Test
    fun `new game from the menu opens the table`() {
        startNewGame()
        rule.onNodeWithTag("stock").assertExists()
    }

    @Test
    fun `back to menu then Continuar restores the same game`() {
        startNewGame()
        rule.onNodeWithTag("stock").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("menu").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("ingame-exit").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("menu-continue").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("stat-moves").assertTextEquals("1")
    }

    @Test
    fun `deck chosen during a game changes the cards on the table`() {
        startNewGame()
        rule.onAllNodesWithTag("face-classic", useUnmergedTree = true).assertCountEquals(0)
        rule.onNodeWithTag("menu").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("ingame-options").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("settings-deck-CLASSIC").performScrollTo().performClick()
        rule.waitUntil(5_000) { vm().settings.value.deckStyle == io.github.decarc.mpaciencia.data.DeckStyle.CLASSIC }
        rule.onNodeWithTag("back").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("stock").assertExists()
        // As 13 cartas viradas para cima de uma mesa nova.
        rule.onAllNodesWithTag("face-classic", useUnmergedTree = true).assertCountEquals(13)
    }

    private fun vm() = androidx.lifecycle.ViewModelProvider(rule.activity)[io.github.decarc.mpaciencia.ui.game.GameViewModel::class.java]

    @Test
    fun `clock runs after New Game from the in-game menu`() {
        startNewGame()
        rule.onNodeWithTag("stock").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("menu").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("ingame-new").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("dialog-play").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("discard-confirm").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("stock").performClick()
        rule.waitForIdle()
        kotlin.test.assertTrue(vm().timerRunning, "o relógio deveria estar correndo")
    }

    @Test
    fun `system back from the game stops the clock`() {
        startNewGame()
        rule.onNodeWithTag("stock").performClick()
        rule.waitForIdle()
        kotlin.test.assertTrue(vm().timerRunning)
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        rule.onNodeWithTag("menu-continue").assertExists()
        kotlin.test.assertTrue(!vm().timerRunning, "o relógio deveria ter parado ao voltar ao menu")
    }

    @Test
    fun `new game over a game in progress asks for confirmation`() {
        startNewGame()
        rule.onNodeWithTag("stock").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("menu").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("ingame-exit").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("menu-new").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("dialog-play").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Descartar a partida em andamento?").assertExists()
    }
}
