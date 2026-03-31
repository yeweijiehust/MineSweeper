package com.example.minesweeper.domain.model

data class LeaderboardEntry(
    val username: String,
    val durationSeconds: Int,
    val dateTimestamp: Long
)