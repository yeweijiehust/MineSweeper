package com.example.minesweeper.data.remote.api

import com.example.minesweeper.data.remote.dto.LeaderboardEntryDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MinesweeperApi {
    @GET("leaderboard")
    suspend fun getLeaderboard(
        @Query("mode") mode: String
    ): List<LeaderboardEntryDto>
}