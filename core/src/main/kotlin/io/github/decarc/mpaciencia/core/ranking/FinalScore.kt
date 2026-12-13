package io.github.decarc.mpaciencia.core.ranking

import io.github.decarc.mpaciencia.core.model.DrawMode
import kotlin.math.roundToInt

/**
 * Pontuação final de uma vitória, a nota do ranking:
 * `R = 1000 · [10 · P/2000 + 20 · min(J_ref/J, 2) + 20 · min(T_ref/T, 2)]`.
 * Uma partida no ritmo de referência vale 50 000; o teto deixa tudo abaixo de 100 000.
 */
object FinalScore {
    private const val SCALE = 1000.0
    private const val W_POINTS = 10.0
    private const val W_MOVES = 20.0
    private const val W_TIME = 20.0
    private const val P_REF = 2000.0
    private const val CAP = 2.0

    private fun movesRef(mode: DrawMode) = when (mode) {
        DrawMode.ONE -> 379.0
        DrawMode.THREE -> 321.0
    }

    private fun secondsRef(mode: DrawMode) = when (mode) {
        DrawMode.ONE -> 960.0
        DrawMode.THREE -> 880.0
    }

    fun of(points: Int, moves: Int, elapsedMs: Long, mode: DrawMode): Int {
        val p = points / P_REF
        val j = ratio(movesRef(mode), moves.toDouble())
        val t = ratio(secondsRef(mode), elapsedMs / 1000.0)
        return (SCALE * (W_POINTS * p + W_MOVES * j + W_TIME * t)).roundToInt()
    }

    /** `ref / value`, no máximo [CAP]; zero (ou menos) também vale o teto. */
    private fun ratio(ref: Double, value: Double): Double =
        if (value <= 0.0) CAP else minOf(ref / value, CAP)
}
