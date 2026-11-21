package com.example.caughtup.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.caughtup.data.local.AppDatabase
import com.example.caughtup.data.local.entity.TrackedTitle
import com.example.caughtup.ui.components.DiscoverItem
import com.example.caughtup.ui.components.MediaType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val USER = 1

class TitleListViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).trackedTitleDao()

    val myList: StateFlow<List<DiscoverItem>> =
        dao.observeMyList(USER)
            .map { rows -> rows.map(::toItem) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completed: StateFlow<List<DiscoverItem>> =
        dao.observeCompletedList(USER)
            .map { rows -> rows.map(::toItem) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // The type label rides along in the year text: "2024 · Show" or just "Movie".
    private fun toItem(t: TrackedTitle): DiscoverItem {
        val label = if (t.type == MediaType.SHOW) "Show" else "Movie"
        val sub = if (t.year.isBlank()) label else "${t.year} · $label"
        return DiscoverItem(t.title, sub, t.posterUrl, tmdbId = t.tmdbId, type = t.type)
    }
}