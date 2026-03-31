package com.example.minesweeper.presentation.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    state: HistoryState,
    onBackClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBackClicked) {
                Text(text = "Back")
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Match History",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn {
            items(state.records) { record ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val dateString = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            .format(Date(record.dateTimestamp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (record.isWin) "Victory" else "Defeat",
                                color = if (record.isWin) Color.Green else Color.Red,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(text = dateString)
                        }

                        Text(
                            text = "Difficulty: ${record.difficulty.name}",
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(
                            text = "Time: ${record.durationSeconds} seconds"
                        )
                    }
                }
            }
        }
    }
}