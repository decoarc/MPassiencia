package io.github.decarc.mpaciencia.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.core.model.Card
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.model.Suit
import io.github.decarc.mpaciencia.data.AnimationSpeed
import io.github.decarc.mpaciencia.data.DeckStyle
import io.github.decarc.mpaciencia.data.Settings
import io.github.decarc.mpaciencia.ui.cards.CardFace
import io.github.decarc.mpaciencia.ui.theme.CapsLabel
import io.github.decarc.mpaciencia.ui.theme.ChoiceLabel
import io.github.decarc.mpaciencia.ui.theme.ChoiceRow
import io.github.decarc.mpaciencia.ui.theme.FeltEdge
import io.github.decarc.mpaciencia.ui.theme.Gold
import io.github.decarc.mpaciencia.ui.theme.Ink
import io.github.decarc.mpaciencia.ui.theme.PillTabs
import io.github.decarc.mpaciencia.ui.theme.PrintedLine
import io.github.decarc.mpaciencia.ui.theme.PrintedRule
import io.github.decarc.mpaciencia.ui.theme.TableScreen
import io.github.decarc.mpaciencia.ui.theme.TitleCream

@Composable
fun SettingsScreen(settings: Settings, onChange: ((Settings) -> Settings) -> Unit, onBack: () -> Unit) {
    TableScreen(stringResource(R.string.settings_title), onBack, stringResource(R.string.back), maxContentWidth = 560.dp) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 16.dp)) {
            Section(stringResource(R.string.settings_default_mode)) {
                ChoiceRow(
                    stringResource(R.string.mode_one), settings.defaultDrawMode == DrawMode.ONE,
                    { onChange { it.copy(defaultDrawMode = DrawMode.ONE) } },
                    Modifier.testTag("settings-mode-one"), detail = stringResource(R.string.mode_one_level),
                )
                ChoiceRow(
                    stringResource(R.string.mode_three), settings.defaultDrawMode == DrawMode.THREE,
                    { onChange { it.copy(defaultDrawMode = DrawMode.THREE) } },
                    Modifier.testTag("settings-mode-three"), detail = stringResource(R.string.mode_three_level),
                )
            }
            PrintedRule()
            Section(stringResource(R.string.settings_deck)) {
                Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DeckChoice(
                        stringResource(R.string.deck_simple), DeckStyle.SIMPLE, settings.deckStyle,
                        { onChange { it.copy(deckStyle = DeckStyle.SIMPLE) } }, Modifier.weight(1f),
                    )
                    DeckChoice(
                        stringResource(R.string.deck_classic), DeckStyle.CLASSIC, settings.deckStyle,
                        { onChange { it.copy(deckStyle = DeckStyle.CLASSIC) } }, Modifier.weight(1f),
                    )
                }
            }
            PrintedRule()
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("settings-sound")
                    .toggleable(settings.soundOn, role = Role.Switch) { on -> onChange { it.copy(soundOn = on) } },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CapsLabel(stringResource(R.string.settings_sound), Modifier.weight(1f))
                Switch(
                    checked = settings.soundOn,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Ink,
                        checkedTrackColor = Gold,
                        checkedBorderColor = Gold,
                        uncheckedThumbColor = TitleCream.copy(alpha = 0.8f),
                        uncheckedTrackColor = FeltEdge,
                        uncheckedBorderColor = PrintedLine,
                    ),
                )
            }
            PrintedRule()
            Section(stringResource(R.string.settings_speed)) {
                val labels = mapOf(
                    AnimationSpeed.NORMAL to R.string.speed_normal,
                    AnimationSpeed.FAST to R.string.speed_fast,
                    AnimationSpeed.OFF to R.string.speed_off,
                )
                Row(Modifier.padding(top = 4.dp)) {
                    PillTabs(
                        AnimationSpeed.entries.map { it to stringResource(labels.getValue(it)) },
                        selected = settings.animationSpeed,
                        onSelect = { speed -> onChange { it.copy(animationSpeed = speed) } },
                        tagOf = { "settings-speed-${it.name}" },
                    )
                }
            }
        }
    }
}

private val deckSample = listOf(Card(Suit.HEARTS, 6, 0), Card(Suit.SPADES, 12, 0), Card(Suit.DIAMONDS, 13, 0))

/** Um baralho para escolher: três cartas de amostra e a argola com o nome. As cartas também são o alvo do toque. */
@Composable
private fun DeckChoice(label: String, deck: DeckStyle, selected: DeckStyle, onSelect: () -> Unit, modifier: Modifier) {
    Column(
        modifier.testTag("settings-deck-${deck.name}")
            .selectable(deck == selected, role = Role.RadioButton, onClick = onSelect),
    ) {
        Row(Modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            deckSample.forEach { CardFace(it, Modifier.width(54.dp), deck) }
        }
        ChoiceLabel(label, deck == selected)
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(vertical = 8.dp)) {
        CapsLabel(title, Modifier.padding(bottom = 4.dp))
        content()
    }
}
