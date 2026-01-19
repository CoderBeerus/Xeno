package com.zeni.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zeni.app.data.local.dao.BookmarkDao
import com.zeni.app.data.local.dao.WatchHistoryDao
import com.zeni.app.data.local.entity.BookmarkEntity
import com.zeni.app.data.local.entity.WatchHistoryEntity

@Database(entities = [BookmarkEntity::class, WatchHistoryEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun watchHistoryDao(): WatchHistoryDao
}
