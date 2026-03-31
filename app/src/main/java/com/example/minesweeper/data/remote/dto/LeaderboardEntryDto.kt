package com.example.minesweeper.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LeaderboardEntryDto(
    val username: String,
    val durationSeconds: Int,
    val dateTimestamp: Long
)