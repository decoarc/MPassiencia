package io.github.decarc.mpaciencia.data

import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.ranking.Leaderboard
import io.github.decarc.mpaciencia.core.ranking.Placement
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

interface RankingStore {
    suspend fun load(mode: DrawMode): List<RankEntry>

    /** Encaixa [entry] no ranking de [mode] e grava. Falha de disco não lança: devolve o Placement mesmo assim. */
    suspend fun record(mode: DrawMode, entry: RankEntry): Placement
}

/** Guarda os dois rankings em `ranking.json` (escrita atômica, como o [FileGameStore]). */
class FileRankingStore(private val dir: File) : RankingStore {
    @Serializable
    private data class RankingFile(
        val version: Int = 1,
        val one: List<RankEntry> = emptyList(),
        val three: List<RankEntry> = emptyList(),
    ) {
        fun of(mode: DrawMode) = if (mode == DrawMode.ONE) one else three
        fun with(mode: DrawMode, list: List<RankEntry>) = if (mode == DrawMode.ONE) copy(one = list) else copy(three = list)
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val file get() = File(dir, "ranking.json")
    private val tmp get() = File(dir, "ranking.json.tmp")
    private val lock = Mutex()

    override suspend fun load(mode: DrawMode): List<RankEntry> = withContext(Dispatchers.IO) { read().of(mode) }

    override suspend fun record(mode: DrawMode, entry: RankEntry): Placement = lock.withLock {
        withContext(Dispatchers.IO) {
            val current = read()
            val placement = Leaderboard.insert(current.of(mode), entry)
            runCatching { write(current.with(mode, placement.entries)) }
            placement
        }
    }

    private fun read(): RankingFile =
        runCatching { json.decodeFromString(RankingFile.serializer(), file.readText()) }.getOrDefault(RankingFile())

    private fun write(ranking: RankingFile) {
        dir.mkdirs()
        tmp.writeText(json.encodeToString(RankingFile.serializer(), ranking))
        if (!tmp.renameTo(file)) {
            file.delete()
            tmp.renameTo(file)
        }
    }
}
