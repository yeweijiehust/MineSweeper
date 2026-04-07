package com.example.minesweeper.di

import com.example.minesweeper.data.local.dao.GameRecordDao
import com.example.minesweeper.data.local.datastore.EconomyPreferences
import com.example.minesweeper.data.local.datastore.InventoryPreferences
import com.example.minesweeper.data.local.datastore.UserPreferences
import com.example.minesweeper.data.remote.api.MinesweeperApi
import com.example.minesweeper.data.repository.EconomyRepositoryImpl
import com.example.minesweeper.data.repository.GameRepositoryImpl
import com.example.minesweeper.data.repository.InventoryRepositoryImpl
import com.example.minesweeper.data.repository.LeaderboardRepositoryImpl
import com.example.minesweeper.data.repository.UserRepositoryImpl
import com.example.minesweeper.domain.repository.EconomyRepository
import com.example.minesweeper.domain.repository.GameRepository
import com.example.minesweeper.domain.repository.InventoryRepository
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
    fun provideLeaderboardRepository(api: MinesweeperApi, userPrefs: UserPreferences): LeaderboardRepository {
        return LeaderboardRepositoryImpl(api, userPrefs)
    }

    @Provides
    @Singleton
    fun provideUserRepository(api: MinesweeperApi, prefs: UserPreferences): UserRepository {
        return UserRepositoryImpl(api, prefs)
    }

    @Provides
    @Singleton
    fun provideEconomyRepository(
        prefs: EconomyPreferences,
        userPrefs: UserPreferences,
        api: MinesweeperApi
    ): EconomyRepository {
        return EconomyRepositoryImpl(prefs, userPrefs, api)
    }

    @Provides
    @Singleton
    fun provideInventoryRepository(
        prefs: InventoryPreferences,
        userPrefs: UserPreferences,
        api: MinesweeperApi
    ): InventoryRepository {
        return InventoryRepositoryImpl(prefs, userPrefs, api)
    }
}