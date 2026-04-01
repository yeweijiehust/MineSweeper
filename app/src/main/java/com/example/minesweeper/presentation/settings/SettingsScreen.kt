package com.example.minesweeper.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minesweeper.domain.model.User
import kotlinx.coroutines.flow.Flow

@Composable
fun SettingsScreen(
    currentUser: User?,
    uiEvent: Flow<SettingsUiEvent>,
    onBackClicked: () -> Unit,
    onLoginClicked: () -> Unit,
    onLogoutClicked: () -> Unit,
    onHistoryClicked: () -> Unit,
    onLeaderboardClicked: () -> Unit,
    onCheckInClicked: () -> Unit,
    onStoreClicked: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(true) {
        uiEvent.collect { event ->
            when (event) {
                is SettingsUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = event.message
                    )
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onBackClicked) {
                    Text(text = "Back")
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Menu & Settings",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (currentUser != null) {
                Text(
                    text = "Logged in as: ${currentUser.username}",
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
                    Text(text = "Logout", color = Color.White)
                }
            } else {
                Text(
                    text = "You are playing as a Guest",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Button(
                    onClick = onLoginClicked,
                    modifier = Modifier.fillMaxWidth(0.7f)
                ) {
                    Text(text = "Login / Register")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onCheckInClicked,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text(text = "Daily Check-In", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onStoreClicked,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text(text = "Item Store", color = Color.Black)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onHistoryClicked,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text(text = "Local Match History")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onLeaderboardClicked,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text(text = "Global Leaderboards")
            }
        }
    }
}