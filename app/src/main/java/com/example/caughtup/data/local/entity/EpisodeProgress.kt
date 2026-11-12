package com.example.caughtup.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "episode_progress",
    primaryKeys = ["userId", "showId", "season", "episode"],
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["userId"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("userId")]
)
data class EpisodeProgress(
    val userId: Int,
    val showId: Int,
    val season: Int,
    val episode: Int,
    val rating: Int? = null,
    val watchedAt: Long = System.currentTimeMillis()
)