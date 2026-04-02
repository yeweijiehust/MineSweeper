package com.example.minesweeper.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferences(
    private val dataStore: DataStore<Preferences>
) {
    val userData: Flow<Pair<String, String>?> = dataStore.data.map { preferences ->
        val username = preferences[USERNAME_KEY]
        val token = preferences[TOKEN_KEY]
        if (username != null && token != null) {
            Pair(username, token)
        } else {
            null
        }
    }

    val languageFlow: Flow<String> = dataStore.data.map { preferences ->
        preferences[LANGUAGE_KEY] ?: "ENGLISH"
    }

    suspend fun saveUser(username: String, token: String) {
        dataStore.edit { preferences ->
            preferences[USERNAME_KEY] = username
            preferences[TOKEN_KEY] = token
        }
    }

    suspend fun clearUser() {
        dataStore.edit { preferences ->
            preferences.remove(USERNAME_KEY)
            preferences.remove(TOKEN_KEY)
        }
    }

    suspend fun setLanguage(languageName: String) {
        dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = languageName
        }
    }

    companion object {
        val USERNAME_KEY = stringPreferencesKey("username")
        val TOKEN_KEY = stringPreferencesKey("token")
        val LANGUAGE_KEY = stringPreferencesKey("language")
    }
}