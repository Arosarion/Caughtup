package com.example.caughtup.data.local.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.caughtup.data.local.entity.EpisodeProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface EpisodeProgressDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: EpisodeProgress)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(progress: List<EpisodeProgress>)

    @Query("DELETE FROM episode_progress WHERE userId = :userId AND showId = :showId AND season = :season AND episode = :episode")
    suspend fun remove(userId: Int, showId: Int, season: Int, episode: Int)

    @Query("DELETE FROM episode_progress WHERE userId = :userId AND showId = :showId")
    suspend fun clearShow(userId: Int, showId: Int)

    @Query("SELECT COUNT(*) FROM episode_progress WHERE userId = :userId AND showId = :showId")
    suspend fun countForShow(userId: Int, showId: Int): Int

    @Query("SELECT COUNT(*) FROM episode_progress WHERE userId = :userId")
    fun observeTotalCount(userId: Int): Flow<Int>

    @Query("SELECT * FROM episode_progress WHERE userId = :userId AND showId = :showId")
    fun observeForShow(userId: Int, showId: Int): Flow<List<EpisodeProgress>>

    // NEW: every watched episode of every show (the Shows home screen needs all of them).
    @Query("SELECT * FROM episode_progress WHERE userId = :userId")
    fun observeAll(userId: Int): Flow<List<EpisodeProgress>>

    @Query("UPDATE episode_progress SET rating = :rating WHERE userId = :userId AND showId = :showId AND season = :season AND episode = :episode")
    suspend fun setRating(userId: Int, showId: Int, season: Int, episode: Int, rating: Int?)

    @Query("SELECT showId, AVG(rating) AS avgRating FROM episode_progress WHERE userId = :userId AND rating IS NOT NULL GROUP BY showId")
    fun observeShowAverages(userId: Int): Flow<List<ShowAverage>>

    data class ShowAverage(val showId: Int, val avgRating: Double)
}
