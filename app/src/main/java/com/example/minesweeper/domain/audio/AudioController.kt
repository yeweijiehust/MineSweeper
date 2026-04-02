package com.example.minesweeper.domain.audio

import kotlinx.coroutines.flow.Flow

interface AudioController {
    val isBgmEnabled: Flow<Boolean>
    val isSfxEnabled: Flow<Boolean>
    suspend fun toggleBgm()
    suspend fun toggleSfx()
    fun playClick()
    fun playFlag()
    fun playExplosion()
    fun playWin()
    fun playBgm()
    fun pauseBgm()
    fun release()
}