package com.example.caughtup.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.caughtup.data.local.AppDatabase
import com.example.caughtup.data.local.entity.TitleStatus
import com.example.caughtup.data.local.entity.TrackedTitle
import com.example.caughtup.ui.components.MediaType
import com.example.caughtup.ui.components.ShowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MoviesHomeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).trackedTitleDao()

    private fun list(status: TitleStatus) =
        dao.observe(1, MediaType.MOVIE, status)
            .map { rows -> rows.map { it.toMoviePreview() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val watchNext = list(TitleStatus.WATCHLIST)
    val watched = list(TitleStatus.COMPLETED)
}

private fun TrackedTitle.toMoviePreview() = ShowPreview(
    title = title,
    topTag = year,
    caption = "",
    posterUrl = posterUrl,
    tmdbId = tmdbId
)