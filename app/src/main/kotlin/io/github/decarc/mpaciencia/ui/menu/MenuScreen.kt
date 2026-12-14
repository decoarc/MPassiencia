package io.github.decarc.mpaciencia.ui.menu

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.ui.theme.ChipButton
import io.github.decarc.mpaciencia.ui.theme.GoldPill
import io.github.decarc.mpaciencia.ui.theme.LinePill
import io.github.decarc.mpaciencia.ui.theme.PrintedLine
import io.github.decarc.mpaciencia.ui.theme.PrintedLineFaint
import io.github.decarc.mpaciencia.ui.theme.PrintedTitle
import io.github.decarc.mpaciencia.ui.theme.TableIcons
import io.github.decarc.mpaciencia.ui.theme.tableSurface
import kotlin.math.asin

@Composable
fun MenuScreen(
    hasSavedGame: Boolean,
    soundOn: Boolean,
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit,
    onToggleSound: () -> Unit,
    onRanking: () -> Unit = {},
) {
    Box(Modifier.fillMaxSize().tableSurface()) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout).padding(14.dp)) {
            TableArc(Modifier.fillMaxSize())
            Row(Modifier.align(Alignment.TopEnd).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChipButton(
                    if (soundOn) TableIcons.SoundOn else TableIcons.SoundOff,
                    stringResource(if (soundOn) R.string.sound_on else R.string.sound_off),
                    onToggleSound,
                    Modifier.testTag("menu-sound"),
                )
                ChipButton(TableIcons.Settings, stringResource(R.string.options), onSettings, Modifier.testTag("menu-settings"))
            }
            val compact = maxHeight < 340.dp
            Column(
                Modifier.align(Alignment.Center).padding(top = maxHeight * 0.16f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PrintedTitle(stringResource(R.string.app_name), size = if (compact) 34 else 42)
                Spacer(Modifier.height(18.dp))
                if (hasSavedGame) {
                    GoldPill(
                        stringResource(R.string.continue_game),
                        onClick = onContinue,
                        icon = TableIcons.Play,
                        modifier = Modifier.width(280.dp).testTag("menu-continue"),
                    )
                } else {
                    GoldPill(
                        stringResource(R.string.new_game),
                        onClick = onNewGame,
                        icon = TableIcons.Play,
                        modifier = Modifier.width(280.dp).testTag("menu-new"),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (hasSavedGame) {
                        LinePill(stringResource(R.string.new_game), onNewGame, Modifier.testTag("menu-new"))
                    }
                    LinePill(stringResource(R.string.ranking), onRanking, Modifier.testTag("menu-ranking"))
                    LinePill(stringResource(R.string.how_to_play), onRules, Modifier.testTag("menu-rules"))
                }
            }
        }
    }
}

/** O arco impresso no feltro, como nas mesas de carteado: duas linhas douradas paralelas. */
@Composable
private fun TableArc(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        // Círculo grande com o centro bem abaixo da tela: só a parte de cima aparece, como um arco raso.
        val r = size.width * 0.62f
        val c = Offset(size.width / 2f, size.height * 0.18f + r)
        val inner = r - 10.dp.toPx()
        val sweep = 2f * Math.toDegrees(asin((size.width * 0.36f / r).toDouble())).toFloat()
        val start = 270f - sweep / 2f
        drawArc(PrintedLine, start, sweep, false, Offset(c.x - r, c.y - r), Size(r * 2, r * 2), style = Stroke(1.5.dp.toPx()))
        drawArc(PrintedLineFaint, start, sweep, false, Offset(c.x - inner, c.y - inner), Size(inner * 2, inner * 2), style = Stroke(1.dp.toPx()))
    }
}
