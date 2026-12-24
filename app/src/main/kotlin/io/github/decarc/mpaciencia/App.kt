package io.github.decarc.mpaciencia

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import io.github.decarc.mpaciencia.audio.SoundPlayer
import io.github.decarc.mpaciencia.audio.SoundPoolBackend
import io.github.decarc.mpaciencia.data.DataStoreSettingsStore
import io.github.decarc.mpaciencia.data.FileGameStore
import io.github.decarc.mpaciencia.data.FileRankingStore
import io.github.decarc.mpaciencia.data.GiftStore
import io.github.decarc.mpaciencia.data.settingsDataStore
import io.github.decarc.mpaciencia.ui.cards.LocalDeckStyle
import io.github.decarc.mpaciencia.ui.game.GameEntry
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import io.github.decarc.mpaciencia.ui.game.GameViewModel
import io.github.decarc.mpaciencia.ui.gift.GiftIntro
import io.github.decarc.mpaciencia.ui.menu.MenuScreen
import io.github.decarc.mpaciencia.ui.menu.NewGameDialog
import io.github.decarc.mpaciencia.ui.ranking.RankingScreen
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import io.github.decarc.mpaciencia.ui.rules.RulesScreen
import io.github.decarc.mpaciencia.ui.settings.SettingsScreen
import io.github.decarc.mpaciencia.ui.theme.GoldPill
import io.github.decarc.mpaciencia.ui.theme.LinePill
import io.github.decarc.mpaciencia.ui.theme.TableDialog
import io.github.decarc.mpaciencia.ui.theme.TableIcons
import io.github.decarc.mpaciencia.ui.theme.TextAction
import kotlinx.serialization.Serializable

@Serializable data object MenuRoute : NavKey

@Serializable data object GameRoute : NavKey

@Serializable data object RulesRoute : NavKey

@Serializable data object SettingsRoute : NavKey

@Serializable data object RankingRoute : NavKey

/** Volta uma tela só se [route] ainda estiver no topo: um toque duplo não esvazia a pilha. */
fun popIfTop(backStack: MutableList<NavKey>, route: NavKey) {
    if (backStack.size > 1 && backStack.last() == route) backStack.removeAt(backStack.lastIndex)
}

@Composable
fun App() {
    val context = LocalContext.current.applicationContext
    val rankingStore = remember(context) { FileRankingStore(context.filesDir) }
    val vm: GameViewModel = viewModel(
        factory = GameViewModel.factory(
            FileGameStore(context.filesDir),
            DataStoreSettingsStore(context.settingsDataStore),
            rankingStore,
        ),
    )
    val ui by vm.state.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val player = remember { SoundPlayer(SoundPoolBackend(context)) { vm.settings.value.soundOn } }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(vm, player) { vm.sounds.collect(player::play) }

    val backStack = rememberNavBackStack(MenuRoute)
    var showNewGame by remember { mutableStateOf(false) }
    var showInGameMenu by remember { mutableStateOf(false) }

    fun openGame() {
        if (backStack.lastOrNull() != GameRoute) {
            backStack.removeAll { it != MenuRoute }
            backStack.add(GameRoute)
        }
    }

    fun toMenu() {
        backStack.removeAll { it != MenuRoute }
    }

    // O relógio corre só com a mesa à vista, sem menu ou diálogo aberto, e com o app em primeiro plano.
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val started = lifecycleState.isAtLeast(Lifecycle.State.STARTED)
    val tableVisible = backStack.lastOrNull() == GameRoute && !showInGameMenu && !showNewGame && ui.game != null
    LaunchedEffect(tableVisible, started) {
        if (tableVisible && started) vm.resume() else vm.pause()
    }

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
        entryProvider = entryProvider {
            entry<MenuRoute> {
                MenuScreen(
                    hasSavedGame = ui.hasSavedGame,
                    soundOn = settings.soundOn,
                    onContinue = {
                        vm.continueSaved()
                        openGame()
                    },
                    onNewGame = { showNewGame = true },
                    onRules = { backStack.add(RulesRoute) },
                    onSettings = { backStack.add(SettingsRoute) },
                    onRanking = { backStack.add(RankingRoute) },
                    onToggleSound = { vm.updateSettings { it.copy(soundOn = !it.soundOn) } },
                )
            }
            entry<GameRoute> {
                CompositionLocalProvider(LocalDeckStyle provides settings.deckStyle) {
                    GameEntry(
                        vm = vm,
                        onMissing = { toMenu() },
                        onOpenMenu = { showInGameMenu = true },
                        onNewGame = { showNewGame = true },
                        onExitToMenu = { toMenu() },
                    )
                }
            }
            entry<RulesRoute> { RulesScreen(onBack = { popIfTop(backStack, RulesRoute) }) }
            entry<RankingRoute> {
                // Relê o arquivo a cada abertura: a última vitória já aparece.
                val ranking by produceState<Map<DrawMode, List<RankEntry>>?>(null) {
                    value = DrawMode.entries.associateWith { rankingStore.load(it) }
                }
                RankingScreen(ranking, settings.defaultDrawMode, onBack = { popIfTop(backStack, RankingRoute) })
            }
            entry<SettingsRoute> {
                SettingsScreen(settings, onChange = vm::updateSettings, onBack = { popIfTop(backStack, SettingsRoute) })
            }
        },
    )

    if (showInGameMenu) {
        InGameMenu(
            onContinue = { showInGameMenu = false },
            onNewGame = {
                showInGameMenu = false
                showNewGame = true
            },
            onRestart = {
                showInGameMenu = false
                vm.restart()
            },
            onSettings = {
                showInGameMenu = false
                backStack.add(SettingsRoute)
            },
            onRules = {
                showInGameMenu = false
                backStack.add(RulesRoute)
            },
            onExit = {
                showInGameMenu = false
                toMenu()
            },
        )
    }

    if (showNewGame) {
        val game = ui.game
        NewGameDialog(
            defaultMode = settings.defaultDrawMode,
            gameInProgress = ui.hasSavedGame && game != null && !ui.won && game.moves.isNotEmpty(),
            onPlay = { number, mode ->
                showNewGame = false
                vm.newGame(number, mode)
                openGame()
            },
            onDismiss = { showNewGame = false },
        )
    }

    // Por cima de tudo: só aparece na primeira abertura do app.
    GiftIntro(remember(context) { GiftStore(context.settingsDataStore) })
}

@Composable
private fun InGameMenu(
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onRules: () -> Unit,
    onExit: () -> Unit,
) {
    TableDialog(onDismiss = onContinue, title = null, width = 500.dp) {
        GoldPill(
            stringResource(R.string.continue_game),
            onClick = onContinue,
            icon = TableIcons.Play,
            modifier = Modifier.fillMaxWidth().testTag("ingame-continue"),
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LinePill(stringResource(R.string.new_game), onNewGame, Modifier.weight(1f).testTag("ingame-new"))
            LinePill(stringResource(R.string.restart_game), onRestart, Modifier.weight(1f).testTag("ingame-restart"))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LinePill(stringResource(R.string.options), onSettings, Modifier.weight(1f).testTag("ingame-options"))
            LinePill(stringResource(R.string.how_to_play), onRules, Modifier.weight(1f).testTag("ingame-rules"))
        }
        Spacer(Modifier.height(8.dp))
        TextAction(stringResource(R.string.exit_to_menu), onExit, Modifier.align(Alignment.CenterHorizontally).testTag("ingame-exit"))
    }
}
