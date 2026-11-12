package com.example.caughtup.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.caughtup.ui.components.MediaType

enum class TitleStatus { WATCHLIST, WATCHING, COMPLETED}

@Entity(
    tableName = "tracked_titles",
    primaryKeys = ["userId", "tmdbId", "type"],
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["userId"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("userId")]          // Room warns if the child column isn't indexed
)
data class TrackedTitle(
    val userId: Int,
    val tmdbId: Int,
    val type: MediaType,
    val title: String,
    val year: String,
    val posterUrl: String?,
    val status: TitleStatus = TitleStatus.WATCHLIST,
    val rating: Double? = null,
    val addedAt: Long = System.currentTimeMillis()
)