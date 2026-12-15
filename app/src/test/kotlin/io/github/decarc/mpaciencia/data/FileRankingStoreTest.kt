package io.github.decarc.mpaciencia.data

import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.ranking.RankEntry
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class FileRankingStoreTest {
    private val dir: File = Files.createTempDirectory("ranking").toFile()
    private val entry = RankEntry(finalScore = 50_000, points = 2000, moves = 321, elapsedMs = 880_000, gameNumber = 7, wonAtEpochMs = 1)

    @Test
    fun `record then load returns the entry, per mode`() = runTest {
        val store = FileRankingStore(dir)
        store.record(DrawMode.ONE, entry)
        assertEquals(listOf(entry), store.load(DrawMode.ONE))
        assertEquals(emptyList(), store.load(DrawMode.THREE))
    }

    @Test
    fun `ranking survives a new store instance`() = runTest {
        FileRankingStore(dir).record(DrawMode.THREE, entry)
        assertEquals(listOf(entry), FileRankingStore(dir).load(DrawMode.THREE))
    }

    @Test
    fun `missing or corrupt file loads empty`() = runTest {
        val store = FileRankingStore(dir)
        assertEquals(emptyList(), store.load(DrawMode.ONE))
        File(dir, "ranking.json").writeText("{lixo")
        assertEquals(emptyList(), store.load(DrawMode.ONE))
    }

    @Test
    fun `record on a read-only dir still returns the placement`() = runTest {
        val notADir = File(dir, "file").apply { writeText("x") }
        val placement = FileRankingStore(notADir).record(DrawMode.ONE, entry)
        assertEquals(1, placement.position)
    }
}
