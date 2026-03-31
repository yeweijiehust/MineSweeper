package com.example.minesweeper.di

import com.example.minesweeper.data.local.dao.GameRecordDao
import com.example.minesweeper.data.repository.GameRepositoryImpl
import com.example.minesweeper.domain.repository.GameRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideGameRepository(dao: GameRecordDao): GameRepository {
        return GameRepositoryImpl(dao)
    }
}