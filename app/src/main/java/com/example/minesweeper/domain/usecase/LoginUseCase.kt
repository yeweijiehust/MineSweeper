package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.repository.UserRepository

class LoginUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(username: String, password: String) {
        repository.login(username, password)
    }
}