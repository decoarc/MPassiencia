package io.github.decarc.mpaciencia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FeltScheme = lightColorScheme(
    primary = Gold,
    onPrimary = Ink,
    secondary = Gold,
    onSecondary = Ink,
    background = FeltEdge,
    onBackground = TitleCream,
    surface = FeltEdge,
    onSurface = TitleCream,
    outline = PrintedLine,
)

@Composable
fun MPacienciaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = FeltScheme, typography = AppTypography, content = content)
}
