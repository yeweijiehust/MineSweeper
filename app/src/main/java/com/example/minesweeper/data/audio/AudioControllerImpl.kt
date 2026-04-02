package com.example.minesweeper.data.audio

import android.content.Context
import android.media.SoundPool
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import com.example.minesweeper.R
import com.example.minesweeper.data.local.datastore.AudioPreferences
import com.example.minesweeper.domain.audio.AudioController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class AudioControllerImpl(
    context: Context,
    private val audioPreferences: AudioPreferences
) : AudioController {

    override val isBgmEnabled: Flow<Boolean> = audioPreferences.isBgmEnabled
    override val isSfxEnabled: Flow<Boolean> = audioPreferences.isSfxEnabled

    private val scope = CoroutineScope(Dispatchers.Main)

    private val soundPool = SoundPool.Builder().setMaxStreams(5).build()
    private val clickId = soundPool.load(context, R.raw.click, 1)
    private val flagId = soundPool.load(context, R.raw.flag, 1)
    private val explosionId = soundPool.load(context, R.raw.explosion, 1)
    private val winId = soundPool.load(context, R.raw.win, 1)

    private var exoPlayer: ExoPlayer? = null

    init {
        exoPlayer = ExoPlayer.Builder(context).build().apply {
            val uri = RawResourceDataSource.buildRawResourceUri(R.raw.bgm)
            setMediaItem(MediaItem.fromUri(uri))
            repeatMode = Player.REPEAT_MODE_ALL
            prepare()
        }

        scope.launch {
            isBgmEnabled.collect { enabled ->
                if (enabled) exoPlayer?.play() else exoPlayer?.pause()
            }
        }
    }

    override suspend fun toggleBgm() {
        audioPreferences.toggleBgm()
    }

    override suspend fun toggleSfx() {
        audioPreferences.toggleSfx()
    }

    override fun playClick() = playSfx(clickId)
    override fun playFlag() = playSfx(flagId)
    override fun playExplosion() = playSfx(explosionId)
    override fun playWin() = playSfx(winId)

    private fun playSfx(soundId: Int) {
        scope.launch {
            if (isSfxEnabled.first()) {
                soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
            }
        }
    }

    override fun playBgm() {
        scope.launch {
            if (isBgmEnabled.first()) exoPlayer?.play()
        }
    }

    override fun pauseBgm() {
        exoPlayer?.pause()
    }

    override fun release() {
        soundPool.release()
        exoPlayer?.release()
        exoPlayer = null
    }
}