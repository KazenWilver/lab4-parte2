package com.example.lab4_parte2.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Lê e grava as definições do utilizador no DataStore (pares chave-valor). */
class SettingsRepository(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    val isDarkTheme: Flow<Boolean> = dataStore.data.map { settings ->
        settings[DARK_THEME_KEY] ?: false
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { settings -> settings[DARK_THEME_KEY] = enabled }
    }

    private companion object {
        val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
    }
}
