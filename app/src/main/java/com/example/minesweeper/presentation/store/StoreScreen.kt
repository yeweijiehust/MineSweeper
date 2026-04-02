package com.example.minesweeper.presentation.store

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minesweeper.domain.model.ItemType
import com.example.minesweeper.presentation.theme.LocalAppStrings
import kotlinx.coroutines.flow.Flow

@Composable
fun StoreScreen(
    state: StoreState,
    uiEvent: Flow<StoreUiEvent>,
    onPurchaseClicked: (ItemType) -> Unit,
    onBackClicked: () -> Unit
) {
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(true) {
        uiEvent.collect { event ->
            when (event) {
                is StoreUiEvent.ShowSnackbar -> snackbarHostState.showSnackbar(message = event.message)
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onBackClicked) { Text(text = strings.back) }
                Spacer(modifier = Modifier.weight(1f))
                Text(text = strings.store, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = strings.yourBalance, fontSize = 18.sp)
                    Text(text = "${state.coins} ${strings.coins}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37))
                }
            }

            Text(text = strings.powerUps, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

            LazyColumn {
                items(ItemType.entries) { item ->
                    val ownedCount = state.inventory[item] ?: 0
                    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(text = "${strings.cost}: ${item.cost} ${strings.coins}", color = Color.Gray, modifier = Modifier.padding(top = 4.dp, bottom = 4.dp))
                                Text(text = "${strings.owned}: $ownedCount", color = Color.Blue, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { onPurchaseClicked(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                enabled = state.coins >= item.cost
                            ) { Text(text = strings.buy, color = Color.White) }
                        }
                    }
                }
            }
        }
    }
}