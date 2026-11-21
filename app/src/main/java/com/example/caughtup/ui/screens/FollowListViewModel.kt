package com.example.caughtup.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.caughtup.data.local.AppDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val USER = 1

class FollowListViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).followDao()

    val following: StateFlow<List<PersonItem>> = dao.observeFollowing(USER)
        .map { users -> users.map { PersonItem(it.displayName, "@${it.handle}", isFollowing = true) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followers: StateFlow<List<PersonItem>> = dao.observeFollowers(USER)
        .map { users -> users.map { PersonItem(it.displayName, "@${it.handle}", isFollowing = false) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}