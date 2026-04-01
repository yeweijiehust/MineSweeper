package com.example.minesweeper.data.remote.api

import com.example.minesweeper.data.remote.dto.AuthRequestDto
import com.example.minesweeper.data.remote.dto.AuthResponseDto
import com.example.minesweeper.data.remote.dto.LeaderboardEntryDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface MinesweeperApi {
    @GET("leaderboard")
    suspend fun getLeaderboard(
        @Query("difficulty") difficulty: String
    ): List<LeaderboardEntryDto>

    @POST("login")
    suspend fun login(
        @Body request: AuthRequestDto
    ): AuthResponseDto

    @POST("register")
    suspend fun register(
        @Body request: AuthRequestDto
    ): AuthResponseDto
}