package com.fretbook.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fretbook.data.db.dao.SongDao
import com.fretbook.data.db.entity.SongEntity

@Database(
    entities = [SongEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FretbookDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
}