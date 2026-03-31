package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.User
import com.example.minesweeper.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow

class ObserveCurrentUserUseCase(
    private val repository: UserRepository
) {
    operator fun invoke(): Flow<User?> {
        return repository.currentUser
    }
}