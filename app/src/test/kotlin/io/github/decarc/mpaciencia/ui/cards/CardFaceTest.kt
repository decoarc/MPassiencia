package io.github.decarc.mpaciencia.ui.cards

import io.github.decarc.mpaciencia.core.model.Suit
import io.github.decarc.mpaciencia.ui.theme.CardBlack
import io.github.decarc.mpaciencia.ui.theme.CardRed
import kotlin.test.Test
import kotlin.test.assertEquals

class CardFaceTest {
    @Test
    fun `rank labels`() {
        assertEquals(listOf("A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"), (1..13).map(::rankLabel))
    }

    @Test
    fun `hearts and diamonds are red, spades and clubs are black`() {
        assertEquals(
            listOf(CardRed, CardRed, CardBlack, CardBlack),
            listOf(Suit.HEARTS, Suit.DIAMONDS, Suit.SPADES, Suit.CLUBS).map(::suitColor),
        )
    }
}
