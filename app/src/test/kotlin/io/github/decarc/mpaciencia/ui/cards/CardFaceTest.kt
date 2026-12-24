package io.github.decarc.mpaciencia.ui.cards

import io.github.decarc.mpaciencia.core.model.Suit
import io.github.decarc.mpaciencia.ui.theme.CardBlack
import io.github.decarc.mpaciencia.ui.theme.CardRed
import kotlin.test.Test
import kotlin.math.hypot
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CardFaceTest {
    @Test
    fun `rank labels`() {
        assertEquals(listOf("A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"), (1..13).map(::rankLabel))
    }

    @Test
    fun `classic cards show as many pips as their rank`() {
        assertEquals((1..10).toList(), (1..10).map { pips(it).size })
    }

    @Test
    fun `classic pips stay below the corner, inside the card and apart from each other`() {
        (1..10).forEach { rank ->
            val all = pips(rank)
            all.forEach {
                val r = it.size / 2
                assertTrue(it.y - r >= ART_TOP - 0.01f && it.y + r <= ART_BOTTOM + 0.01f && it.x - r > 0 && it.x + r < 100, "$rank: $it")
            }
            all.forEachIndexed { i, a ->
                all.drop(i + 1).forEach { b -> assertTrue(hypot(a.x - b.x, a.y - b.y) > a.size, "$rank: $a $b") }
            }
        }
    }

    @Test
    fun `hearts and diamonds are red, spades and clubs are black`() {
        assertEquals(
            listOf(CardRed, CardRed, CardBlack, CardBlack),
            listOf(Suit.HEARTS, Suit.DIAMONDS, Suit.SPADES, Suit.CLUBS).map(::suitColor),
        )
    }
}
