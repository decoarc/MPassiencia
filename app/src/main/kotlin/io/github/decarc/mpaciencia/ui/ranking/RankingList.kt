package io.github.decarc.mpaciencia.ui.ranking

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import io.github.decarc.mpaciencia.ui.game.formatElapsed
import io.github.decarc.mpaciencia.ui.theme.LabelCaps
import io.github.decarc.mpaciencia.ui.theme.CreamMuted
import io.github.decarc.mpaciencia.ui.theme.Display
import io.github.decarc.mpaciencia.ui.theme.Gold
import io.github.decarc.mpaciencia.ui.theme.Ink
import io.github.decarc.mpaciencia.ui.theme.NumberStyle
import io.github.decarc.mpaciencia.ui.theme.PrintedRule
import io.github.decarc.mpaciencia.ui.theme.TitleCream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr = Locale.forLanguageTag("pt-BR")
private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yy", ptBr)

/** Pontuação com ponto de milhar, como em pt-BR: 52.340. */
fun formatScore(value: Int): String = String.format(ptBr, "%,d", value)

fun formatDate(epochMs: Long): String = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(dateFormat)

/** Larguras das colunas: posição, pontuação, tempo, jogadas e data. */
private val Widths = listOf(38.dp, 96.dp, 66.dp, 70.dp, 74.dp)

@Composable
private fun RowScope.Cell(text: String, width: Dp, style: TextStyle, align: TextAlign = TextAlign.End) {
    Text(text, style = style, textAlign = align, maxLines = 1, modifier = Modifier.padding(end = 4.dp).then(Modifier.weight(width.value)))
}

/** Cabeçalho das colunas, em versalete dourado. */
@Composable
fun RankingHeader(modifier: Modifier = Modifier) {
    val labels = listOf(
        "", stringResource(R.string.ranking_col_score), stringResource(R.string.ranking_col_time),
        stringResource(R.string.ranking_col_moves), stringResource(R.string.ranking_col_date),
    )
    Column(modifier) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
            labels.forEachIndexed { i, label ->
                Row(Modifier.weight(Widths[i].value), horizontalArrangement = Arrangement.End) {
                    Text(
                        label.uppercase(), maxLines = 1, softWrap = false, modifier = Modifier.padding(end = 4.dp),
                        style = LabelCaps.copy(color = Gold.copy(alpha = 0.85f), fontSize = 11.sp, letterSpacing = 0.04.em),
                    )
                }
            }
        }
        PrintedRule()
    }
}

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
    rowHeight: Dp = 30.dp,
) {
    val progress = remember(entries, highlight) { Animatable(if (animate && highlight != null) 0f else 1f) }
    LaunchedEffect(progress) {
        if (progress.value < 1f) progress.animateTo(1f, tween(durationMillis, delayMillis = 250, easing = FastOutSlowInEasing))
    }
    val rowPx = with(LocalDensity.current) { rowHeight.toPx() }
    Column(modifier) {
        entries.forEachIndexed { i, entry ->
            val position = i + 1
            val isNew = position == highlight
            val below = highlight != null && position > highlight
            val fg = if (isNew) Ink else TitleCream
            val muted = if (isNew) Ink else CreamMuted
            val num = NumberStyle.copy(fontSize = 15.sp, color = muted, fontWeight = FontWeight.Normal)
            Row(
                Modifier.fillMaxWidth().height(rowHeight)
                    .graphicsLayer {
                        val p = progress.value
                        if (isNew) {
                            alpha = p
                            translationX = (1f - p) * size.width * 0.4f
                        } else if (below) {
                            translationY = -(1f - p) * rowPx
                        }
                    }
                    .background(if (isNew) Gold else Color.Transparent, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp)
                    .semantics(mergeDescendants = true) {}
                    .testTag("rank-row"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Cell(
                    stringResource(R.string.ranking_position, position), Widths[0],
                    TextStyle(fontFamily = Display, fontSize = 16.sp, color = if (isNew) Ink else Gold), TextAlign.Start,
                )
                Cell(formatScore(entry.finalScore), Widths[1], NumberStyle.copy(fontSize = 16.sp, color = fg, fontWeight = FontWeight.Bold))
                Cell(formatElapsed(entry.elapsedMs), Widths[2], num)
                Cell(entry.moves.toString(), Widths[3], num)
                Cell(formatDate(entry.wonAtEpochMs), Widths[4], num)
            }
        }
    }
}
