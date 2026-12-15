package io.github.decarc.mpaciencia.ui.game

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.ranking.Placement
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import io.github.decarc.mpaciencia.data.AnimationSpeed
import io.github.decarc.mpaciencia.ui.theme.MPacienciaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertTrue

/** Celular pequeno deitado (640 × 360 dp): o ranking da vitória cabe inteiro na tela. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w640dp-h360dp-land-xhdpi")
class WinOverlaySmallScreenTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `ranking list fits on a small landscape phone`() {
        val entries = listOf(61_000, 55_500, 52_340).mapIndexed { i, s ->
            RankEntry(finalScore = s, points = 2015, moves = 413, elapsedMs = 754_000, gameNumber = 220, wonAtEpochMs = 1_765_000_000_000L + i)
        }
        rule.setContent {
            MPacienciaTheme {
                WinOverlay(
                    score = 2015, moves = 413, elapsedMs = 754_000, gameNumber = 220, mode = DrawMode.THREE,
                    result = WinResult(52_340, Placement(entries, position = 3, missing = null)),
                    animationSpeed = AnimationSpeed.OFF, onNewGame = {}, onMenu = {},
                )
            }
        }
        val rootRight = rule.onRoot().getBoundsInRoot().right
        val rowRight = rule.onAllNodesWithTag("rank-row")[0].getBoundsInRoot().right
        assertTrue(rowRight <= rootRight, "row ends at $rowRight, screen at $rootRight")
        assertTrue(rowRight > 0.dp)
    }
}
