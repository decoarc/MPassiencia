package io.github.decarc.mpaciencia.ui.ranking

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import io.github.decarc.mpaciencia.ui.theme.BodyStyle
import io.github.decarc.mpaciencia.ui.theme.CreamMuted
import io.github.decarc.mpaciencia.ui.theme.PillTabs
import io.github.decarc.mpaciencia.ui.theme.TableScreen

/**
 * As 10 melhores vitórias, com uma aba para cada modo. Enquanto [ranking] é `null` (o arquivo
 * ainda está sendo lido), a lista fica vazia em vez de dizer "nenhuma vitória".
 */
@Composable
fun RankingScreen(ranking: Map<DrawMode, List<RankEntry>>?, initialMode: DrawMode, onBack: () -> Unit) {
    var mode by remember { mutableStateOf(initialMode) }
    TableScreen(stringResource(R.string.ranking_title), onBack, stringResource(R.string.back), maxContentWidth = 560.dp) {
        Spacer(Modifier.height(16.dp))
        PillTabs(
            listOf(DrawMode.ONE to stringResource(R.string.mode_short_one), DrawMode.THREE to stringResource(R.string.mode_short_three)),
            selected = mode,
            onSelect = { mode = it },
            tagOf = { if (it == DrawMode.ONE) "ranking-tab-one" else "ranking-tab-three" },
        )
        Spacer(Modifier.height(10.dp))
        if (ranking != null) {
            val entries = ranking[mode].orEmpty()
            if (entries.isEmpty()) {
                Text(
                    stringResource(R.string.ranking_empty),
                    style = BodyStyle.copy(color = CreamMuted),
                    modifier = Modifier.padding(top = 28.dp),
                )
            } else {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    RankingHeader()
                    RankingList(entries, highlight = null, animate = false)
                }
            }
        }
    }
}
