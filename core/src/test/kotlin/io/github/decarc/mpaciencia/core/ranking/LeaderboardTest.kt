package io.github.decarc.mpaciencia.core.ranking

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LeaderboardTest {
    private fun entry(score: Int, at: Long = score.toLong()) =
        RankEntry(finalScore = score, points = 2000, moves = 300, elapsedMs = 600_000, gameNumber = 1, wonAtEpochMs = at)

    @Test
    fun `first win is position 1`() {
        val p = Leaderboard.insert(emptyList(), entry(40_000))
        assertEquals(1, p.position)
        assertNull(p.missing)
        assertEquals(1, p.entries.size)
    }

    @Test
    fun `entries stay sorted best first and keep at most 10`() {
        val ten = (1..10).map { entry(it * 1000) }
        val p = Leaderboard.insert(ten, entry(5_500))
        assertEquals(10, p.entries.size)
        assertEquals(6, p.position)
        assertEquals(listOf(10_000, 9_000, 8_000, 7_000, 6_000, 5_500, 5_000, 4_000, 3_000, 2_000), p.entries.map { it.finalScore })
    }

    @Test
    fun `tie goes behind the older win`() {
        val old = entry(30_000, at = 1)
        val p = Leaderboard.insert(listOf(old), entry(30_000, at = 2))
        assertEquals(2, p.position)
        assertEquals(old, p.entries.first())
    }

    @Test
    fun `score equal to the 10th does not enter and misses by 1`() {
        val ten = (1..10).map { entry(it * 1000) }
        val p = Leaderboard.insert(ten, entry(1_000, at = 99_999))
        assertNull(p.position)
        assertEquals(1, p.missing)
        assertEquals(ten.sortedByDescending { it.finalScore }, p.entries)
    }

    @Test
    fun `score below the 10th reports the gap`() {
        val p = Leaderboard.insert((1..10).map { entry(it * 1000) }, entry(400))
        assertEquals(601, p.missing)
    }
}
