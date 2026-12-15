package io.github.decarc.mpaciencia.ui.game

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.core.model.Card
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.model.Suit
import io.github.decarc.mpaciencia.data.AnimationSpeed
import io.github.decarc.mpaciencia.ui.cards.CardFace
import io.github.decarc.mpaciencia.ui.ranking.RankingHeader
import io.github.decarc.mpaciencia.ui.ranking.RankingList
import io.github.decarc.mpaciencia.ui.ranking.formatScore
import io.github.decarc.mpaciencia.ui.theme.BodyStyle
import io.github.decarc.mpaciencia.ui.theme.CapsLabel
import io.github.decarc.mpaciencia.ui.theme.Cream
import io.github.decarc.mpaciencia.ui.theme.Ink
import io.github.decarc.mpaciencia.ui.theme.LabelCaps
import io.github.decarc.mpaciencia.ui.theme.CreamMuted
import io.github.decarc.mpaciencia.ui.theme.Gold
import io.github.decarc.mpaciencia.ui.theme.GoldPill
import io.github.decarc.mpaciencia.ui.theme.LinePill
import io.github.decarc.mpaciencia.ui.theme.NumberStyle
import io.github.decarc.mpaciencia.ui.theme.PrintedLineFaint
import io.github.decarc.mpaciencia.ui.theme.TablePanel
import io.github.decarc.mpaciencia.ui.theme.TitleStyle
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun WinOverlay(
    score: Int,
    moves: Int,
    elapsedMs: Long,
    mode: DrawMode,
    /** `null` enquanto o ranking ainda grava. */
    result: WinResult?,
    animationSpeed: AnimationSpeed,
    onNewGame: () -> Unit,
    onMenu: () -> Unit,
) {
    Box(
        Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            // Engole os toques fora dos botões: nada chega à mesa de baixo.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (animationSpeed != AnimationSpeed.OFF) FallingCards()
        val placement = result?.placement
        TablePanel(title = null) {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.width(300.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.win_title), style = TitleStyle.copy(fontSize = 30.sp, color = Gold))
                    Spacer(Modifier.height(12.dp))
                    // O recibo da banca: papel creme com os itens e o total riscado embaixo.
                    Column(
                        Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(4.dp))
                            .background(Cream, RoundedCornerShape(4.dp)).padding(horizontal = 18.dp, vertical = 14.dp),
                    ) {
                        Text(
                            stringResource(if (mode == DrawMode.ONE) R.string.mode_one else R.string.mode_three),
                            style = LabelCaps.copy(color = Ink.copy(alpha = 0.75f), fontSize = 12.sp),
                        )
                        Spacer(Modifier.height(6.dp))
                        SlipLine(stringResource(R.string.stat_points), score.toString(), "win-points")
                        SlipLine(stringResource(R.string.stat_moves), moves.toString(), "win-moves")
                        SlipLine(stringResource(R.string.stat_time), formatElapsed(elapsedMs), "win-time")
                        if (result != null) {
                            Spacer(Modifier.height(6.dp))
                            Box(Modifier.fillMaxWidth().height(1.5.dp).background(Ink.copy(alpha = 0.7f)))
                            SlipLine(stringResource(R.string.win_final_score), formatScore(result.finalScore), "win-final", total = true)
                        }
                    }
                    if (result != null) {
                        val line = when {
                            placement == null -> stringResource(R.string.win_restarted)
                            placement.position != null -> stringResource(R.string.win_position, placement.position!!)
                            else -> {
                                val missing = placement.missing ?: 0
                                pluralStringResource(R.plurals.win_missing, missing, formatScore(missing))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            line,
                            style = BodyStyle.copy(color = if (placement?.position != null) Gold else CreamMuted, fontSize = 16.sp),
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LinePill(stringResource(R.string.win_menu), onMenu, Modifier.testTag("win-menu"))
                        GoldPill(stringResource(R.string.new_game), onNewGame, Modifier.testTag("win-new"), height = 48.dp)
                    }
                }
                if (placement != null && placement.entries.isNotEmpty()) {
                    VerticalRule()
                    Column(Modifier.width(360.dp)) {
                        CapsLabel(stringResource(R.string.ranking_title), Modifier.padding(start = 10.dp, bottom = 2.dp))
                        RankingHeader()
                        RankingList(
                            entries = placement.entries,
                            highlight = placement.position,
                            animate = animationSpeed != AnimationSpeed.OFF,
                            durationMillis = animationSpeed.moveMillis * 3,
                            rowHeight = 27.dp,
                        )
                    }
                }
            }
        }
    }
}

/** Uma linha do recibo: nome à esquerda, valor à direita, em tinta verde sobre o papel. */
@Composable
private fun SlipLine(label: String, value: String, tag: String, total: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label, modifier = Modifier.weight(1f),
            style = BodyStyle.copy(color = Ink, fontSize = if (total) 17.sp else 16.sp, fontWeight = if (total) FontWeight.Bold else FontWeight.Normal),
        )
        Text(
            value, modifier = Modifier.testTag(tag),
            style = NumberStyle.copy(color = Ink, fontSize = if (total) 24.sp else 17.sp, fontWeight = if (total) FontWeight.Bold else FontWeight.SemiBold),
        )
    }
}

@Composable
private fun VerticalRule() {
    Box(Modifier.fillMaxHeight().width(1.dp).background(PrintedLineFaint))
}

/** 24 cartas caindo e quicando, em ciclo. */
@Composable
private fun FallingCards() {
    val t by rememberInfiniteTransition(label = "win").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "fall",
    )
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = maxWidth.value
        val h = maxHeight.value
        repeat(24) { i ->
            val phase = (t + i / 24f) % 1f
            val x = (i % 12) / 12f * w + 10f
            val y = abs(sin(phase * Math.PI * 2.5)).toFloat() * -0.55f * h + h * phase * 0.9f
            CardFace(
                Card(Suit.entries[i % 4], 13 - (i % 13), i % 3),
                Modifier.offset(x.dp, y.dp).width(48.dp).rotate(phase * 360f * if (i % 2 == 0) 1 else -1),
            )
        }
    }
}
