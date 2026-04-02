package com.example.minesweeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.minesweeper.domain.audio.AudioController
import com.example.minesweeper.presentation.navigation.NavGraph
import com.example.minesweeper.presentation.theme.LocalAppStrings
import com.example.minesweeper.presentation.theme.getStrings
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var audioController: AudioController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val appLanguage by mainViewModel.language.collectAsState()
            val appStrings = getStrings(appLanguage)

            CompositionLocalProvider(LocalAppStrings provides appStrings) {
                NavGraph()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        audioController.playBgm()
    }

    override fun onPause() {
        super.onPause()
        audioController.pauseBgm()
    }

    override fun onDestroy() {
        super.onDestroy()
        audioController.release()
    }
}