package com.example.minesweeper.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.domain.model.User
import com.example.minesweeper.presentation.theme.LocalAppStrings
import kotlinx.coroutines.flow.Flow

@Composable
fun SettingsScreen(
    currentUser: User?,
    currentLanguage: AppLanguage,
    isBgmEnabled: Boolean,
    isSfxEnabled: Boolean,
    uiEvent: Flow<SettingsUiEvent>,
    onBackClicked: () -> Unit,
    onLoginClicked: () -> Unit,
    onLogoutClicked: () -> Unit,
    onHistoryClicked: () -> Unit,
    onLeaderboardClicked: () -> Unit,
    onCheckInClicked: () -> Unit,
    onStoreClicked: () -> Unit,
    onHelperClicked: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onToggleBgm: () -> Unit,
    onToggleSfx: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = LocalAppStrings.current
    val scrollState = rememberScrollState()
    var isLanguageDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(true) {
        uiEvent.collect { event ->
            when (event) {
                is SettingsUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(message = event.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onBackClicked) {
                    Text(text = strings.back)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = strings.menuAndSettings,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.audioSettings,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = strings.backgroundMusic, fontSize = 16.sp)
                        Switch(checked = isBgmEnabled, onCheckedChange = { onToggleBgm() })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = strings.soundEffects, fontSize = 16.sp)
                        Switch(checked = isSfxEnabled, onCheckedChange = { onToggleSfx() })
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "${strings.language}:", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Box {
                    Button(onClick = { isLanguageDropdownExpanded = true }) {
                        Text(text = currentLanguage.displayName)
                    }
                    DropdownMenu(
                        expanded = isLanguageDropdownExpanded,
                        onDismissRequest = { isLanguageDropdownExpanded = false }
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(text = lang.displayName) },
                                onClick = {
                                    onLanguageSelected(lang)
                                    isLanguageDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (currentUser != null) {
                Text(
                    text = "${strings.loggedInAs} ${currentUser.username}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Blue,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Button(
                    onClick = onLogoutClicked,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    modifier = Modifier.fillMaxWidth(0.7f)
                ) {
                    Text(text = strings.logout, color = Color.White)
                }
            } else {
                Text(
                    text = strings.playingAsGuest,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Button(
                    onClick = onLoginClicked,
                    modifier = Modifier.fillMaxWidth(0.7f)
                ) {
                    Text(text = strings.loginRegister)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onHelperClicked,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text(text = strings.helpAndInstructions, color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onCheckInClicked,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text(text = strings.dailyCheckIn, color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onStoreClicked,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text(text = strings.itemStore, color = Color.Black)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onHistoryClicked,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text(text = strings.matchHistory)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onLeaderboardClicked,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text(text = strings.globalLeaderboards)
            }
        }
    }
}