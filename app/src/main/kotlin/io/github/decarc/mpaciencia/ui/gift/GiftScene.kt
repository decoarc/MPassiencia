package io.github.decarc.mpaciencia.ui.gift

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.graphics.toArgb
import io.github.decarc.mpaciencia.ui.theme.CardPaper
import io.github.decarc.mpaciencia.ui.theme.Cream
import io.github.decarc.mpaciencia.ui.theme.GoldShadow
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/** O roteiro do presente, em milissegundos. */
object GiftTimeline {
    const val PULL = 800f
    const val RELEASE = 2000f
    const val PAPER = 2650f
    const val END = 4100f
}

/**
 * O presente visto de cima: papel creme, fita em cruz e um laço vermelho. Tudo é malha 3D em perspectiva;
 * [draw] desenha o instante pedido e não guarda estado entre quadros. Onde o papel já abriu, nada é pintado.
 */
class GiftScene(private val width: Int, private val height: Int, density: Float) {
    private val unit = height.toFloat()
    private val halfW = width / 2f / unit
    private val camera = Camera(width / 2f, height / 2f, unit)
    private val featherPx = 0.6f * density

    private val bands = RibbonMesh(4 * (BAND_ROWS + 1))
    private val bow = RibbonMesh(2 * (LOOP_ROWS + 1) + 2 * (TAIL_ROWS + 1) + KNOT_ROWS + 1)
    private val ribbonPaint = Paint()

    private val paperPaint = Paint().apply {
        isFilterBitmap = true
        shader = BitmapShader(paperTile(density), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    }
    private val shadePaint = Paint()
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(0f, 0f, 1f, intArrayOf(0x66000000, 0x33000000, 0), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
    }

    private val paperPos = FloatArray((PAPER_COLS + 1) * (PAPER_ROWS + 1) * 2)
    private val paperTex = FloatArray(paperPos.size)
    private val paperShade = IntArray(paperPos.size / 2)
    private val paperBack = IntArray(paperPos.size / 2)
    private val paperIndex = ShortArray(PAPER_COLS * PAPER_ROWS * 6)
    private val edgePos = FloatArray((PAPER_ROWS + 1) * 4)
    private val edgeColor = IntArray((PAPER_ROWS + 1) * 2)
    private val edgeIndex = ShortArray(PAPER_ROWS * 6)

    // Até o Android 9 a GPU não desenha malhas: o quadro é pintado num bitmap com metade da resolução.
    private val soft: Bitmap? =
        if (Build.VERSION.SDK_INT < 29) Bitmap.createBitmap(width / 2, height / 2, Bitmap.Config.ARGB_8888) else null
    private val softPaint = Paint(Paint.FILTER_BITMAP_FLAG)

    fun draw(canvas: Canvas, t: Float) {
        if (soft == null) {
            render(canvas, t)
            return
        }
        soft.eraseColor(0)
        val c = Canvas(soft)
        c.scale(soft.width / width.toFloat(), soft.height / height.toFloat())
        render(c, t)
        canvas.save()
        canvas.scale(width / soft.width.toFloat(), height / soft.height.toFloat())
        canvas.drawBitmap(soft, 0f, 0f, softPaint)
        canvas.restore()
    }

    private fun render(canvas: Canvas, t: Float) {
        val open = ease(t, GiftTimeline.PAPER, GiftTimeline.END)
        if (open >= 1f) return
        flap(canvas, open, side = -1f)
        flap(canvas, open, side = 1f)
        if (t < GiftTimeline.PAPER + 150f) {
            drawBands(canvas, t)
            drawBow(canvas, t)
        }
    }

    // ---- Papel ----

    /**
     * Uma metade do papel, presa na borda da tela, que se enrola do centro para fora. O ponto a uma distância d da
     * borda fica plano até a linha da dobra; depois dela, contorna um cilindro e volta por cima, mostrando o avesso.
     */
    private fun flap(canvas: Canvas, open: Float, side: Float) {
        val radius = 0.13f
        val fold = halfW - open * (halfW + 2.2f * radius)
        val skew = 0.22f * sin(PI_F * open)
        var k = 0
        for (r in 0..PAPER_ROWS) {
            val y = (r / PAPER_ROWS.toFloat() - 0.5f) * 1.04f
            val c = fold + skew * y
            for (i in 0..PAPER_COLS) {
                // As colunas da malha acompanham a dobra, para a luz não serrilhar.
                val d = (c + FOLD_STOPS[i] * radius).coerceIn(0f, halfW)
                val a = (d - c) / radius
                val x: Float
                val z: Float
                val light: Float
                when {
                    a <= 0f -> {
                        x = d
                        z = 0f
                        light = 1f - 0.30f * open.coerceAtMost(0.1f) * 10f * exp(a * 1.2f)
                    }
                    a < PI_F -> {
                        x = c + radius * sin(a)
                        z = radius * (1f - cos(a))
                        light = 0.70f + 0.22f * sin(a) + (if (a > PI_F / 2) 0.12f * -cos(a) else 0f)
                    }
                    else -> {
                        x = c - (a - PI_F) * radius
                        z = 2f * radius
                        light = 0.82f + 0.12f * (1f - exp(PI_F - a))
                    }
                }
                val sx = side * (halfW - x)
                paperPos[k * 2] = camera.x(sx, z)
                paperPos[k * 2 + 1] = camera.y(y, z)
                paperTex[k * 2] = (side * (halfW - d) + halfW) * unit
                paperTex[k * 2 + 1] = (y + 0.5f) * unit
                paperShade[k] = ((1f - light).coerceIn(0f, 1f) * 255).toInt() shl 24
                paperBack[k] = scaled(PAPER_BACK, light)
                k++
            }
        }
        if (open > 0f) flapShadow(canvas, fold, skew, radius, side, open)

        // Primeiro a face com estampa, depois o avesso, que está sempre por cima.
        val n = paperIndices(0, BACK_FROM)
        canvas.drawVertices(Canvas.VertexMode.TRIANGLES, paperPos.size, paperPos, 0, paperTex, 0, null, 0, paperIndex, 0, n, paperPaint)
        canvas.drawVertices(Canvas.VertexMode.TRIANGLES, paperPos.size, paperPos, 0, null, 0, paperShade, 0, paperIndex, 0, n, shadePaint)
        if (open > 0f) {
            val m = paperIndices(BACK_FROM, PAPER_COLS)
            canvas.drawVertices(Canvas.VertexMode.TRIANGLES, paperPos.size, paperPos, 0, null, 0, paperBack, 0, paperIndex, 0, m, shadePaint)
        }
    }

    /** Os triângulos das colunas [from] até [until]; devolve quantos índices usou. */
    private fun paperIndices(from: Int, until: Int): Int {
        var n = 0
        for (r in 0 until PAPER_ROWS) {
            for (i in from until until) {
                val k = r * (PAPER_COLS + 1) + i
                paperIndex[n++] = k.toShort()
                paperIndex[n++] = (k + 1).toShort()
                paperIndex[n++] = (k + PAPER_COLS + 1).toShort()
                paperIndex[n++] = (k + 1).toShort()
                paperIndex[n++] = (k + PAPER_COLS + 2).toShort()
                paperIndex[n++] = (k + PAPER_COLS + 1).toShort()
            }
        }
        return n
    }

    /** A sombra do rolo de papel caindo sobre a mesa que aparece. */
    private fun flapShadow(canvas: Canvas, fold: Float, skew: Float, radius: Float, side: Float, open: Float) {
        val dark = (110 * ease(open, 0f, 0.15f)).toInt() shl 24
        for (r in 0..PAPER_ROWS) {
            val y = (r / PAPER_ROWS.toFloat() - 0.5f) * 1.04f
            val near = side * (halfW - (fold + skew * y))
            val far = side * (halfW - (fold + skew * y + radius * 2.6f)).coerceAtLeast(0f)
            edgePos[r * 4] = camera.x(near, 0f)
            edgePos[r * 4 + 1] = camera.y(y, 0f)
            edgePos[r * 4 + 2] = camera.x(far, 0f)
            edgePos[r * 4 + 3] = camera.y(y, 0f)
            edgeColor[r * 2] = dark
            edgeColor[r * 2 + 1] = 0
            if (r < PAPER_ROWS) {
                val k = r * 2
                val o = r * 6
                edgeIndex[o] = k.toShort()
                edgeIndex[o + 1] = (k + 1).toShort()
                edgeIndex[o + 2] = (k + 2).toShort()
                edgeIndex[o + 3] = (k + 1).toShort()
                edgeIndex[o + 4] = (k + 3).toShort()
                edgeIndex[o + 5] = (k + 2).toShort()
            }
        }
        canvas.drawVertices(Canvas.VertexMode.TRIANGLES, edgePos.size, edgePos, 0, null, 0, edgeColor, 0, edgeIndex, 0, edgeIndex.size, shadePaint)
    }

    // ---- Fita em cruz ----

    private fun drawBands(canvas: Canvas, t: Float) {
        bands.begin()
        val across = accelerate(t, GiftTimeline.RELEASE + 50f, GiftTimeline.PAPER)
        val along = accelerate(t, GiftTimeline.RELEASE + 150f, GiftTimeline.PAPER + 100f)
        band(1f, 0f, halfW, across, 0f)
        band(-1f, 0f, halfW, across, 0f)
        band(0f, -1f, 0.5f, along, 0.002f)
        band(0f, 1f, 0.5f, along, 0.002f)
        bands.draw(canvas, ribbonPaint)
    }

    /** Meia fita, do centro até a borda. Solta, ela escorrega para fora com a ponta erguida. */
    private fun band(dx: Float, dy: Float, reach: Float, slide: Float, bias: Float) {
        if (slide >= 1f) return
        val lift = ease(slide, 0f, 0.25f) * 0.20f
        bands.ribbon(camera, BAND_ROWS, featherPx / (BAND_W * unit), bias) { s, v, out ->
            val d = s * (reach + 0.05f)
            val along = d + slide * (reach + 0.35f)
            val w = v * BAND_W
            out[0] = dx * along - dy * w
            out[1] = dy * along + dx * w
            out[2] = 0.004f * (1f - v * v) + lift * exp(-d / 0.10f)
        }
    }

    // ---- Laço ----

    private fun drawBow(canvas: Canvas, t: Float) {
        val fly = accelerate(t, GiftTimeline.RELEASE, GiftTimeline.PAPER + 100f)
        if (fly >= 1f) return
        // Cada lado do laço some para dentro do nó à medida que a sua ponta é puxada.
        val right = ease(t, GiftTimeline.PULL, GiftTimeline.RELEASE - 250f)
        val left = ease(t, GiftTimeline.PULL + 300f, GiftTimeline.RELEASE)
        val breath = sin(t / 1000f * 2f * PI_F * 0.8f)
        val tug = ease(t, GiftTimeline.PULL - 150f, GiftTimeline.PULL + 250f)

        shadow(canvas, 0.02f, 0.05f, 0.16f, 0.12f, 1f - ease(t, GiftTimeline.RELEASE - 100f, GiftTimeline.RELEASE + 250f))
        shadow(canvas, 0.24f, 0.03f, 0.24f, 0.13f, 1f - right)
        shadow(canvas, -0.20f, 0.03f, 0.24f, 0.13f, 1f - left)

        bow.begin(tilt = TILT, sway = 0.05f * breath * (1f - tug) + 0.06f * tug * (1f - fly))
        tail(1f, right, fly, t)
        tail(-1f, left, fly, t)
        if (right < 1f) loop(1f, right, breath)
        if (left < 1f) loop(-1f, left, breath)
        knot(ease(t, GiftTimeline.RELEASE - 100f, GiftTimeline.RELEASE + 250f), right)
        bow.draw(canvas, ribbonPaint)
    }

    private fun shadow(canvas: Canvas, x: Float, y: Float, rx: Float, ry: Float, strength: Float) {
        if (strength <= 0f) return
        shadowPaint.alpha = (255 * strength).toInt()
        canvas.save()
        canvas.translate(camera.x(x, 0f), camera.y(y, 0f))
        canvas.scale(rx * unit, ry * unit)
        canvas.drawCircle(0f, 0f, 1f, shadowPaint)
        canvas.restore()
    }

    private fun loop(side: Float, pulled: Float, breath: Float) {
        val left = 1f - pulled
        val length = 0.36f * left
        val puff = 0.105f * (0.25f + 0.75f * left) * (1f + 0.03f * breath)
        val dirX = side * cos(LOOP_ANGLE)
        val dirY = -sin(LOOP_ANGLE)
        bow.ribbon(camera, LOOP_ROWS, featherPx / (BOW_W * unit)) { s, v, out ->
            val bulge = sin(PI_F * s)
            val reach = length * bulge
            val w = v * BOW_W * (0.42f + 0.58f * ease(bulge, 0f, 0.9f)) * (0.55f + 0.45f * left)
            // Pregas junto ao nó, que somem na ponta da alça.
            val pleat = 0.013f * cos(v * 2.5f * PI_F) * exp(-reach / 0.10f)
            out[0] = dirX * reach - dirY * w * side
            out[1] = dirY * reach + dirX * w * side
            out[2] = 0.075f + puff * sin(2f * PI_F * s) * (0.5f + 0.5f * bulge) + 0.05f * bulge + pleat
        }
    }

    private fun tail(side: Float, pulled: Float, fly: Float, t: Float) {
        val angle = if (side > 0f) 0.66f else 0.80f
        val dirX = side * cos(angle)
        val dirY = sin(angle)
        val length = 0.34f + 0.62f * pulled
        val slack = 1f - 0.75f * pulled
        val start = fly * 1.9f
        bow.ribbon(camera, TAIL_ROWS, featherPx / (BOW_W * unit), bias = -0.02f) { s, v, out ->
            // Ponta em rabo de andorinha.
            val notch = 0.05f * (1f - abs(v)) * ease(s, 0.6f, 1f)
            val d = length * s - notch
            val w = v * BOW_W * (0.5f + 0.4f * ease(s, 0f, 0.35f))
            val curve = 0.045f * side * sin(d * 9f) * slack
            val along = start + d
            out[0] = dirX * along - dirY * (w + curve)
            out[1] = dirY * along + dirX * (w + curve)
            out[2] = 0.05f - 0.03f * ease(s, 0f, 0.4f) +
                0.028f * sin(d * 17f + side + t / 160f * pulled) * slack * ease(s, 0f, 0.3f) +
                0.26f * pulled * s * s + 0.10f * fly
        }
    }

    private fun knot(loosen: Float, pulled: Float) {
        if (loosen >= 1f) return
        val size = (1f - loosen) * (1f + 0.10f * pulled)
        bow.ribbon(camera, KNOT_ROWS, featherPx / (KNOT_W * unit), bias = 0.10f) { s, v, out ->
            val a = (s - 0.5f) * 1.25f * PI_F
            val belly = 1f - 0.16f * v * v + 0.05f * cos(v * 2f * PI_F)
            out[0] = v * KNOT_W * size * (1f - 0.12f * (1f - cos(a)))
            out[1] = sin(a) * 0.062f * belly * size
            out[2] = 0.085f + cos(a) * 0.058f * belly * size
        }
    }

    private companion object {
        const val BAND_W = 0.055f
        const val BOW_W = 0.085f
        const val KNOT_W = 0.052f
        const val TILT = 0.55f
        const val LOOP_ANGLE = 0.20f
        const val BAND_ROWS = 28
        const val LOOP_ROWS = 44
        const val TAIL_ROWS = 34
        const val KNOT_ROWS = 14
        const val PAPER_ROWS = 16

        // Distância até a dobra, em raios do rolo: trecho plano, 16 passos de meia-volta e o avesso.
        val FOLD_STOPS = floatArrayOf(-100f, -4f, -2.5f, -1.5f, -0.8f, -0.4f) +
            FloatArray(17) { PI_F * it / 16f } +
            floatArrayOf(3.4f, 3.8f, 4.4f, 5.2f, 6.5f, 8f, 100f)
        val PAPER_COLS = FOLD_STOPS.size - 1
        const val BACK_FROM = 6 + 8 // a partir de um quarto de volta aparece o avesso
        val PAPER_BACK = CardPaper.toArgb()

        fun scaled(color: Int, light: Float): Int {
            fun ch(shift: Int) = ((color shr shift and 255) * light).toInt().coerceIn(0, 255) shl shift
            return (255 shl 24) or ch(16) or ch(8) or ch(0)
        }

        /** Papel de presente: creme com losangos dourados miúdos. */
        fun paperTile(density: Float): Bitmap {
            val size = (44 * density).toInt().coerceAtLeast(8)
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Cream.toArgb(), PorterDuff.Mode.SRC)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GoldShadow.copy(alpha = 0.55f).toArgb() }
            fun diamond(cx: Float, cy: Float) {
                val rx = size * 0.075f
                val ry = size * 0.115f
                canvas.drawPath(
                    Path().apply {
                        moveTo(cx, cy - ry)
                        lineTo(cx + rx, cy)
                        lineTo(cx, cy + ry)
                        lineTo(cx - rx, cy)
                        close()
                    },
                    paint,
                )
            }
            diamond(size * 0.25f, size * 0.25f)
            diamond(size * 0.75f, size * 0.75f)
            return bmp
        }
    }
}
