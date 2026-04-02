package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.domain.repository.UserRepository

class ChangeLanguageUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(language: AppLanguage) {
        repository.setLanguage(language)
    }
}