package io.github.decarc.mpaciencia.ui.cards

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import io.github.decarc.mpaciencia.core.model.Card
import io.github.decarc.mpaciencia.core.model.CardColor
import io.github.decarc.mpaciencia.core.model.Suit
import io.github.decarc.mpaciencia.data.DeckStyle
import io.github.decarc.mpaciencia.ui.theme.BackRed
import io.github.decarc.mpaciencia.ui.theme.BackRedLight
import io.github.decarc.mpaciencia.ui.theme.CardBlack
import io.github.decarc.mpaciencia.ui.theme.CardBorder
import io.github.decarc.mpaciencia.ui.theme.CardPaper
import io.github.decarc.mpaciencia.ui.theme.CardRed
import io.github.decarc.mpaciencia.ui.theme.Display
import io.github.decarc.mpaciencia.ui.theme.PrintedLine
import io.github.decarc.mpaciencia.ui.theme.Sans

/** Proporção altura/largura de todas as cartas. */
const val CARD_ASPECT = 1.4f

fun rankLabel(rank: Int): String = when (rank) {
    1 -> "A"
    11 -> "J"
    12 -> "Q"
    13 -> "K"
    else -> rank.toString()
}

/** Naipes desenhados (não dependem da fonte do aparelho, que pode trocar ♥ por emoji). */
internal val suitPaths = mapOf(
    Suit.HEARTS to listOf("M12 21.6C10.9 20.6 1.8 14.2 1.8 8.1 1.8 4.9 4.2 2.4 7.3 2.4c2 0 3.7 1.1 4.7 2.8 1-1.7 2.7-2.8 4.7-2.8 3.1 0 5.5 2.5 5.5 5.7 0 6.1-9.1 12.5-10.2 13.5z",
    ),
    Suit.DIAMONDS to listOf("M12 1.2L20.6 12 12 22.8 3.4 12z"),
    Suit.SPADES to listOf("M12 1.4C10.8 3.2 2.8 9.2 2.8 14.1c0 2.8 2.1 4.8 4.7 4.8 1.6 0 2.9-.8 3.7-2-.2 2.2-1 3.6-2.7 4.8h7c-1.7-1.2-2.5-2.6-2.7-4.8.8 1.2 2.1 2 3.7 2 2.6 0 4.7-2 4.7-4.8C21.2 9.2 13.2 3.2 12 1.4z",
    ),
    Suit.CLUBS to listOf("M12 2a4.4 4.4 0 1 1 0 8.8a4.4 4.4 0 1 1 0-8.8z",
        "M6.6 8.9a4.4 4.4 0 1 1 0 8.8a4.4 4.4 0 1 1 0-8.8z",
        "M17.4 8.9a4.4 4.4 0 1 1 0 8.8a4.4 4.4 0 1 1 0-8.8z",
        "M12 9.6a3 3 0 1 1 0 6a3 3 0 1 1 0-6z",
        "M11 13.5c-.2 3.4-1 5.7-2.9 8.1h7.8c-1.9-2.4-2.7-4.7-2.9-8.1z",
    ),
)

private fun filled(name: String, paths: List<String>): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        paths.forEach { addPath(addPathNodes(it), fill = SolidColor(Color.Black)) }
    }.build()

private val suitIcons = suitPaths.mapValues { (suit, paths) -> filled(suit.name, paths) }

@Composable
fun SuitIcon(suit: Suit, size: Dp, modifier: Modifier = Modifier, tint: Color = suitColor(suit)) {
    Icon(suitIcons.getValue(suit), null, tint = tint, modifier = modifier.size(size))
}

fun suitColor(suit: Suit): Color = if (suit == Suit.HEARTS || suit == Suit.DIAMONDS) CardRed else CardBlack

@Composable
private fun Dp.asSp(fraction: Float): TextUnit = with(LocalDensity.current) { (this@asSp * fraction).toSp() }

private val tightLines = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both)

/** Contorno de papel com canto arredondado e um fio de borda. */
private fun Modifier.cardPaper(w: Dp): Modifier = drawBehind {
    val r = CornerRadius(w.toPx() * 0.09f)
    drawRoundRect(CardPaper, cornerRadius = r)
    drawRoundRect(CardBorder.copy(alpha = 0.7f), cornerRadius = r, style = Stroke(0.8.dp.toPx()))
}

/** O baralho escolhido nas Opções. */
val LocalDeckStyle = staticCompositionLocalOf { DeckStyle.SIMPLE }

/**
 * Face da carta. O canto (valor e naipe na mesma linha) é o que aparece na tira de uma coluna
 * apertada, por isso é grande e igual nos dois baralhos. No simples, o centro leva o naipe grande e,
 * nas figuras, a letra numa moldura; no clássico, os naipes contados e os retratos.
 */
@Composable
fun CardFace(card: Card, modifier: Modifier = Modifier, deck: DeckStyle = LocalDeckStyle.current) {
    BoxWithConstraints(modifier.aspectRatio(1f / CARD_ASPECT)) {
        val w = maxWidth
        val h = maxHeight
        val color = if (card.color == CardColor.RED) CardRed else CardBlack
        val rank = rankLabel(card.rank)
        val index = TextStyle(
            color = color,
            fontFamily = Sans,
            fontWeight = FontWeight.Bold,
            fontSize = w.asSp(0.33f),
            lineHeight = w.asSp(0.33f),
            letterSpacing = if (rank.length > 1) (-0.07).em else 0.em,
            lineHeightStyle = tightLines,
        )
        val classic = deck == DeckStyle.CLASSIC
        Box(Modifier.fillMaxSize().cardPaper(w).then(if (classic) Modifier.testTag("face-classic").drawBehind { drawClassicArt(card) } else Modifier)) {
            Row(
                Modifier.padding(start = w * 0.07f, top = w * 0.05f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(rank, style = index, softWrap = false)
                SuitIcon(card.suit, w * 0.22f, Modifier.padding(start = w * 0.025f))
            }
            // O miolo clássico ocupa a carta até o pé: sem canto invertido.
            if (classic) return@Box
            when {
                card.rank >= 11 -> {
                    // Figura: letra grande numa moldura fina, como um retrato.
                    Box(
                        Modifier.align(Alignment.TopCenter).padding(top = w * 0.44f)
                            .size(w * 0.58f, h - w * 0.84f)
                            .drawBehind {
                                drawRoundRect(color.copy(alpha = 0.08f), cornerRadius = CornerRadius(4.dp.toPx()))
                                drawRoundRect(color.copy(alpha = 0.45f), cornerRadius = CornerRadius(4.dp.toPx()), style = Stroke(1.dp.toPx()))
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                rank,
                                style = TextStyle(color = color, fontFamily = Display, fontSize = w.asSp(0.36f), lineHeight = w.asSp(0.36f), lineHeightStyle = tightLines),
                                softWrap = false,
                            )
                            SuitIcon(card.suit, w * 0.12f, Modifier.padding(top = w * 0.01f))
                        }
                    }
                }
                else -> {
                    val pip = if (card.rank == 1) 0.6f else 0.48f
                    SuitIcon(card.suit, w * pip, Modifier.align(Alignment.Center).offset(y = h * 0.11f))
                }
            }
            // Canto de baixo, invertido, como numa carta de verdade.
            Row(
                Modifier.align(Alignment.BottomEnd).padding(end = w * 0.06f, bottom = w * 0.04f).rotate(180f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(rank, style = index.copy(fontSize = w.asSp(0.2f), lineHeight = w.asSp(0.2f)), softWrap = false)
                SuitIcon(card.suit, w * 0.13f, Modifier.padding(start = w * 0.015f))
            }
        }
    }
}

/** Verso próprio: treliça de losangos vermelhos, filete branco e um medalhão no centro. */
@Composable
fun CardBack(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.aspectRatio(1f / CARD_ASPECT)) {
        val w = maxWidth
        Canvas(Modifier.fillMaxSize().cardPaper(w)) {
            val m = size.width * 0.07f
            val field = Size(size.width - 2 * m, size.height - 2 * m)
            val r = CornerRadius(size.width * 0.05f)
            drawRoundRect(BackRed, Offset(m, m), field, r)
            val clip = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(m, m, m + field.width, m + field.height, r)) }
            clipPath(clip) {
                val step = size.width / 5.5f
                val stroke = size.width * 0.028f
                var x = -size.height
                while (x < size.width + size.height) {
                    drawLine(BackRedLight, Offset(x, 0f), Offset(x + size.height, size.height), stroke)
                    drawLine(BackRedLight, Offset(x, size.height), Offset(x + size.height, 0f), stroke)
                    x += step
                }
            }
            // Filete branco por dentro da margem.
            val f = m + size.width * 0.05f
            drawRoundRect(
                Color.White.copy(alpha = 0.75f), Offset(f, f), Size(size.width - 2 * f, size.height - 2 * f),
                CornerRadius(size.width * 0.03f), style = Stroke(size.width * 0.018f),
            )
            // Medalhão.
            val c = center
            val mw = size.width * 0.38f
            val mh = size.width * 0.5f
            drawOval(BackRed, Offset(c.x - mw / 2, c.y - mh / 2), Size(mw, mh))
            drawOval(Color.White.copy(alpha = 0.85f), Offset(c.x - mw / 2, c.y - mh / 2), Size(mw, mh), style = Stroke(size.width * 0.02f))
            val d = size.width * 0.1f
            val diamond = Path().apply {
                moveTo(c.x, c.y - d * 1.3f); lineTo(c.x + d, c.y); lineTo(c.x, c.y + d * 1.3f); lineTo(c.x - d, c.y); close()
            }
            drawPath(diamond, Color.White.copy(alpha = 0.85f))
        }
    }
}

/** Lugar vazio impresso no feltro: contorno dourado e, discreta, a letra ou o ícone do lugar. */
@Composable
fun EmptySlot(label: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    BoxWithConstraints(modifier.aspectRatio(1f / CARD_ASPECT)) {
        val w = maxWidth
        Box(
            Modifier.fillMaxSize().drawBehind {
                val r = CornerRadius(w.toPx() * 0.09f)
                drawRoundRect(Color.Black.copy(alpha = 0.10f), cornerRadius = r)
                drawRoundRect(PrintedLine, cornerRadius = r, style = Stroke(1.2.dp.toPx()))
            },
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(icon, null, tint = PrintedLine, modifier = Modifier.size(w * 0.42f))
            } else if (label.isNotEmpty()) {
                Text(label, color = PrintedLine, fontFamily = Display, fontSize = w.asSp(0.38f))
            }
        }
    }
}
