package com.example.minesweeper.presentation.leaderboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.presentation.theme.LocalAppStrings
import com.example.minesweeper.presentation.theme.getModeName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LeaderboardScreen(
    state: LeaderboardState,
    onFetchLeaderboard: (GameMode) -> Unit,
    onBackClicked: () -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedMode by remember { mutableStateOf(GameMode.BEGINNER) }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(selectedMode) {
        onFetchLeaderboard(selectedMode)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBackClicked) {
                Text(text = strings.back)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(text = strings.globalLeaderboards, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "${strings.difficulty}:", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Box {
                Button(onClick = { isDropdownExpanded = true }) {
                    Text(text = strings.getModeName(selectedMode))
                }
                DropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false }
                ) {
                    GameMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(text = strings.getModeName(mode)) },
                            onClick = {
                                selectedMode = mode
                                isDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (state.isLoading) {
                CircularProgressIndicator()
            } else if (state.error != null) {
                Text(text = "${strings.error}: ${state.error}", color = Color.Red)
            } else if (state.entries.isEmpty()) {
                Text(text = strings.noRecords)
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(state.entries) { index, entry ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    modifier = Modifier.padding(end = 16.dp)
                                )
                                Column {
                                    Text(text = entry.username, fontWeight = FontWeight.Bold)
                                    val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(entry.dateTimestamp))
                                    Text(text = dateString, fontSize = 12.sp, color = Color.Gray)
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Text(text = "${entry.durationSeconds}s", fontWeight = FontWeight.Bold, color = Color.Blue)
                            }
                        }
                    }
                }
            }
        }
    }
}