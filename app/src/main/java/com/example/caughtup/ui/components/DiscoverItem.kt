package com.example.caughtup.ui.components

data class DiscoverItem(
    val title: String,
    val year: String,
    val posterUrl: String?,
    val tmdbId: Int? = null,
    val type: MediaType = MediaType.MOVIE,
    val date: String = ""  ,      // NEW, e.g. "October 23, 2026"
    val rating: Double? = null
)

// One list per row. Everything defaults to empty so the screen works before data arrives.
data class DiscoverState(
    val recommended: List<DiscoverItem> = emptyList(),
    val newShows: List<DiscoverItem> = emptyList(),
    val popularShows: List<DiscoverItem> = emptyList(),
    val trendingShows: List<DiscoverItem> = emptyList(),
    val anticipatedShows: List<DiscoverItem> = emptyList(),
    val newMovies: List<DiscoverItem> = emptyList(),
    val popularMovies: List<DiscoverItem> = emptyList(),
    val trendingMovies: List<DiscoverItem> = emptyList(),
    val anticipatedMovies: List<DiscoverItem> = emptyList()
)