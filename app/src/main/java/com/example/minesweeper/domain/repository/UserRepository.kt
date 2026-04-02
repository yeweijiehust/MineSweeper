package com.example.minesweeper.domain.repository

import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    val currentUser: Flow<User?>
    val language: Flow<AppLanguage>
    suspend fun login(username: String, password: String)
    suspend fun register(username: String, password: String)
    suspend fun logout()
    suspend fun setLanguage(language: AppLanguage)
}