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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.core.model.Card
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.model.Suit
import io.github.decarc.mpaciencia.data.AnimationSpeed
import io.github.decarc.mpaciencia.ui.cards.CardFace
import io.github.decarc.mpaciencia.ui.ranking.RankingList
import io.github.decarc.mpaciencia.ui.ranking.formatScore
import io.github.decarc.mpaciencia.ui.theme.Cream
import io.github.decarc.mpaciencia.ui.theme.CreamShadow
import io.github.decarc.mpaciencia.ui.theme.Gold
import io.github.decarc.mpaciencia.ui.theme.Ink
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun WinOverlay(
    score: Int,
    moves: Int,
    elapsedMs: Long,
    gameNumber: Int,
    mode: DrawMode,
    /** `null` enquanto o ranking ainda grava. */
    result: WinResult?,
    animationSpeed: AnimationSpeed,
    onNewGame: () -> Unit,
    onMenu: () -> Unit,
) {
    Box(
        Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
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
        Row(
            Modifier.background(Cream, RoundedCornerShape(18.dp)).padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        Column(
            Modifier.width(300.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(stringResource(R.string.win_title), color = Ink, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            if (result != null) {
                Text(
                    stringResource(R.string.win_final_score, formatScore(result.finalScore)),
                    color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp,
                )
                val line = when {
                    placement == null -> stringResource(R.string.win_restarted)
                    placement.position != null -> stringResource(R.string.win_position, placement.position!!)
                    else -> stringResource(R.string.win_missing, formatScore(placement.missing ?: 0))
                }
                Text(line, color = Ink, fontSize = 15.sp)
            }
            Text(stringResource(R.string.win_points, score), color = Ink, fontSize = 16.sp)
            Text(stringResource(R.string.win_moves, moves), color = Ink, fontSize = 16.sp)
            Text(stringResource(R.string.win_time, formatElapsed(elapsedMs)), color = Ink, fontSize = 16.sp)
            val modeLabel = stringResource(if (mode == DrawMode.ONE) R.string.mode_short_one else R.string.mode_short_three)
            Text(stringResource(R.string.win_game, gameNumber, modeLabel), color = Ink.copy(alpha = 0.8f), fontSize = 14.sp)
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onNewGame,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
                    modifier = Modifier.height(50.dp).testTag("win-new"),
                ) { Text(stringResource(R.string.new_game), fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                Button(
                    onClick = onMenu,
                    colors = ButtonDefaults.buttonColors(containerColor = CreamShadow, contentColor = Ink),
                    modifier = Modifier.height(50.dp).testTag("win-menu"),
                ) { Text(stringResource(R.string.win_menu), fontWeight = FontWeight.Bold, fontSize = 17.sp) }
            }
        }
        if (placement != null && placement.entries.isNotEmpty()) {
            RankingList(
                entries = placement.entries,
                highlight = placement.position,
                animate = animationSpeed != AnimationSpeed.OFF,
                durationMillis = animationSpeed.moveMillis * 3,
                modifier = Modifier.width(320.dp),
            )
        }
        }
    }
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
