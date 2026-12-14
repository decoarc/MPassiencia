package io.github.decarc.mpaciencia.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Ícones próprios, num traço só (2 de 24), desenhados para o app. A cor vem do `tint`. */
object TableIcons {
    private fun icon(name: String, vararg strokes: String, fills: List<String> = emptyList()): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            strokes.forEach {
                addPath(
                    addPathNodes(it),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
            fills.forEach { addPath(addPathNodes(it), fill = SolidColor(Color.Black)) }
        }.build()

    val Undo = icon("undo", "M9 14L4 9l5-5", "M4 9h10.5a5.5 5.5 0 0 1 0 11H11")
    val Hint = icon(
        "hint",
        "M9 18h6", "M10 21h4",
        "M12 3a6 6 0 0 0-3.6 10.8c.7.6 1.1 1.4 1.1 2.2h5c0-.8.4-1.6 1.1-2.2A6 6 0 0 0 12 3z",
    )
    val Menu = icon("menu", "M4 7h16", "M4 12h16", "M4 17h16")
    val SoundOn = icon("sound-on", "M4 9h3l5-4v14l-5-4H4z", "M16 9.5a3.5 3.5 0 0 1 0 5", "M18.5 7a7 7 0 0 1 0 10")
    val SoundOff = icon("sound-off", "M4 9h3l5-4v14l-5-4H4z", "M16 9.5l5 5", "M21 9.5l-5 5")
    val Settings = icon(
        "settings",
        "M4 7h9", "M19 7h1", "M4 17h3", "M13 17h7",
        "M16 4.5a2.5 2.5 0 1 1 0 5a2.5 2.5 0 1 1 0-5z",
        "M10 14.5a2.5 2.5 0 1 1 0 5a2.5 2.5 0 1 1 0-5z",
    )
    val Back = icon("back", "M15 5l-7 7 7 7")
    val Recycle = icon("recycle", "M19.5 12a7.5 7.5 0 1 1-2.2-5.3", "M20 3.5v4.2h-4.2")
    val Play = icon("play", fills = listOf("M8 5.2v13.6a.8.8 0 0 0 1.2.7l10.6-6.8a.8.8 0 0 0 0-1.4L9.2 4.5A.8.8 0 0 0 8 5.2z"))
}
