package io.github.decarc.mpaciencia.core.ranking

import kotlinx.serialization.Serializable

/** Uma vitória no ranking. */
@Serializable
data class RankEntry(
    val finalScore: Int,
    val points: Int,
    val moves: Int,
    val elapsedMs: Long,
    val gameNumber: Int,
    val wonAtEpochMs: Long,
)

/** [position] é 1 a 10, ou `null` se a vitória ficou fora; [missing] é quanto faltou para o 10º lugar. */
data class Placement(val entries: List<RankEntry>, val position: Int?, val missing: Int?)

/** As 10 melhores vitórias de um modo: maior pontuação primeiro, e no empate a mais antiga. */
object Leaderboard {
    const val SIZE = 10

    private val order = compareByDescending<RankEntry> { it.finalScore }.thenBy { it.wonAtEpochMs }

    fun insert(entries: List<RankEntry>, entry: RankEntry): Placement {
        // A nova vai por último antes da ordenação estável: num empate total, fica atrás.
        val all = (entries + entry).sortedWith(order)
        val top = all.take(SIZE)
        val index = top.indexOfFirst { it === entry }
        if (index >= 0) return Placement(top, index + 1, null)
        return Placement(top, null, top.last().finalScore - entry.finalScore + 1)
    }
}
