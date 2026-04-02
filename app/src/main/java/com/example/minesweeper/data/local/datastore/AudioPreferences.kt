package com.example.minesweeper.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AudioPreferences(
    private val dataStore: DataStore<Preferences>
) {
    val isBgmEnabled: Flow<Boolean> = dataStore.data.map { it[BGM_KEY] ?: true }
    val isSfxEnabled: Flow<Boolean> = dataStore.data.map { it[SFX_KEY] ?: true }

    suspend fun toggleBgm() {
        dataStore.edit { it[BGM_KEY] = !(it[BGM_KEY] ?: true) }
    }

    suspend fun toggleSfx() {
        dataStore.edit { it[SFX_KEY] = !(it[SFX_KEY] ?: true) }
    }

    companion object {
        val BGM_KEY = booleanPreferencesKey("bgm_enabled")
        val SFX_KEY = booleanPreferencesKey("sfx_enabled")
    }
}