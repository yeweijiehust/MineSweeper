package com.example.minesweeper.di

import com.example.minesweeper.data.local.dao.GameRecordDao
import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.data.repository.GameRepositoryImpl
import com.example.minesweeper.data.repository.LeaderboardRepositoryImpl
import com.example.minesweeper.data.repository.UserRepositoryImpl
import com.example.minesweeper.domain.repository.GameRepository
import com.example.minesweeper.domain.repository.LeaderboardRepository
import com.example.minesweeper.domain.repository.UserRepository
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

    @Provides
    @Singleton
    fun provideLeaderboardRepository(api: MinesweeperApi): LeaderboardRepository {
        return LeaderboardRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideUserRepository(api: MinesweeperApi, prefs: UserPreferences): UserRepository {
        return UserRepositoryImpl(api, prefs)
    }
}