package io.github.decarc.mpaciencia.core.ranking

import io.github.decarc.mpaciencia.core.model.DrawMode
import kotlin.test.Test
import kotlin.test.assertEquals

class FinalScoreTest {
    @Test
    fun `reference game is worth 50000`() {
        assertEquals(50_000, FinalScore.of(2000, 379, 960_000, DrawMode.ONE))
        assertEquals(50_000, FinalScore.of(2000, 321, 880_000, DrawMode.THREE))
    }

    @Test
    fun `half the pace is worth 30000`() {
        assertEquals(30_000, FinalScore.of(2000, 758, 1_920_000, DrawMode.ONE))
    }

    @Test
    fun `ratios are capped at 2`() {
        assertEquals(91_375, FinalScore.of(2275, 10, 1_000, DrawMode.ONE))
    }

    @Test
    fun `zero moves or zero time hit the cap instead of dividing by zero`() {
        assertEquals(90_000, FinalScore.of(2000, 0, 0, DrawMode.THREE))
    }

    @Test
    fun `result is rounded`() {
        // 1000 · (10 · 2045/2000 + 20 · 379/380 + 20 · 960/1000) = 10225 + 19947,37 + 19200
        assertEquals(49_372, FinalScore.of(2045, 380, 1_000_000, DrawMode.ONE))
    }
}
