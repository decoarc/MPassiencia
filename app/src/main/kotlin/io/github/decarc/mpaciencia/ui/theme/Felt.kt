package io.github.decarc.mpaciencia.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/** Feltro mais escuro no centro, para ler textos longos e para os painéis. */
val FeltReading = lerp(FeltCenter, FeltEdge, 0.45f)

/** Trama do feltro: pontinhos claros e escuros quase invisíveis, gerados uma vez e repetidos. */
private val grain: ImageBitmap by lazy {
    val size = 96
    val bmp = ImageBitmap(size, size)
    val canvas = androidx.compose.ui.graphics.Canvas(bmp)
    val paint = Paint()
    val rnd = Random(7)
    repeat(size * size / 3) {
        paint.color = if (rnd.nextBoolean()) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.07f)
        val x = rnd.nextInt(size).toFloat()
        val y = rnd.nextInt(size).toFloat()
        canvas.drawRect(x, y, x + 1f, y + 1f, paint)
    }
    bmp
}

private val grainBrush by lazy { ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated)) }

private fun DrawScope.drawFelt(topLeft: Offset, size: Size, radius: Float, center: Color) {
    val c = Offset(topLeft.x + size.width / 2f, topLeft.y + size.height * 0.4f)
    val r = maxOf(size.width, size.height) * 0.75f
    val corner = CornerRadius(radius)
    drawRoundRect(Brush.radialGradient(listOf(center, FeltEdge), center = c, radius = r), topLeft, size, corner)
    drawRoundRect(grainBrush, topLeft, size, corner)
}

/** Feltro verde: degradê radial do centro (a 40% da altura) até a borda, com trama. */
fun Modifier.feltBackground(reading: Boolean = false): Modifier = drawBehind {
    drawFelt(Offset.Zero, size, 0f, if (reading) FeltReading else FeltCenter)
}

/**
 * A mesa inteira: borda de couro com costura dourada em volta do feltro.
 * O conteúdo deve usar o mesmo [rail] como recuo.
 */
fun Modifier.tableSurface(rail: Dp = 14.dp, corner: Dp = 28.dp, reading: Boolean = false): Modifier = drawBehind {
    val railPx = rail.toPx()
    drawRect(Brush.verticalGradient(listOf(Leather, LeatherDark)))
    // Brilho do couro acolchoado na borda de cima.
    drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent), endY = railPx), size = Size(size.width, railPx))
    val inner = Size(size.width - 2 * railPx, size.height - 2 * railPx)
    val tl = Offset(railPx, railPx)
    val cr = corner.toPx()
    drawFelt(tl, inner, cr, if (reading) FeltReading else FeltCenter)
    // Sombra do couro caindo sobre o feltro.
    drawRoundRect(Color.Black.copy(alpha = 0.28f), tl, inner, CornerRadius(cr), style = Stroke(5.dp.toPx()))
    // Costura.
    val s = railPx * 0.45f
    drawRoundRect(
        Stitch,
        Offset(s, s),
        Size(size.width - 2 * s, size.height - 2 * s),
        CornerRadius(cr + railPx - s),
        style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx()))),
    )
}
