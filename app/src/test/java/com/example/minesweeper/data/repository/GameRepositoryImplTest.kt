package com.example.minesweeper.data.repository

import com.example.minesweeper.data.local.dao.GameRecordDao
import com.example.minesweeper.data.local.entity.GameRecordEntity
import com.example.minesweeper.domain.model.GameMode
import com.example.minesweeper.domain.model.GameRecord
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GameRepositoryImplTest {

    private val dao = mockk<GameRecordDao>()

    @Test
    fun `getGameRecords maps entities to domain models`() = runTest {
        val entity = GameRecordEntity(
            id = 1,
            dateTimestamp = 1600000000L,
            durationSeconds = 45,
            isWin = true,
            difficulty = "BEGINNER"
        )
        every { dao.getAllRecords() } returns flowOf(listOf(entity))

        val repository = GameRepositoryImpl(dao)
        val records = repository.getGameRecords().first()

        assertEquals(1, records.size)
        assertEquals(1, records[0].id)
        assertEquals(1600000000L, records[0].dateTimestamp)
        assertEquals(45, records[0].durationSeconds)
        assertEquals(true, records[0].isWin)
        assertEquals(GameMode.BEGINNER, records[0].difficulty)
    }

    @Test
    fun `saveGameRecord maps domain model to entity and calls dao`() = runTest {
        val record = GameRecord(
            id = 0,
            dateTimestamp = 1700000000L,
            durationSeconds = 90,
            isWin = false,
            difficulty = GameMode.EXPERT
        )
        coEvery { dao.insertRecord(any()) } returns Unit

        val repository = GameRepositoryImpl(dao)
        repository.saveGameRecord(record)

        coVerify {
            dao.insertRecord(match {
                it.dateTimestamp == 1700000000L &&
                        it.durationSeconds == 90 &&
                        it.isWin == false &&
                        it.difficulty == "EXPERT"
            })
        }
    }
}