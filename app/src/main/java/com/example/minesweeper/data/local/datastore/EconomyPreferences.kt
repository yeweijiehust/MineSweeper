package com.example.minesweeper.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class EconomyPreferences(
    private val dataStore: DataStore<Preferences>
) {
    val coinsFlow: Flow<Int> = dataStore.data.map { preferences ->
        preferences[COINS_KEY] ?: 0
    }

    suspend fun setCoins(amount: Int) {
        dataStore.edit { preferences ->
            preferences[COINS_KEY] = amount
        }
    }

    suspend fun addCoins(amount: Int) {
        dataStore.edit { preferences ->
            val currentCoins = preferences[COINS_KEY] ?: 0
            preferences[COINS_KEY] = currentCoins + amount
        }
    }

    suspend fun removeCoins(amount: Int) {
        dataStore.edit { preferences ->
            val currentCoins = preferences[COINS_KEY] ?: 0
            preferences[COINS_KEY] = (currentCoins - amount).coerceAtLeast(0)
        }
    }

    suspend fun getCoins(): Int {
        return coinsFlow.first()
    }

    suspend fun saveCheckIn(timestamp: Long, streak: Int) {
        dataStore.edit { preferences ->
            preferences[LAST_CHECK_IN_KEY] = timestamp
            preferences[STREAK_KEY] = streak
        }
    }

    suspend fun getLastCheckInTimestamp(): Long {
        return dataStore.data.map { preferences ->
            preferences[LAST_CHECK_IN_KEY] ?: 0L
        }.first()
    }

    suspend fun getCheckInStreak(): Int {
        return dataStore.data.map { preferences ->
            preferences[STREAK_KEY] ?: 0
        }.first()
    }

    companion object {
        val COINS_KEY = intPreferencesKey("coins")
        val LAST_CHECK_IN_KEY = longPreferencesKey("last_check_in")
        val STREAK_KEY = intPreferencesKey("streak")
    }
}