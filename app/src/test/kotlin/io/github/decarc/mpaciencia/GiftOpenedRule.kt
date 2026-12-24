package io.github.decarc.mpaciencia

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.decarc.mpaciencia.data.GiftStore
import io.github.decarc.mpaciencia.data.settingsDataStore
import kotlinx.coroutines.runBlocking
import org.junit.rules.ExternalResource

/** Deixa o presente já aberto antes de a tela subir, como em toda abertura depois da primeira. */
class GiftOpenedRule : ExternalResource() {
    override fun before() = runBlocking {
        GiftStore(ApplicationProvider.getApplicationContext<Context>().settingsDataStore).markOpened()
    }
}
