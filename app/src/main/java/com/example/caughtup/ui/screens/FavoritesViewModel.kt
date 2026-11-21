package com.example.caughtup.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.caughtup.data.local.AppDatabase
import com.example.caughtup.data.local.entity.Favorite
import com.example.caughtup.ui.components.DiscoverItem
import com.example.caughtup.ui.components.MediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val USER = 1

class FavoritesViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).favoriteDao()

    val favorites: StateFlow<List<Favorite>> =
        dao.observeAll(USER)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun isFavorite(tmdbId: Int, type: MediaType): Flow<Boolean> =
        dao.observeIsFavorite(USER, tmdbId, type)

    fun toggle(
        tmdbId: Int,
        type: MediaType,
        title: String,
        year: String,
        posterUrl: String?,
        currentlyFavorite: Boolean
    ) {
        viewModelScope.launch {
            if (currentlyFavorite) {
                dao.remove(USER, tmdbId, type)
            } else {
                dao.add(
                    Favorite(
                        userId = USER,
                        tmdbId = tmdbId,
                        type = type,
                        title = title,
                        year = year,
                        posterUrl = posterUrl,
                        addedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun add(item: DiscoverItem) {
        val id = item.tmdbId ?: return
        viewModelScope.launch {
            dao.add(
                Favorite(
                    userId = USER,
                    tmdbId = id,
                    type = item.type,
                    title = item.title,
                    year = item.year,
                    posterUrl = item.posterUrl,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }
}
