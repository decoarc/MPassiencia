package io.github.decarc.mpaciencia.ui.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.ui.theme.BodyStyle
import io.github.decarc.mpaciencia.ui.theme.Gold
import io.github.decarc.mpaciencia.ui.theme.GoldPill
import io.github.decarc.mpaciencia.ui.theme.LabelCaps
import io.github.decarc.mpaciencia.ui.theme.Leather
import io.github.decarc.mpaciencia.ui.theme.LeatherDark
import io.github.decarc.mpaciencia.ui.theme.LinePill
import io.github.decarc.mpaciencia.ui.theme.NumberStyle
import io.github.decarc.mpaciencia.ui.theme.PrintedLine
import io.github.decarc.mpaciencia.ui.theme.Sans
import io.github.decarc.mpaciencia.ui.theme.Stitch
import io.github.decarc.mpaciencia.ui.theme.TableDialog
import io.github.decarc.mpaciencia.ui.theme.TableIcons
import io.github.decarc.mpaciencia.ui.theme.TextAction
import io.github.decarc.mpaciencia.ui.theme.TitleCream
import io.github.decarc.mpaciencia.ui.theme.feltBackground
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Tempo em mm:ss, ou h:mm:ss a partir de 1 hora. */
fun formatElapsed(ms: Long): String {
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

/**
 * Rota do jogo. Se o Android recriou o app sem a partida na memória (morte do processo em segundo
 * plano), recarrega o salvamento; sem salvamento, volta ao menu. Nunca mostra tela vazia.
 */
@Composable
fun GameEntry(vm: GameViewModel, onMissing: () -> Unit, onOpenMenu: () -> Unit, onNewGame: () -> Unit, onExitToMenu: () -> Unit) {
    val ui by vm.state.collectAsStateWithLifecycle()
    if (ui.game == null) {
        Box(Modifier.fillMaxSize().feltBackground())
        LaunchedEffect(vm) { vm.continueSaved(onMissing = onMissing) }
    } else {
        GameScreen(vm, onOpenMenu, onNewGame, onExitToMenu)
    }
}

@Composable
fun GameScreen(
    vm: GameViewModel,
    onOpenMenu: () -> Unit,
    onNewGame: () -> Unit,
    onExitToMenu: () -> Unit = {},
) {
    val ui by vm.state.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val game = ui.game ?: return


    var clockText by remember { mutableLongStateOf(0L) }
    // O relógio espera fora da thread principal: ela fica livre (e ociosa) entre os tiques.
    LaunchedEffect(vm) {
        withContext(Dispatchers.Default) {
            while (true) {
                val now = vm.elapsedNow()
                if (now / 1000 != clockText / 1000) clockText = now
                delay(250)
            }
        }
    }

    Box(Modifier.fillMaxSize().feltBackground()) {
        // A faixa de couro da barra vai de ponta a ponta, por baixo do recorte da câmera.
        Box(Modifier.fillMaxWidth().height(TableLayout.TOP_BAR.dp).leatherStrip())
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout)) {
            TableView(
                state = game.state,
                hint = ui.hint,
                moveMillis = settings.animationSpeed.moveMillis,
                onTapStock = { vm.tapStock() },
                onTapCard = vm::tapCard,
                onDrop = vm::drop,
            )

            Row(
                Modifier.fillMaxWidth().height(TableLayout.TOP_BAR.dp).padding(start = 14.dp, end = 6.dp).zIndex(20_000f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Stat(stringResource(R.string.stat_points), game.state.score.toString(), "stat-score")
                Stat(stringResource(R.string.stat_moves), game.moveCount.toString(), "stat-moves")
                Stat(stringResource(R.string.stat_time), formatElapsed(clockText), "stat-time", roll = false)
                Spacer(Modifier.weight(1f))
                BarAction(TableIcons.Undo, stringResource(R.string.undo), "undo") { vm.undo() }
                BarAction(TableIcons.Hint, stringResource(R.string.hint), "hint") { vm.hint() }
                BarAction(TableIcons.Menu, stringResource(R.string.menu), "menu") { onOpenMenu() }
            }

            if (ui.canFinish && !ui.finishing) {
                GoldPill(
                    stringResource(R.string.finish),
                    onClick = { vm.finish() },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp).zIndex(20_000f).testTag("finish"),
                )
            }

            if (ui.won) {
                Box(Modifier.fillMaxSize().zIndex(30_000f)) {
                    WinOverlay(
                        score = game.state.score,
                        moves = game.moveCount,
                        elapsedMs = ui.elapsedMs,
                        mode = game.drawMode,
                        result = ui.winResult,
                        animationSpeed = settings.animationSpeed,
                        onNewGame = onNewGame,
                        onMenu = onExitToMenu,
                    )
                }
            }
        }

        if (ui.stuck) {
            TableDialog(
                onDismiss = { vm.dismissStuck() },
                title = stringResource(R.string.stuck_title),
                width = 520.dp,
                actions = {
                    TextAction(stringResource(R.string.stuck_undo), onClick = {
                        vm.dismissStuck()
                        vm.undo()
                    })
                    LinePill(stringResource(R.string.restart_game), onClick = {
                        vm.dismissStuck()
                        vm.restart()
                    })
                    GoldPill(stringResource(R.string.new_game), height = 48.dp, onClick = {
                        vm.dismissStuck()
                        onNewGame()
                    })
                },
            ) { Text(stringResource(R.string.stuck_text), style = BodyStyle) }
        }
    }
}

/** Faixa de couro com a costura dourada embaixo. */
private fun Modifier.leatherStrip(): Modifier = drawBehind {
    drawRect(Brush.verticalGradient(listOf(Leather, LeatherDark)))
    drawRect(Color.White.copy(alpha = 0.08f), size = Size(size.width, 1.dp.toPx()))
    val y = size.height - 4.dp.toPx()
    drawLine(
        Stitch, Offset(0f, y), Offset(size.width, y), 1.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx())),
    )
    drawRect(Color.Black.copy(alpha = 0.25f), Offset(0f, size.height - 1.dp.toPx()), Size(size.width, 1.dp.toPx()))
}

/** Um número do placar: rótulo pequeno em versalete e o valor, que gira dígito a dígito ao mudar. */
@Composable
private fun Stat(label: String, value: String, tag: String, roll: Boolean = true) {
    Column(Modifier.padding(end = 18.dp)) {
        Text(label.uppercase(), style = LabelCaps.copy(fontSize = 11.sp, lineHeight = 12.sp, letterSpacing = 0.08.em, color = Gold.copy(alpha = 0.9f)))
        // Para leitores de tela e testes, o valor é um texto só ("15"), não um dígito por nó.
        Row(Modifier.testTag(tag).clearAndSetSemantics { text = AnnotatedString(value); contentDescription = "$label $value" }) {
            value.forEachIndexed { i, ch ->
                if (roll) {
                    AnimatedContent(
                        targetState = ch,
                        transitionSpec = {
                            (slideInVertically(tween(180)) { it } + fadeIn(tween(180)))
                                .togetherWith(slideOutVertically(tween(180)) { -it } + fadeOut(tween(120)))
                        },
                        label = "digit-$i",
                    ) { Text(it.toString(), style = NumberStyle.copy(fontSize = 17.sp, lineHeight = 19.sp)) }
                } else {
                    Text(ch.toString(), style = NumberStyle.copy(fontSize = 17.sp, lineHeight = 19.sp))
                }
            }
        }
    }
}

/** Ação da barra: ícone e nome numa pílula de contorno dourado; a área de toque ocupa a altura da barra. */
@Composable
private fun BarAction(icon: ImageVector, label: String, tag: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxHeight().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 4.dp).testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.height(32.dp).border(1.dp, PrintedLine, RoundedCornerShape(50)).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
            Text(label, fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TitleCream)
        }
    }
}
