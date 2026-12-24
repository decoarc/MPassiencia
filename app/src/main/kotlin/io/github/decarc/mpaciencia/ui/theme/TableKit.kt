package io.github.decarc.mpaciencia.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** Afunda um pouco ao toque, como uma ficha apertada contra o feltro. */
@Composable
private fun pressScale(source: MutableInteractionSource): Float {
    val pressed by source.collectIsPressedAsState()
    return animateFloatAsState(if (pressed) 0.95f else 1f, tween(90), label = "press").value
}

/** A ação principal da tela: pílula dourada. */
@Composable
fun GoldPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 56.dp,
) {
    val source = remember { MutableInteractionSource() }
    val scale = pressScale(source)
    val shape = RoundedCornerShape(50)
    Row(
        modifier
            .heightIn(min = height)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(6.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Gold, Color(0xFFF2C334))))
            .border(1.dp, GoldShadow, shape)
            .clickable(source, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 28.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Ink, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(label, fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Ink, letterSpacing = 0.01.em)
    }
}

/** Ação secundária: contorno dourado impresso no feltro. Selecionada, fica cheia de dourado. */
@Composable
fun LinePill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selected: Boolean = false,
    height: Dp = 48.dp,
    role: Role = Role.Button,
) {
    val source = remember { MutableInteractionSource() }
    val scale = pressScale(source)
    val shape = RoundedCornerShape(50)
    val fg = if (selected) Ink else TitleCream
    Row(
        modifier
            .heightIn(min = height)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(if (selected) Gold else Color.Black.copy(alpha = 0.10f))
            .border(1.2.dp, if (selected) Gold else PrintedLine, shape)
            .selectable(selected, source, indication = null, role = role, onClick = onClick)
            .padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (selected) Ink else Gold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(label, fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = fg, maxLines = 1)
    }
}

/** Botão de ícone em forma de ficha de cassino: aro com marcas creme, anel dourado e o ícone no meio. */
@Composable
fun ChipButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    // Apertada, a ficha encosta no feltro: desce um pouco e a sombra quase some.
    val press by animateFloatAsState(if (pressed) 1f else 0f, tween(90), label = "chip")
    Box(
        modifier
            .size(size)
            .graphicsLayer { translationY = press * 2.dp.toPx(); scaleX = 1f - press * 0.03f; scaleY = 1f - press * 0.03f }
            .shadow((4f - 3f * press).dp, CircleShape)
            .clip(CircleShape)
            .drawBehind {
                val r = this.size.minDimension / 2f
                drawCircle(Ink)
                // Marcas do aro, como numa ficha.
                repeat(6) { i ->
                    rotate(i * 60f) {
                        drawRect(Cream.copy(alpha = 0.9f), Offset(center.x - r * 0.13f, 0f), Size(r * 0.26f, r * 0.2f))
                    }
                }
                drawCircle(Color.Black.copy(alpha = 0.18f), r * 0.78f)
                drawCircle(PrintedLine, r * 0.72f, style = Stroke(1.dp.toPx()))
            }
            .clickable(source, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = TitleCream, modifier = Modifier.size(size * 0.42f))
    }
}

/** Linha dourada impressa no feltro. */
@Composable
fun PrintedRule(modifier: Modifier = Modifier, color: Color = PrintedLineFaint) {
    Canvas(modifier.fillMaxWidth().height(1.dp)) { drawRect(color) }
}

/** Opção escolhível: argola dourada com o centro cheio quando marcada. */
@Composable
fun ChoiceRow(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp)
            .selectable(selected, role = Role.RadioButton, onClick = onSelect),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChoiceLabel(label, selected)
        if (detail != null) {
            Text("  ·  $detail", style = BodyStyle.copy(color = CreamMuted))
        }
    }
}

/** A argola e o nome de uma opção; quem usa cuida do toque. */
@Composable
fun ChoiceLabel(label: String, selected: Boolean) {
    Row(Modifier.heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(22.dp)) {
            drawCircle(if (selected) Gold else PrintedLine, style = Stroke(1.6.dp.toPx()))
            if (selected) drawCircle(Gold, size.minDimension * 0.27f)
        }
        Spacer(Modifier.width(14.dp))
        Text(label, style = BodyStyle.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal))
    }
}

/** Abas em forma de pílulas lado a lado (modo do ranking, velocidade das animações). */
@Composable
fun <T> PillTabs(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, tagOf: (T) -> String = { "" }) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { (value, label) ->
            LinePill(
                label,
                onClick = { onSelect(value) },
                selected = value == selected,
                role = Role.Tab,
                modifier = Modifier.testTag(tagOf(value)),
            )
        }
    }
}

/** Título impresso: versalete creme, bem espaçado. */
@Composable
fun PrintedTitle(text: String, modifier: Modifier = Modifier, size: Int = 28) {
    Text(text, style = TitleStyle.copy(fontSize = size.sp), modifier = modifier, textAlign = TextAlign.Center)
}

/**
 * Tela secundária (Opções, Como Jogar, Ranking): mesa com borda de couro, ficha de voltar,
 * título impresso e o conteúdo numa coluna de leitura.
 */
@Composable
fun TableScreen(
    title: String,
    onBack: () -> Unit,
    backDescription: String,
    maxContentWidth: Dp = 640.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().tableSurface(reading = true)) {
        // Uma coluna só, centrada: cabeçalho, linha e conteúdo começam na mesma margem.
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout)
                .padding(start = 26.dp, end = 26.dp, top = 22.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.weight(1f).widthIn(max = maxContentWidth).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChipButton(TableIcons.Back, backDescription, onBack, Modifier.testTag("back"))
                    Spacer(Modifier.width(18.dp))
                    PrintedTitle(title, size = 26)
                }
                Spacer(Modifier.height(12.dp))
                PrintedRule(color = PrintedLine)
                Column(Modifier.weight(1f).fillMaxWidth(), content = content)
            }
        }
    }
}

/** Diálogo como uma mesinha: feltro com borda de couro, título impresso e ações embaixo. */
@Composable
fun TableDialog(
    onDismiss: () -> Unit,
    title: String?,
    modifier: Modifier = Modifier,
    width: Dp = 460.dp,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        TablePanel(modifier.width(width), title, actions, content)
    }
}

/** O mesmo painel do diálogo, para usar por cima da mesa (tela de vitória). */
@Composable
fun TablePanel(
    modifier: Modifier = Modifier,
    title: String?,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(26.dp)
    Box(modifier.shadow(18.dp, shape).clip(shape).tableSurface(rail = 9.dp, corner = 18.dp, reading = true)) {
        Column(Modifier.padding(horizontal = 30.dp, vertical = 24.dp)) {
            if (title != null) {
                PrintedTitle(title, Modifier.fillMaxWidth(), size = 24)
                Spacer(Modifier.height(12.dp))
                PrintedRule()
                Spacer(Modifier.height(10.dp))
            }
            content()
            if (actions != null) {
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
        }
    }
}

/** Ação de texto discreta (Cancelar, Voltar) num diálogo. */
@Composable
fun TextAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(50)).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = CreamMuted) }
}

/** Rótulo pequeno em versalete dourado (cabeçalho de grupo nas Opções, colunas do ranking). */
@Composable
fun CapsLabel(text: String, modifier: Modifier = Modifier, color: Color = Gold) {
    Text(text.uppercase(), style = LabelCaps.copy(color = color), modifier = modifier)
}
