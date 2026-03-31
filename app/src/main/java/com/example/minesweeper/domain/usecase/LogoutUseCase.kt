package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.repository.UserRepository

class LogoutUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke() {
        repository.logout()
    }
}