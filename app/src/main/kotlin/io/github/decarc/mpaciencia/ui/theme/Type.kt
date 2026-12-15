package io.github.decarc.mpaciencia.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.decarc.mpaciencia.R

/** Letras impressas no feltro: títulos e rótulos em versalete, bem espaçados. */
val Display = FontFamily(Font(R.font.marcellus_sc))

private fun sans(weight: Int) = Font(
    R.font.source_sans,
    FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/** Textos, números e índices das cartas. */
val Sans = FontFamily(sans(400), sans(500), sans(600), sans(700), sans(800), sans(900))

/** Algarismos de largura fixa: placar, tempo e ranking não "dançam" quando mudam. */
const val TABULAR = "tnum"

val TitleStyle = TextStyle(fontFamily = Display, fontSize = 28.sp, letterSpacing = 0.08.em, color = TitleCream)
val LabelCaps = TextStyle(fontFamily = Display, fontSize = 12.sp, letterSpacing = 0.14.em, color = Gold)
val BodyStyle = TextStyle(fontFamily = Sans, fontSize = 17.sp, lineHeight = 25.sp, color = TitleCream)
val NumberStyle = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontFeatureSettings = TABULAR, color = TitleCream)

private val base = Typography()

val AppTypography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Display),
    displayMedium = base.displayMedium.copy(fontFamily = Display),
    displaySmall = base.displaySmall.copy(fontFamily = Display),
    headlineLarge = base.headlineLarge.copy(fontFamily = Display),
    headlineMedium = base.headlineMedium.copy(fontFamily = Display),
    headlineSmall = base.headlineSmall.copy(fontFamily = Display),
    titleLarge = base.titleLarge.copy(fontFamily = Display),
    titleMedium = base.titleMedium.copy(fontFamily = Sans),
    titleSmall = base.titleSmall.copy(fontFamily = Sans),
    bodyLarge = base.bodyLarge.copy(fontFamily = Sans),
    bodyMedium = base.bodyMedium.copy(fontFamily = Sans),
    bodySmall = base.bodySmall.copy(fontFamily = Sans),
    labelLarge = base.labelLarge.copy(fontFamily = Sans),
    labelMedium = base.labelMedium.copy(fontFamily = Sans),
    labelSmall = base.labelSmall.copy(fontFamily = Sans),
)
