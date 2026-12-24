package io.github.decarc.mpaciencia.ui.gift

import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.ui.graphics.toArgb
import io.github.decarc.mpaciencia.ui.theme.CardRed
import io.github.decarc.mpaciencia.ui.theme.Gold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Uma superfície no espaço: [s] corre ao longo da fita (0 a 1) e [v] de uma borda à outra (-1 a 1).
 * Unidade: a altura da tela. x para a direita, y para baixo, z para fora da tela.
 */
fun interface Surface {
    fun at(s: Float, v: Float, out: FloatArray)
}

/** Câmera em perspectiva, olhando o centro da tela de frente. */
class Camera(val cx: Float, val cy: Float, val unit: Float) {
    fun scale(z: Float) = DISTANCE / (DISTANCE - z.coerceAtMost(DISTANCE * 0.8f))
    fun x(x: Float, z: Float) = cx + x * unit * scale(z)
    fun y(y: Float, z: Float) = cy + y * unit * scale(z)

    private companion object {
        const val DISTANCE = 2.2f
    }
}

/**
 * Junta tiras de fita em triângulos com cor por vértice (cetim vermelho com friso dourado) e as desenha
 * de trás para a frente. Os vetores são reaproveitados a cada quadro.
 */
class RibbonMesh(maxRows: Int) {
    private val pos = FloatArray(maxRows * CROSS * 2)
    private val colors = IntArray(maxRows * CROSS)
    private val quads = IntArray(maxRows * (CROSS - 1))
    private val order = LongArray(maxRows * (CROSS - 1))
    private val indices = ShortArray(maxRows * (CROSS - 1) * 6)
    private var vertices = 0
    private var quadCount = 0

    private val p = FloatArray(3)
    private val q = FloatArray(3)
    private val z = FloatArray(CROSS * 2)

    // Inclinação do laço: um giro em torno do eixo x e um balanço em torno do eixo y.
    private var cosTilt = 1f
    private var sinTilt = 0f
    private var cosSway = 1f
    private var sinSway = 0f

    fun begin(tilt: Float = 0f, sway: Float = 0f) {
        vertices = 0
        quadCount = 0
        cosTilt = cos(tilt)
        sinTilt = sin(tilt)
        cosSway = cos(sway)
        sinSway = sin(sway)
    }

    private fun eval(surface: Surface, s: Float, v: Float, out: FloatArray) {
        surface.at(s, v, out)
        val x = out[0] * cosSway + out[2] * sinSway
        val z1 = out[2] * cosSway - out[0] * sinSway
        val y = out[1] * cosTilt - z1 * sinTilt
        out[2] = z1 * cosTilt + out[1] * sinTilt
        out[0] = x
        out[1] = y
    }

    /** Uma tira com [rows] segmentos. [feather] é a largura, em v, da borda que suaviza o serrilhado. */
    fun ribbon(camera: Camera, rows: Int, feather: Float, bias: Float = 0f, surface: Surface) {
        for (i in 0..rows) {
            val s = i / rows.toFloat()
            for (j in 0 until CROSS) {
                val soft = j == 0 || j == CROSS - 1
                val v = CROSS_V[j] * (if (soft) 1f + feather else 1f)
                eval(surface, s, v, p)
                val px = p[0]
                val py = p[1]
                val pz = p[2]
                // Normal pelas diferenças ao longo e através da fita.
                val es = if (s < 0.5f) 0.004f else -0.004f
                eval(surface, s + es, v, q)
                var tx = (q[0] - px) * es
                var ty = (q[1] - py) * es
                var tz = (q[2] - pz) * es
                val tl = sqrt(tx * tx + ty * ty + tz * tz).coerceAtLeast(1e-9f)
                tx /= tl
                ty /= tl
                tz /= tl
                val ev = if (v < 0f) 0.02f else -0.02f
                eval(surface, s, v + ev, q)
                val wx = (q[0] - px) * ev
                val wy = (q[1] - py) * ev
                val wz = (q[2] - pz) * ev
                var nx = ty * wz - tz * wy
                var ny = tz * wx - tx * wz
                var nz = tx * wy - ty * wx
                val nl = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-12f)
                nx /= nl
                ny /= nl
                nz /= nl
                val k = vertices + j
                pos[k * 2] = camera.x(px, pz)
                pos[k * 2 + 1] = camera.y(py, pz)
                colors[k] = shade(CROSS_GOLD[j], tx, ty, tz, nx, ny, nz, if (soft) 0 else 255)
                z[CROSS + j] = pz
            }
            if (i > 0) {
                for (j in 0 until CROSS - 1) {
                    val depth = (z[j] + z[j + 1] + z[CROSS + j] + z[CROSS + j + 1]) / 4f + bias
                    quads[quadCount] = vertices - CROSS + j
                    order[quadCount] = (((depth + 8f) * 1e6f).toLong() shl 20) or quadCount.toLong()
                    quadCount++
                }
            }
            z.copyInto(z, 0, CROSS, CROSS * 2)
            vertices += CROSS
        }
    }

    /** Cetim: luz difusa dos dois lados e um brilho que corre atravessado à fita. */
    private fun shade(gold: Boolean, tx: Float, ty: Float, tz: Float, nx: Float, ny: Float, nz: Float, alpha: Int): Int {
        val diffuse = abs(nx * LX + ny * LY + nz * LZ)
        val light = 0.34f + 0.74f * diffuse
        val th = tx * HX + ty * HY + tz * HZ
        val sheen = sqrt((1f - th * th).coerceAtLeast(0f)).pow(26) * (0.10f + 0.30f * diffuse)
        val base = if (gold) GOLD else RED
        val r = channel(base shr 16 and 255, light, sheen)
        val g = channel(base shr 8 and 255, light, sheen * 0.72f)
        val b = channel(base and 255, light, sheen * 0.62f)
        return (alpha shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun channel(c: Int, light: Float, sheen: Float) = (c * light + 255f * sheen).toInt().coerceIn(0, 255)

    fun draw(canvas: Canvas, paint: Paint) {
        if (quadCount == 0) return
        order.sort(0, quadCount)
        var n = 0
        for (i in 0 until quadCount) {
            val a = quads[(order[i] and 0xFFFFF).toInt()]
            indices[n++] = a.toShort()
            indices[n++] = (a + 1).toShort()
            indices[n++] = (a + CROSS).toShort()
            indices[n++] = (a + 1).toShort()
            indices[n++] = (a + CROSS + 1).toShort()
            indices[n++] = (a + CROSS).toShort()
        }
        canvas.drawVertices(Canvas.VertexMode.TRIANGLES, vertices * 2, pos, 0, null, 0, colors, 0, indices, 0, n, paint)
    }

    private companion object {
        // Bordas transparentes, friso dourado e cinco pontos de vermelho.
        val CROSS_V = floatArrayOf(-1f, -1f, -0.84f, -0.84f, -0.5f, -0.17f, 0.17f, 0.5f, 0.84f, 0.84f, 1f, 1f)
        val CROSS_GOLD = BooleanArray(CROSS_V.size) { it <= 2 || it >= CROSS_V.size - 3 }
        val CROSS = CROSS_V.size
        val RED = CardRed.toArgb()
        val GOLD = Gold.toArgb()

        // Luz do alto, à esquerda; H fica entre a luz e quem olha.
        const val LX = -0.40f
        const val LY = -0.52f
        const val LZ = 0.755f
        const val HX = -0.213f
        const val HY = -0.277f
        const val HZ = 0.937f
    }
}

/** Curva suave de 0 a 1 enquanto [t] vai de [from] a [to]. */
internal fun ease(t: Float, from: Float, to: Float): Float {
    val x = ((t - from) / (to - from)).coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

/** Começa devagar e sai acelerando, como uma fita puxada. */
internal fun accelerate(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f).pow(2.2f)

internal const val PI_F = PI.toFloat()
