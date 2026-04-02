package com.example.minesweeper.presentation.history

import androidx.compose.foundation.layout.*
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
import com.example.minesweeper.presentation.theme.LocalAppStrings
import com.example.minesweeper.presentation.theme.getModeName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(state: HistoryState, onBackClicked: () -> Unit) {
    val strings = LocalAppStrings.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBackClicked) { Text(text = strings.back) }
            Spacer(modifier = Modifier.weight(1f))
            Text(text = strings.matchHistory, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn {
            items(state.records) { record ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val dateString = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(record.dateTimestamp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (record.isWin) strings.victory else strings.defeat,
                                color = if (record.isWin) Color.Green else Color.Red,
                                fontWeight = FontWeight.Bold, fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(text = dateString)
                        }
                        Text(text = "${strings.difficulty}: ${strings.getModeName(record.difficulty)}", modifier = Modifier.padding(top = 8.dp))
                        Text(text = "${strings.time}: ${record.durationSeconds} ${strings.seconds}")
                    }
                }
            }
        }
    }
}