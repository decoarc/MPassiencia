package io.github.decarc.mpaciencia.ui.gift

import android.animation.ValueAnimator
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.decarc.mpaciencia.data.GiftStore
import io.github.decarc.mpaciencia.ui.menu.MenuScreen
import io.github.decarc.mpaciencia.ui.theme.MPacienciaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter
import java.io.File
import java.nio.file.Files
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w869dp-h411dp-land-xxhdpi")
class GiftIntroTest {
    @get:Rule
    val rule = createComposeRule()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val file = File(Files.createTempDirectory("gift").toFile(), "settings.preferences_pb")
    private val store = GiftStore(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))

    @After
    fun close() {
        scope.cancel()
        durationScale(1f)
    }

    /** O mesmo que o Android faz quando a pessoa desliga as animações do aparelho. */
    private fun durationScale(scale: Float) {
        ReflectionHelpers.callStaticMethod<Unit>(
            ValueAnimator::class.java,
            "setDurationScale",
            ClassParameter.from(Float::class.javaPrimitiveType, scale),
        )
    }

    private fun giftCount() = rule.onAllNodesWithTag("gift").fetchSemanticsNodes().size
    /** Só com a gravação já terminada: o DataStore grava usando a thread principal, que aqui fica bloqueada. */
    private fun opened() = runBlocking { withTimeout(5_000) { store.isOpened() } }

    @Composable
    private fun Menu() = MenuScreen(false, soundOn = true, onContinue = {}, onNewGame = {}, onRules = {}, onSettings = {}, onToggleSound = {})

    private fun showIntro() {
        rule.mainClock.autoAdvance = false
        rule.setContent { MPacienciaTheme { GiftIntro(store) } }
    }

    private fun advanceUntil(condition: () -> Boolean) = rule.waitUntil(10_000) {
        rule.mainClock.advanceTimeByFrame()
        condition()
    }

    @Test
    fun `first opening shows the gift, opens it and remembers`() {
        showIntro()
        advanceUntil { giftCount() == 1 }
        rule.mainClock.advanceTimeBy(1_500)
        assertTrue(giftCount() == 1)
        assertFalse(opened(), "só conta como aberto no fim")
        rule.mainClock.advanceTimeBy(4_000)
        advanceUntil { giftCount() == 0 }
        assertTrue(opened())
    }

    @Test
    fun `a tap skips the gift`() {
        showIntro()
        advanceUntil { giftCount() == 1 }
        rule.mainClock.advanceTimeBy(600)
        rule.onNodeWithTag("gift").performClick()
        rule.mainClock.advanceTimeBy(400)
        advanceUntil { giftCount() == 0 }
        assertTrue(opened())
    }

    @Test
    fun `later openings go straight to the app`() {
        runBlocking { store.markOpened() }
        showIntro()
        repeat(20) {
            rule.mainClock.advanceTimeByFrame()
            Thread.sleep(10)
            assertTrue(giftCount() == 0)
        }
    }

    @Test
    fun `with system animations off there is no gift`() {
        durationScale(0f)
        assertFalse(ValueAnimator.areAnimatorsEnabled())
        showIntro()
        rule.waitUntil(10_000) {
            rule.mainClock.advanceTimeByFrame()
            assertTrue(giftCount() == 0)
            file.exists()
        }
        rule.mainClock.advanceTimeBy(100)
        assertTrue(giftCount() == 0)
    }

    private fun frame(millis: Float, name: String) {
        rule.setContent {
            MPacienciaTheme {
                Box {
                    Menu()
                    GiftFrame { millis }
                }
            }
        }
        rule.onRoot().captureRoboImage("src/test/snapshots/$name.png")
    }

    @Test fun giftWrapped() = frame(300f, "gift_wrapped")

    @Test fun giftUntying() = frame(1500f, "gift_untying")

    @Test fun giftReleased() = frame(2350f, "gift_released")

    @Test fun giftPaperOpening() = frame(3300f, "gift_paper")

    /** No Android 9 e anteriores a malha é pintada por software. */
    @Test
    @Config(sdk = [28])
    fun giftOnOldAndroid() = frame(300f, "gift_wrapped_api28")
}
