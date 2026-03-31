package com.example.minesweeper.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_records")
data class GameRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateTimestamp: Long,
    val durationSeconds: Int,
    val isWin: Boolean,
    val difficulty: String
)