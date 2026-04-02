package com.example.minesweeper.di

import android.content.Context
import com.example.minesweeper.data.audio.AudioControllerImpl
import com.example.minesweeper.data.local.datastore.AudioPreferences
import com.example.minesweeper.domain.audio.AudioController
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AudioModule {

    @Provides
    @Singleton
    fun provideAudioController(
        @ApplicationContext context: Context,
        audioPreferences: AudioPreferences
    ): AudioController {
        return AudioControllerImpl(context, audioPreferences)
    }
}