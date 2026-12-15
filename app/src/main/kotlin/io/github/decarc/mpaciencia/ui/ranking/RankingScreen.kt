package io.github.decarc.mpaciencia.ui.ranking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import io.github.decarc.mpaciencia.ui.rules.ScreenHeader
import io.github.decarc.mpaciencia.ui.theme.Cream
import io.github.decarc.mpaciencia.ui.theme.CreamShadow
import io.github.decarc.mpaciencia.ui.theme.Gold
import io.github.decarc.mpaciencia.ui.theme.Ink
import io.github.decarc.mpaciencia.ui.theme.feltBackground

/** As 10 melhores vitórias, com uma aba para cada modo. */
@Composable
fun RankingScreen(ranking: Map<DrawMode, List<RankEntry>>, initialMode: DrawMode, onBack: () -> Unit) {
    var mode by remember { mutableStateOf(initialMode) }
    val entries = ranking[mode].orEmpty()
    Box(Modifier.fillMaxSize().feltBackground().windowInsetsPadding(WindowInsets.displayCutout)) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            ScreenHeader(stringResource(R.string.ranking_title), onBack)
            Column(
                Modifier.padding(top = 12.dp).widthIn(max = 520.dp).fillMaxWidth().align(Alignment.CenterHorizontally)
                    .background(Cream, RoundedCornerShape(14.dp)).verticalScroll(rememberScrollState()).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeTab(stringResource(R.string.mode_short_one), mode == DrawMode.ONE, "ranking-tab-one") { mode = DrawMode.ONE }
                    ModeTab(stringResource(R.string.mode_short_three), mode == DrawMode.THREE, "ranking-tab-three") { mode = DrawMode.THREE }
                }
                if (entries.isEmpty()) {
                    Text(stringResource(R.string.ranking_empty), color = Ink, fontSize = 16.sp, modifier = Modifier.padding(8.dp))
                } else {
                    RankingList(entries, highlight = null, animate = false)
                }
            }
        }
    }
}

@Composable
private fun ModeTab(label: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = if (selected) Gold else CreamShadow, contentColor = Ink),
        modifier = Modifier.heightIn(min = 48.dp).testTag(tag),
    ) { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) }
}
