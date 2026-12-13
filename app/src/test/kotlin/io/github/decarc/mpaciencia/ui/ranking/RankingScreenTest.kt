package io.github.decarc.mpaciencia.ui.ranking

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import io.github.decarc.mpaciencia.ui.theme.MPacienciaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w869dp-h411dp-land-xxhdpi")
class RankingScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val two = listOf(
        RankEntry(finalScore = 58_120, points = 2090, moves = 350, elapsedMs = 800_000, gameNumber = 12, wonAtEpochMs = 1_765_000_000_000),
        RankEntry(finalScore = 44_900, points = 2040, moves = 420, elapsedMs = 1_100_000, gameNumber = 98, wonAtEpochMs = 1_765_100_000_000),
    )

    private fun show(initialMode: DrawMode) {
        rule.setContent {
            MPacienciaTheme {
                RankingScreen(mapOf(DrawMode.ONE to two, DrawMode.THREE to emptyList()), initialMode, onBack = {})
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `ranking screen switches between modes`() {
        show(DrawMode.ONE)
        rule.onNodeWithText("Suas 10 melhores").assertExists()
        rule.onAllNodesWithTag("rank-row").assertCountEquals(2)
        rule.onRoot().captureRoboImage("src/test/snapshots/ranking.png")
        rule.onNodeWithTag("ranking-tab-three").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Nenhuma vitória ainda neste modo").assertExists()
        rule.onAllNodesWithTag("rank-row").assertCountEquals(0)
    }

    @Test
    fun `ranking screen starts on the default mode`() {
        show(DrawMode.THREE)
        rule.onNodeWithText("Nenhuma vitória ainda neste modo").assertExists()
    }
}
