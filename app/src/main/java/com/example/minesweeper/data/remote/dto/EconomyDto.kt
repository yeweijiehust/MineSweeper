package com.example.minesweeper.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class EconomyDto(
    val coins: Int,
    val lastCheckIn: Long,
    val streak: Int
)