package com.example.caughtup.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.caughtup.data.local.AppDatabase
import com.example.caughtup.data.local.entity.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val USER = 1

data class ProfileCounts(
    val myList: Int = 0,
    val completed: Int = 0,
    val episodes: Int = 0,
    val followers: Int = 0,
    val following: Int = 0
)

class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)

    val counts: StateFlow<ProfileCounts> = combine(
        db.trackedTitleDao().observeMyListCount(USER),
        db.trackedTitleDao().observeCompletedCount(USER),
        db.episodeProgressDao().observeTotalCount(USER),
        db.followDao().observeFollowerCount(USER),
        db.followDao().observeFollowingCount(USER)
    ) { myList, completed, episodes, followers, following ->
        ProfileCounts(myList, completed, episodes, followers, following)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileCounts())

    val user: StateFlow<User?> = db.userDao().observeUser(USER).stateIn(viewModelScope,
        SharingStarted.WhileSubscribed(5000), null)
}