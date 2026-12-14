package io.github.decarc.mpaciencia.ui.game

import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.ranking.Leaderboard
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import io.github.decarc.mpaciencia.data.GameStore
import io.github.decarc.mpaciencia.data.RankingStore
import io.github.decarc.mpaciencia.data.SavedGame
import io.github.decarc.mpaciencia.data.Settings
import io.github.decarc.mpaciencia.data.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow

class FakeGameStore(var saved: SavedGame? = null) : GameStore {
    var saves = 0
    override suspend fun load() = saved
    override suspend fun save(saved: SavedGame) {
        this.saved = saved
        saves++
    }
    override suspend fun clear() {
        saved = null
    }
}

class FakeSettingsStore(initial: Settings = Settings()) : SettingsStore {
    override val settings = MutableStateFlow(initial)
    override suspend fun update(transform: (Settings) -> Settings) {
        settings.value = transform(settings.value)
    }
}

class FakeClock(var now: Long = 1_000_000L) : () -> Long {
    override fun invoke() = now
    fun advance(ms: Long) {
        now += ms
    }
}

class FakeRankingStore : RankingStore {
    val lists = mutableMapOf<DrawMode, List<RankEntry>>()
    override suspend fun load(mode: DrawMode) = lists[mode].orEmpty()
    override suspend fun record(
        mode: DrawMode,
        entry: RankEntry,
    ) = Leaderboard.insert(load(mode), entry).also { lists[mode] = it.entries }
}
