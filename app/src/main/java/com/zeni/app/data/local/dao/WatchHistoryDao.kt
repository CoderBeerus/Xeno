package com.zeni.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.zeni.app.data.local.entity.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history WHERE animeId = :animeId ORDER BY timestamp DESC LIMIT 1")
    fun getHistoryForAnime(animeId: Int): Flow<WatchHistoryEntity?>

    @Query("SELECT * FROM watch_history WHERE animeId = :animeId AND lastEpisodeId = :episodeId LIMIT 1")
    suspend fun getHistoryForEpisode(animeId: Int, episodeId: String): WatchHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHistory(history: WatchHistoryEntity)

    @Query("SELECT * FROM watch_history GROUP BY animeId ORDER BY MAX(timestamp) DESC")
    fun getAllHistory(): Flow<List<WatchHistoryEntity>>
}
