package com.example.minesweeper.di

import com.example.minesweeper.domain.repository.GameRepository
import com.example.minesweeper.domain.repository.LeaderboardRepository
import com.example.minesweeper.domain.usecase.CheckGameStatusUseCase
import com.example.minesweeper.domain.usecase.GenerateBoardUseCase
import com.example.minesweeper.domain.usecase.GetGameRecordsUseCase
import com.example.minesweeper.domain.usecase.GetLeaderboardUseCase
import com.example.minesweeper.domain.usecase.RevealCellUseCase
import com.example.minesweeper.domain.usecase.SaveGameRecordUseCase
import com.example.minesweeper.domain.usecase.ToggleFlagUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
object DomainModule {

    @Provides
    @ViewModelScoped
    fun provideGenerateBoardUseCase(): GenerateBoardUseCase = GenerateBoardUseCase()

    @Provides
    @ViewModelScoped
    fun provideRevealCellUseCase(): RevealCellUseCase = RevealCellUseCase()

    @Provides
    @ViewModelScoped
    fun provideToggleFlagUseCase(): ToggleFlagUseCase = ToggleFlagUseCase()

    @Provides
    @ViewModelScoped
    fun provideCheckGameStatusUseCase(): CheckGameStatusUseCase = CheckGameStatusUseCase()

    @Provides
    @ViewModelScoped
    fun provideSaveGameRecordUseCase(repository: GameRepository): SaveGameRecordUseCase = SaveGameRecordUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideGetGameRecordsUseCase(repository: GameRepository): GetGameRecordsUseCase = GetGameRecordsUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideGetLeaderboardUseCase(repository: LeaderboardRepository): GetLeaderboardUseCase = GetLeaderboardUseCase(repository)
}