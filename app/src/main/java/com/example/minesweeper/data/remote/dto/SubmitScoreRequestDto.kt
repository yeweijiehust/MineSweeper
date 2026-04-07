package com.example.minesweeper.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SubmitScoreRequestDto(
    val difficulty: String,
    val durationSeconds: Int,
    val dateTimestamp: Long
)