package com.example.minesweeper.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.minesweeper.data.local.datastore.AudioPreferences
import com.example.minesweeper.data.local.datastore.EconomyPreferences
import com.example.minesweeper.data.local.datastore.InventoryPreferences
import com.example.minesweeper.data.local.datastore.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("user_prefs") }
        )
    }

    @Provides
    @Singleton
    fun provideUserPreferences(dataStore: DataStore<Preferences>): UserPreferences {
        return UserPreferences(dataStore)
    }

    @Provides
    @Singleton
    fun provideEconomyPreferences(dataStore: DataStore<Preferences>): EconomyPreferences {
        return EconomyPreferences(dataStore)
    }

    @Provides
    @Singleton
    fun provideInventoryPreferences(dataStore: DataStore<Preferences>): InventoryPreferences {
        return InventoryPreferences(dataStore)
    }

    @Provides
    @Singleton
    fun provideAudioPreferences(dataStore: DataStore<Preferences>): AudioPreferences {
        return AudioPreferences(dataStore)
    }
}