package com.example.caughtup.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "follows",
    primaryKeys = ["followerId", "followedId"],
    foreignKeys = [
        ForeignKey(User::class, ["userId"], ["followerId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(User::class, ["userId"], ["followedId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("followedId")]
)
data class Follow(
    val followerId: Int,
    val followedId: Int
)   // "followerId follows followedId"