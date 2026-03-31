package com.example.minesweeper.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.minesweeper.data.local.dao.GameRecordDao
import com.example.minesweeper.data.local.entity.GameRecordEntity

@Database(entities = [GameRecordEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameRecordDao(): GameRecordDao
}