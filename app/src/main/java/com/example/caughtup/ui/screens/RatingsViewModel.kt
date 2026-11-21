package com.example.caughtup.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.caughtup.data.local.AppDatabase
import com.example.caughtup.ui.components.DiscoverItem
import com.example.caughtup.ui.components.MediaType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val USER = 1

class RatingsViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val titles = db.trackedTitleDao()

    // A show's score = average of its rated episodes, rounded to a whole number.
    val shows: StateFlow<List<DiscoverItem>> = combine(
        db.episodeProgressDao().observeShowAverages(USER),
        titles.observeAllByType(USER, MediaType.SHOW)
    ) { averages, shows ->
        val byId = averages.associate { it.showId to it.avgRating }
        shows.mapNotNull { t ->
            byId[t.tmdbId]?.let { avg ->
                DiscoverItem(
                    t.title, t.year, t.posterUrl,
                    tmdbId = t.tmdbId, type = t.type,
                    rating = Math.round(avg).toDouble()
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val movies: StateFlow<List<DiscoverItem>> =
        titles.observeRatedByType(USER, MediaType.MOVIE)
            .map { rows ->
                rows.map { t ->
                    DiscoverItem(
                        t.title, t.year, t.posterUrl,
                        tmdbId = t.tmdbId, type = t.type, rating = t.rating
                    )
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

