package com.example.caughtup.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["handle"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true) val userId: Int = 0,
    val handle: String,
    val displayName: String,
    val avatarUri: String? = null,
    val bannerUri: String? = null
)