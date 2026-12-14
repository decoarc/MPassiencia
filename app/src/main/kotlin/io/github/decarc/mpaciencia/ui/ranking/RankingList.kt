package io.github.decarc.mpaciencia.ui.ranking

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import io.github.decarc.mpaciencia.ui.game.formatElapsed
import io.github.decarc.mpaciencia.ui.theme.Gold
import io.github.decarc.mpaciencia.ui.theme.Ink
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr = Locale.forLanguageTag("pt-BR")
private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yy", ptBr)
private val RowHeight = 26.dp

/** Pontuação com ponto de milhar, como em pt-BR: 52.340. */
fun formatScore(value: Int): String = String.format(ptBr, "%,d", value)

fun formatDate(epochMs: Long): String = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(dateFormat)

/**
 * As linhas do ranking. [highlight] (1 a 10) é a linha nova: se [animate], ela entra deslizando
 * e as de baixo descem uma linha, em [durationMillis].
 */
@Composable
fun RankingList(
    entries: List<RankEntry>,
    highlight: Int?,
    animate: Boolean,
    modifier: Modifier = Modifier,
    durationMillis: Int = 660,
) {
    val progress = remember(entries, highlight) { Animatable(if (animate && highlight != null) 0f else 1f) }
    LaunchedEffect(progress) {
        if (progress.value < 1f) progress.animateTo(1f, tween(durationMillis, delayMillis = 250, easing = FastOutSlowInEasing))
    }
    val rowPx = with(LocalDensity.current) { RowHeight.toPx() }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        entries.forEachIndexed { i, entry ->
            val position = i + 1
            val isNew = position == highlight
            val below = highlight != null && position > highlight
            Box(
                Modifier.fillMaxWidth().height(RowHeight)
                    .graphicsLayer {
                        val p = progress.value
                        if (isNew) {
                            alpha = p
                            translationX = (1f - p) * size.width * 0.4f
                        } else if (below) {
                            translationY = -(1f - p) * rowPx
                        }
                    }
                    .background(if (isNew) Gold else Color.Transparent, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp)
                    .testTag("rank-row"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    stringResource(
                        R.string.ranking_row,
                        position,
                        formatScore(entry.finalScore),
                        formatElapsed(entry.elapsedMs),
                        entry.moves,
                        formatDate(entry.wonAtEpochMs),
                    ),
                    color = Ink,
                    fontSize = 14.sp,
                    fontWeight = if (isNew) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}
