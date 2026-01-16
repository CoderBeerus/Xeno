package com.zeni.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watch_history", primaryKeys = ["animeId", "lastEpisodeId"])
data class WatchHistoryEntity(
    val animeId: Int,
    val lastEpisodeId: String, // ID from the source provider
    val lastEpisodeNumber: Int,
    val position: Long,
    val duration: Long,
    val timestamp: Long = System.currentTimeMillis()
)
