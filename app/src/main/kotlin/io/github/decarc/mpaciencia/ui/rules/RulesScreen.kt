package io.github.decarc.mpaciencia.ui.rules

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.ui.theme.BodyStyle
import io.github.decarc.mpaciencia.ui.theme.CapsLabel
import io.github.decarc.mpaciencia.ui.theme.PrintedRule
import io.github.decarc.mpaciencia.ui.theme.TableScreen

@Composable
fun RulesScreen(onBack: () -> Unit) {
    val sections = listOf(
        R.string.rules_goal_title to R.string.rules_goal,
        R.string.rules_table_title to R.string.rules_table,
        R.string.rules_columns_title to R.string.rules_columns,
        R.string.rules_stock_title to R.string.rules_stock,
        R.string.rules_play_title to R.string.rules_play,
    )
    TableScreen(stringResource(R.string.rules_title), onBack, stringResource(R.string.back), maxContentWidth = 720.dp) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 16.dp)) {
            sections.forEachIndexed { i, (title, body) ->
                if (i > 0) PrintedRule()
                // Título à esquerda, como a legenda impressa numa mesa; texto à direita, numa medida confortável.
                Row(Modifier.padding(vertical = 14.dp)) {
                    CapsLabel(stringResource(title), Modifier.width(150.dp).padding(top = 5.dp, end = 16.dp))
                    Text(stringResource(body), style = BodyStyle, textAlign = TextAlign.Start, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
