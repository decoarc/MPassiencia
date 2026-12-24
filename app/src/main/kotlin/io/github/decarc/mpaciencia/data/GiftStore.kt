package io.github.decarc.mpaciencia.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first

/** Lembra se o presente da primeira abertura do app já foi aberto. */
class GiftStore(private val dataStore: DataStore<Preferences>) {
    private val opened = booleanPreferencesKey("gift_opened")

    suspend fun isOpened(): Boolean = dataStore.data.first()[opened] ?: false

    suspend fun markOpened() {
        dataStore.edit { it[opened] = true }
    }
}
