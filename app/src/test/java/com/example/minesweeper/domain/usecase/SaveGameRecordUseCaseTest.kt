package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameRecord
import com.example.minesweeper.domain.repository.GameRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SaveGameRecordUseCaseTest {

    @Test
    fun `invoke calls save on repository`() = runTest {
        val repository = mockk<GameRepository>(relaxed = true)
        val useCase = SaveGameRecordUseCase(repository)
        val record = GameRecord(
            dateTimestamp = 1600000000L,
            durationSeconds = 60,
            isWin = true,
            difficulty = GameMode.INTERMEDIATE
        )

        useCase(record)

        coVerify { repository.saveGameRecord(record) }
    }
}