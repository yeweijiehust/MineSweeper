package com.example.minesweeper.data.remote.api

import com.example.minesweeper.data.remote.dto.AuthRequestDto
import com.example.minesweeper.data.remote.dto.AuthResponseDto
import com.example.minesweeper.data.remote.dto.EconomyDto
import com.example.minesweeper.data.remote.dto.LeaderboardEntryDto
import com.example.minesweeper.data.remote.dto.SubmitScoreRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface MinesweeperApi {
    @GET("leaderboard")
    suspend fun getLeaderboard(
        @Query("difficulty") difficulty: String
    ): List<LeaderboardEntryDto>

    @POST("leaderboard")
    suspend fun submitScore(
        @Header("Authorization") token: String,
        @Body request: SubmitScoreRequestDto
    )

    @POST("login")
    suspend fun login(
        @Body request: AuthRequestDto
    ): AuthResponseDto

    @POST("register")
    suspend fun register(
        @Body request: AuthRequestDto
    ): AuthResponseDto

    @GET("economy")
    suspend fun getEconomy(
        @Header("Authorization") token: String
    ): EconomyDto

    @POST("economy")
    suspend fun updateEconomy(
        @Header("Authorization") token: String,
        @Body economy: EconomyDto
    )

    @GET("inventory")
    suspend fun getInventory(
        @Header("Authorization") token: String
    ): Map<String, Int>

    @POST("inventory")
    suspend fun updateInventory(
        @Header("Authorization") token: String,
        @Body inventory: Map<String, Int>
    )
}