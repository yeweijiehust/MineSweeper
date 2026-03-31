package com.example.minesweeper.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.minesweeper.data.local.AppDatabase
import com.example.minesweeper.data.local.entity.GameRecordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameRecordDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: GameRecordDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.gameRecordDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertAndGetRecords_returnsSortedByDateDesc() = runTest {
        val record1 = GameRecordEntity(
            id = 1,
            dateTimestamp = 1000L,
            durationSeconds = 60,
            isWin = true,
            difficulty = "BEGINNER"
        )
        val record2 = GameRecordEntity(
            id = 2,
            dateTimestamp = 2000L,
            durationSeconds = 120,
            isWin = false,
            difficulty = "EXPERT"
        )

        dao.insertRecord(record1)
        dao.insertRecord(record2)

        val records = dao.getAllRecords().first()

        assertEquals(2, records.size)
        assertEquals(2, records[0].id)
        assertEquals(1, records[1].id)
    }
}