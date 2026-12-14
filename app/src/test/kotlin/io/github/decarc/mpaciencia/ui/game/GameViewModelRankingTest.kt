package io.github.decarc.mpaciencia.ui.game

import io.github.decarc.mpaciencia.core.assist.AutoComplete
import io.github.decarc.mpaciencia.core.engine.GameCodec
import io.github.decarc.mpaciencia.core.model.DrawMode
import io.github.decarc.mpaciencia.core.model.Move
import io.github.decarc.mpaciencia.core.ranking.FinalScore
import io.github.decarc.mpaciencia.data.AnimationSpeed
import io.github.decarc.mpaciencia.data.SavedGame
import io.github.decarc.mpaciencia.data.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelRankingTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = FakeClock()
    private val ranking = FakeRankingStore()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    /** Jogo 1 jogado até só faltar levar as cartas para as fundações. */
    private fun nearWin(restarted: Boolean = false): SavedGame {
        val json = javaClass.classLoader!!.getResource("near_win.json")!!.readText()
        val game = GameCodec.decode(json)!!
        check(AutoComplete.canFinish(game.state))
        return SavedGame(game, 600_000, restarted)
    }

    private fun TestScope.vm(store: FakeGameStore) =
        GameViewModel(store, FakeSettingsStore(), clock, rankingStore = ranking, now = { 42L }).also { advanceUntilIdle() }

    private fun TestScope.winFrom(saved: SavedGame): GameViewModel {
        val vm = vm(FakeGameStore(saved))
        vm.continueSaved()
        advanceUntilIdle()
        vm.finish()
        advanceUntilIdle()
        assertTrue(vm.state.value.won)
        return vm
    }

    @Test
    fun `win records the final score in the ranking`() = runTest(dispatcher) {
        val vm = winFrom(nearWin())
        val game = vm.state.value.game!!
        val mode = game.drawMode
        val expected = FinalScore.of(game.state.score, game.moveCount, 600_000, mode)
        val result = vm.state.value.winResult!!
        assertEquals(expected, result.finalScore)
        assertEquals(1, result.placement!!.position)
        val saved = ranking.lists[mode]!!.single()
        assertEquals(expected, saved.finalScore)
        assertEquals(42L, saved.wonAtEpochMs)
        assertEquals(game.gameNumber, saved.gameNumber)
    }

    @Test
    fun `finishing animation does not count toward the time`() = runTest(dispatcher) {
        for (speed in listOf(AnimationSpeed.NORMAL, AnimationSpeed.OFF)) {
            val store = FakeGameStore(nearWin())
            val vm = GameViewModel(
                store, FakeSettingsStore(Settings(animationSpeed = speed)), { testScheduler.currentTime },
                rankingStore = FakeRankingStore(), now = { 42L },
            )
            advanceUntilIdle()
            vm.resume()
            vm.continueSaved()
            advanceUntilIdle()
            vm.finish()
            advanceUntilIdle()
            assertTrue(vm.state.value.won)
            assertEquals(600_000, vm.state.value.elapsedMs, "speed $speed")
        }
    }

    @Test
    fun `restarted game wins without entering the ranking`() = runTest(dispatcher) {
        val vm = winFrom(nearWin(restarted = true))
        val result = vm.state.value.winResult!!
        assertNull(result.placement)
        assertTrue(result.finalScore > 0)
        assertTrue(ranking.lists.values.all { it.isEmpty() })
    }

    @Test
    fun `restart before any move does not mark the game`() = runTest(dispatcher) {
        val vm = vm(FakeGameStore())
        vm.newGame(5, DrawMode.ONE)
        vm.restart()
        assertFalse(vm.state.value.restarted)
    }

    @Test
    fun `restarted mark survives closing the app`() = runTest(dispatcher) {
        val store = FakeGameStore()
        val vm = vm(store)
        vm.newGame(5, DrawMode.ONE)
        vm.tapStock()
        vm.restart()
        assertTrue(vm.state.value.restarted)
        advanceUntilIdle()
        assertTrue(store.saved!!.restarted)
        val reopened = vm(store)
        reopened.continueSaved()
        advanceUntilIdle()
        assertTrue(reopened.state.value.restarted)
    }

    @Test
    fun `restart after an undo also marks the game`() = runTest(dispatcher) {
        val vm = vm(FakeGameStore())
        vm.newGame(5, DrawMode.ONE)
        vm.play(Move.Draw)
        vm.undo()
        vm.restart()
        assertTrue(vm.state.value.restarted)
    }

    @Test
    fun `new game clears the restarted mark`() = runTest(dispatcher) {
        val vm = vm(FakeGameStore())
        vm.newGame(5, DrawMode.ONE)
        vm.tapStock()
        vm.restart()
        vm.newGame(6, DrawMode.ONE)
        assertFalse(vm.state.value.restarted)
    }
}
