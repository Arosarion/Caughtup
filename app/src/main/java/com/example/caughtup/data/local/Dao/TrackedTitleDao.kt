package com.example.caughtup.data.local.Dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.caughtup.data.local.entity.TitleStatus
import com.example.caughtup.data.local.entity.TrackedTitle
import com.example.caughtup.ui.components.MediaType
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackedTitleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: TrackedTitle)

    @Delete
    suspend fun delete(item: TrackedTitle)

    @Query("DELETE FROM tracked_titles WHERE userId = :userId AND tmdbId = :id AND type = " +
            ":type")
    suspend fun remove(userId: Int, id: Int, type: MediaType)

    // One suspend read, for "does this row exist yet?" checks.
    @Query("SELECT * FROM tracked_titles WHERE userId = :userId AND tmdbId = :id AND type = " +
            ":type")
    suspend fun get(userId: Int, id: Int, type: MediaType): TrackedTitle?

    // Changes ONLY the status column, so rating/poster/addedAt are kept.
    @Query("UPDATE tracked_titles SET status = :status WHERE userId = :userId AND tmdbId = " +
            ":id AND type = :type")
    suspend fun setStatus(userId: Int, id: Int, type: MediaType, status: TitleStatus)

    @Query("SELECT * FROM tracked_titles WHERE status = :status ORDER BY addedAt DESC")
    fun observeByStatus(status: TitleStatus): Flow<List<TrackedTitle>>

    @Query("SELECT * FROM tracked_titles WHERE rating IS NOT NULL ORDER BY addedAt DESC")
    fun observeRated(): Flow<List<TrackedTitle>>

    @Query("SELECT * FROM tracked_titles WHERE tmdbId = :id AND type = :type")
    fun observeOne(id: Int, type: MediaType): Flow<TrackedTitle?>

    @Query("SELECT COUNT(*) FROM tracked_titles WHERE status = :status")
    fun observeCount(status: TitleStatus): Flow<Int>

    @Query("SELECT * FROM tracked_titles WHERE userId = :userId AND type = :type AND " +
            "status = :status ORDER BY addedAt DESC")
    fun observe(userId: Int, type: MediaType, status: TitleStatus): Flow<List<TrackedTitle>>
}