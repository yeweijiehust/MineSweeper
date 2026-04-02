package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.data.remote.dto.AuthRequestDto
import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.domain.model.User
import com.example.minesweeper.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepositoryImpl(
    private val api: MinesweeperApi,
    private val preferences: UserPreferences
) : UserRepository {

    override val currentUser: Flow<User?> = preferences.userData.map { pair ->
        if (pair != null) User(pair.first, pair.second) else null
    }

    override val language: Flow<AppLanguage> = preferences.languageFlow.map { langName ->
        try {
            AppLanguage.valueOf(langName)
        } catch (e: Exception) {
            AppLanguage.ENGLISH
        }
    }

    override suspend fun login(username: String, password: String) {
        val response = api.login(AuthRequestDto(username, password))
        preferences.saveUser(username, response.token)
    }

    override suspend fun register(username: String, password: String) {
        val response = api.register(AuthRequestDto(username, password))
        preferences.saveUser(username, response.token)
    }

    override suspend fun logout() {
        preferences.clearUser()
    }

    override suspend fun setLanguage(language: AppLanguage) {
        preferences.setLanguage(language.name)
    }
}