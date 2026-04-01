package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.repository.UserRepository

class RegisterUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(username: String, password: String) {
        repository.register(username, password)
    }
}