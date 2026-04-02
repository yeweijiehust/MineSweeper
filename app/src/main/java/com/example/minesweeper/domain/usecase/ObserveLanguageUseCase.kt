package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow

class ObserveLanguageUseCase(
    private val repository: UserRepository
) {
    operator fun invoke(): Flow<AppLanguage> {
        return repository.language
    }
}