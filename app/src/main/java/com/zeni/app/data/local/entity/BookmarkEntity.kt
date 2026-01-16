package com.zeni.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val animeId: Int,
    val title: String,
    val coverImage: String,
    val timestamp: Long = System.currentTimeMillis()
)
