package com.example.caughtup.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.caughtup.ui.components.MediaType

// One favorited show OR movie. Title/year/poster are saved here too, so the profile
// can draw its favorites row without calling TMDB again.
@Entity(
    tableName = "favorites",
    primaryKeys = ["userId", "tmdbId", "type"],
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["userId"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("userId")]
)
data class Favorite(
    val userId: Int,
    val tmdbId: Int,
    val type: MediaType,
    val title: String,
    val year: String,
    val posterUrl: String?,
    val addedAt: Long = System.currentTimeMillis()
)
