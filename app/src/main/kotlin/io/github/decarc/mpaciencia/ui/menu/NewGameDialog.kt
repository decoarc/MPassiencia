package io.github.decarc.mpaciencia.ui.menu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.core.engine.Deal
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.ui.theme.ChoiceRow
import io.github.decarc.mpaciencia.ui.theme.GoldPill
import io.github.decarc.mpaciencia.ui.theme.TableDialog
import io.github.decarc.mpaciencia.ui.theme.TableIcons
import io.github.decarc.mpaciencia.ui.theme.TextAction
import kotlin.random.Random

private fun randomGameNumber() = Random.nextInt(Deal.MIN_GAME, Deal.MAX_GAME + 1)

@Composable
fun NewGameDialog(
    defaultMode: DrawMode,
    gameInProgress: Boolean,
    onPlay: (number: Int, mode: DrawMode) -> Unit,
    onDismiss: () -> Unit,
    initialNumber: Int = randomGameNumber(),
) {
    // O número é sempre sorteado: quem joga não escolhe uma partida que já conhece.
    val number = remember { initialNumber }
    var mode by remember { mutableStateOf(defaultMode) }
    var confirming by remember { mutableStateOf(false) }

    if (confirming) {
        TableDialog(
            onDismiss = { confirming = false },
            title = stringResource(R.string.discard_title),
            width = 480.dp,
            actions = {
                TextAction(stringResource(R.string.back), onClick = { confirming = false })
                GoldPill(
                    stringResource(R.string.discard),
                    onClick = { onPlay(number, mode) },
                    height = 48.dp,
                    modifier = Modifier.testTag("discard-confirm"),
                )
            },
        ) {}
        return
    }

    TableDialog(
        onDismiss = onDismiss,
        title = stringResource(R.string.new_game_title),
        actions = {
            TextAction(stringResource(R.string.cancel), onClick = onDismiss)
            GoldPill(
                stringResource(R.string.play),
                onClick = { if (gameInProgress) confirming = true else onPlay(number, mode) },
                icon = TableIcons.Play,
                height = 48.dp,
                modifier = Modifier.testTag("dialog-play"),
            )
        },
    ) {
        // O número da partida é sorteado e fica escondido do jogador.
        ChoiceRow(
            stringResource(R.string.mode_one), mode == DrawMode.ONE, { mode = DrawMode.ONE },
            detail = stringResource(R.string.mode_one_level),
        )
        ChoiceRow(
            stringResource(R.string.mode_three), mode == DrawMode.THREE, { mode = DrawMode.THREE },
            detail = stringResource(R.string.mode_three_level),
        )
    }
}
