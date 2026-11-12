package com.example.caughtup.data.local.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.caughtup.data.local.entity.Favorite
import com.example.caughtup.ui.components.MediaType
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE userId = :userId AND tmdbId = :id AND type = :type")
    suspend fun remove(userId: Int, id: Int, type: MediaType)

    // Newest favorite first.
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeAll(userId: Int): Flow<List<Favorite>>

    // true if this one title is a favorite (drives the filled/empty heart).
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND tmdbId = :id AND type = :type)")
    fun observeIsFavorite(userId: Int, id: Int, type: MediaType): Flow<Boolean>
}
