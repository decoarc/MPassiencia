package io.github.decarc.mpaciencia.ui.cards

import android.util.LruCache
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.decarc.mpaciencia.core.model.Card
import io.github.decarc.mpaciencia.core.model.Suit
import io.github.decarc.mpaciencia.ui.theme.CardBlack
import io.github.decarc.mpaciencia.ui.theme.CardPaper
import io.github.decarc.mpaciencia.ui.theme.CardRed
import io.github.decarc.mpaciencia.ui.theme.Gold
import io.github.decarc.mpaciencia.ui.theme.GoldShadow
import io.github.decarc.mpaciencia.ui.theme.Leather
import io.github.decarc.mpaciencia.ui.theme.LeatherDark
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/*
 * Miolo das cartas do baralho clássico. Tudo em centésimos da largura da carta: a carta vai de
 * (0, 0) a (100, 140). O alto, até y = 45, é do canto com valor e naipe.
 */

/** Um naipe no miolo: centro, tamanho e se fica de cabeça para baixo (metade de baixo da carta). */
internal data class Pip(val x: Float, val y: Float, val size: Float, val flipped: Boolean)

internal const val ART_TOP = 45f
internal const val ART_BOTTOM = 135f

/** Os naipes de uma carta de Ás a 10, na arrumação tradicional. */
internal fun pips(rank: Int): List<Pip> {
    require(rank in 1..10)
    if (rank == 1) return listOf(Pip(50f, (ART_TOP + ART_BOTTOM) / 2, 60f, false))
    val size = if (rank >= 9) 21f else 26f
    val top = ART_TOP + size / 2
    val height = ART_BOTTOM - ART_TOP - size
    fun pip(x: Float, t: Float) = Pip(x, top + t * height, size, flipped = t > 0.5f)

    val sideRows = when (rank) {
        2, 3 -> emptyList()
        4, 5 -> listOf(0f, 1f)
        6, 7, 8 -> listOf(0f, 0.5f, 1f)
        else -> listOf(0f, 1 / 3f, 2 / 3f, 1f)
    }
    val middle = when (rank) {
        2 -> listOf(0f, 1f)
        3 -> listOf(0f, 0.5f, 1f)
        5, 9 -> listOf(0.5f)
        7 -> listOf(0.25f)
        8 -> listOf(0.25f, 0.75f)
        10 -> listOf(1 / 6f, 5 / 6f)
        else -> emptyList()
    }
    return sideRows.flatMap { listOf(pip(22f, it), pip(78f, it)) } + middle.map { pip(50f, it) }
}

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

private val suitShapes: Map<Suit, List<Path>> by lazy { suitPaths.mapValues { (_, parts) -> parts.map(::path) } }

private fun DrawScope.drawSuit(suit: Suit, x: Float, y: Float, size: Float, color: Color, flipped: Boolean = false) {
    withTransform({
        translate(x - size / 2, y - size / 2)
        scale(size / 24f, size / 24f, Offset.Zero)
        if (flipped) rotate(180f, Offset(12f, 12f))
    }) { suitShapes.getValue(suit).forEach { drawPath(it, color) } }
}

/** Tintas das figuras. [SUIT] é a cor do naipe: a roupa diz de longe se a carta é vermelha ou preta. */
private enum class Tint { SUIT, HAIR, GOLD, SHADE, SKIN, PAPER, LINE, LIPS }

/** Uma camada da figura: preenchida, ou só traço quando [stroke] não é nulo. */
private class Layer(data: String, val tint: Tint, val stroke: Float? = null) {
    val path = path(data)
}

private fun dot(x: Float, y: Float, r: Float) =
    "M${x - r} ${y}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0z"

private const val FACE = "M37 78C37 68 63 68 63 78C63 92 57 100 50 100C43 100 37 92 37 78z"
private const val SHOULDERS = "M12 136C13 116 26 108 40 105L60 105C74 108 87 116 88 136z"

private fun features(brows: String): List<Layer> = listOf(
    Layer(dot(44f, 82f, 1.7f) + dot(56f, 82f, 1.7f), Tint.LINE),
    Layer(brows, Tint.HAIR, 1.6f),
    Layer("M50 82L48.6 88.5L51 88.5", Tint.SHADE, 1.3f),
)

private val jack: List<Layer> by lazy {
    listOf(
        // Cabelo curto, na altura do queixo, com as pontas viradas.
        Layer("M33 72C31 84 32 92 27 98C34 101 40 99 42 94L58 94C60 99 66 101 73 98C68 92 69 84 67 72z", Tint.HAIR),
        Layer("M44 96L56 96L57 108L43 108z", Tint.SKIN),
        Layer(SHOULDERS, Tint.SUIT),
        // Gibão em duas cores.
        Layer("M50 107L60 105C74 108 87 116 88 136L50 136z", Tint.GOLD),
        Layer("M50 109L50 136", Tint.LINE, 1.2f),
        Layer("M37 104L50 114L63 104L66 110L50 121L34 110z", Tint.PAPER),
        Layer("M37 104L50 114L63 104L66 110L50 121L34 110z", Tint.LINE, 1f),
        Layer(FACE, Tint.SKIN),
        Layer("M46 94C48 95.5 52 95.5 54 94", Tint.LIPS, 1.8f),
        // Boina caída para um lado, com pena.
        Layer("M30 70C24 60 34 52 50 52C68 51 77 58 72 69C60 72 42 72 30 70z", Tint.SUIT),
        Layer("M33 67C44 70 58 70 69 66L70 72C58 76 44 76 33 73z", Tint.GOLD),
        Layer("M64 66C66 54 74 47 86 48C86 58 78 66 66 69z", Tint.GOLD),
        Layer("M64 66C66 54 74 47 86 48C86 58 78 66 66 69", Tint.LINE, 1f),
        Layer("M66 67C70 60 76 54 83 50", Tint.LINE, 1f),
    ) + features("M41 78.5L46 78M54 78L59 78.5")
}

private val queen: List<Layer> by lazy {
    listOf(
        // Cabelo comprido, por trás dos ombros.
        Layer("M50 60C30 60 30 76 29 90C28 102 24 110 22 118L78 118C76 110 72 102 71 90C70 76 70 60 50 60z", Tint.HAIR),
        Layer("M12 136C14 120 26 113 36 111L50 124L64 111C74 113 86 120 88 136z", Tint.SUIT),
        // Colo, decote e colar.
        Layer("M44 96L56 96L57 106L66 111L50 127L34 111L43 106z", Tint.SKIN),
        Layer("M34 111L50 127L66 111", Tint.GOLD, 3.2f),
        Layer(dot(43f, 108f, 1.6f) + dot(46.4f, 111f, 1.6f) + dot(50f, 112.4f, 1.8f) + dot(53.6f, 111f, 1.6f) + dot(57f, 108f, 1.6f), Tint.LIPS),
        Layer(FACE, Tint.SKIN),
        // Franja repartida ao meio.
        Layer("M50 68C44 70 38 74 36 86C32 74 38 65 50 65C62 65 68 74 64 86C62 74 56 70 50 68z", Tint.HAIR),
        Layer("M45.5 93.5C47.5 91.8 49 92 50 92.8C51 92 52.5 91.8 54.5 93.5C52 96.6 48 96.6 45.5 93.5z", Tint.LIPS),
        // Diadema baixo, com pérolas.
        Layer("M35 67L32 56L41 60L50 51L59 60L68 56L65 67C56 64 44 64 35 67z", Tint.GOLD),
        Layer("M35 67L32 56L41 60L50 51L59 60L68 56L65 67C56 64 44 64 35 67z", Tint.LINE, 1f),
        Layer(dot(32f, 55f, 2.2f) + dot(50f, 50f, 2.6f) + dot(68f, 55f, 2.2f), Tint.PAPER),
        Layer(dot(32f, 55f, 2.2f) + dot(50f, 50f, 2.6f) + dot(68f, 55f, 2.2f), Tint.LINE, 0.9f),
    ) + features("M41 78C42.5 76.6 44.5 76.6 46 77.6M54 77.6C55.5 76.6 57.5 76.6 59 78")
}

private val king: List<Layer> by lazy {
    listOf(
        Layer("M34 68C31 80 32 92 29 100L71 100C68 92 69 80 66 68z", Tint.HAIR),
        Layer(SHOULDERS, Tint.SUIT),
        // Gola de arminho.
        Layer("M22 111C30 104 40 101 50 101C60 101 70 104 78 111L73 122C66 116 58 114 50 114C42 114 34 116 27 122z", Tint.PAPER),
        Layer("M22 111C30 104 40 101 50 101C60 101 70 104 78 111L73 122C66 116 58 114 50 114C42 114 34 116 27 122z", Tint.LINE, 1f),
        Layer(dot(29f, 113f, 1.4f) + dot(35.5f, 110f, 1.4f) + dot(64.5f, 110f, 1.4f) + dot(71f, 113f, 1.4f), Tint.LINE),
        Layer(FACE, Tint.SKIN),
        // Barba cheia e bigode.
        Layer("M36 82C38 90 42 90 50 90C58 90 62 90 64 82C67 98 60 112 50 116C40 112 33 98 36 82z", Tint.HAIR),
        Layer("M46 95.5C48 97 52 97 54 95.5", Tint.LIPS, 2f),
        // Coroa alta, com cruz.
        Layer("M34 71L28 52L41 61L50 55L59 61L72 52L66 71C56 68 44 68 34 71z", Tint.GOLD),
        Layer("M34 71L28 52L41 61L50 55L59 61L72 52L66 71C56 68 44 68 34 71z", Tint.LINE, 1f),
        Layer("M50 48.5L50 55M47.4 51L52.6 51", Tint.SHADE, 2.2f),
        Layer(dot(41f, 65f, 1.9f) + dot(50f, 63.5f, 2.2f) + dot(59f, 65f, 1.9f), Tint.LIPS),
    ) + features("M40.5 77.2L46.8 78.4M53.2 78.4L59.5 77.2")
}

private fun tintColor(tint: Tint, red: Boolean): Color = when (tint) {
    Tint.SUIT -> if (red) CardRed else CardBlack
    Tint.HAIR -> if (red) Leather else LeatherDark
    Tint.GOLD -> Gold
    Tint.SHADE -> GoldShadow
    Tint.SKIN -> FigureSkin
    Tint.PAPER -> CardPaper
    Tint.LINE -> CardBlack
    Tint.LIPS -> CardRed
}

private val FigureSkin = Color(0xFFF8DDBE)

private data class ArtKey(val suit: Suit, val rank: Int, val width: Int)

/** Um baralho inteiro num tamanho, com folga para as amostras das Opções. */
private val artCache = LruCache<ArtKey, ImageBitmap>(60)

/**
 * O miolo clássico, desenhado uma vez numa imagem por carta e tamanho. Os traçados pequenos saem
 * serrilhados quando a placa de vídeo os desenha direto na tela; na imagem, as bordas são suaves.
 */
internal fun Modifier.classicArt(card: Card): Modifier = drawWithCache {
    val width = size.width.roundToInt()
    if (width <= 0) return@drawWithCache onDrawBehind {}
    val top = floor(width * (ART_TOP - 1) / 100f)
    val key = ArtKey(card.suit, card.rank, width)
    val art = artCache[key] ?: renderArt(card, width, top).also { artCache.put(key, it) }
    onDrawBehind { drawImage(art, Offset(0f, top)) }
}

private fun renderArt(card: Card, width: Int, top: Float): ImageBitmap {
    val image = ImageBitmap(width, ceil(width * (ART_BOTTOM + 1) / 100f - top).toInt())
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), Size(image.width.toFloat(), image.height.toFloat())) {
        withTransform({ translate(0f, -top) }) { drawClassicArt(card) }
    }
    return image
}

/** Desenha o miolo da carta clássica: os naipes contados, ou o retrato do Valete, da Dama ou do Rei. */
private fun DrawScope.drawClassicArt(card: Card) {
    val color = suitColor(card.suit)
    val unit = size.width / 100f
    withTransform({ scale(unit, unit, Offset.Zero) }) {
        if (card.rank <= 10) {
            pips(card.rank).forEach { drawSuit(card.suit, it.x, it.y, it.size, color, it.flipped) }
        } else {
            drawPortrait(card, color)
        }
    }
}

private val portraitFrame = RoundRect(Rect(11f, ART_TOP, 89f, ART_BOTTOM), CornerRadius(5f))
private val portraitClip: Path by lazy { Path().apply { addRoundRect(portraitFrame) } }

private fun DrawScope.drawPortrait(card: Card, color: Color) {
    val red = color == CardRed
    drawPath(portraitClip, Gold.copy(alpha = 0.16f))
    val layers = when (card.rank) {
        11 -> jack
        12 -> queen
        else -> king
    }
    clipPath(portraitClip) {
        layers.forEach { layer ->
            val tint = tintColor(layer.tint, red)
            if (layer.stroke == null) {
                drawPath(layer.path, tint)
            } else {
                drawPath(layer.path, tint, style = Stroke(layer.stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
    drawPath(portraitClip, color.copy(alpha = 0.6f), style = Stroke(1.6f))
}
