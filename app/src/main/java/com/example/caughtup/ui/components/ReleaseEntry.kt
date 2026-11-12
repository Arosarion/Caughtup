package com.example.caughtup.ui.components

import android.icu.text.CaseMap
import java.time.LocalDate

enum class MediaType {MOVIE, SHOW}
data class ReleaseEntry(

    val type: MediaType,
    val title: String,
    val releaseDate: LocalDate,
    val posterURL: String? = null,
    val movieID: Int? = null,
    val showID: Int? = null,
    val routeKey: String? = null,
    val badgeText: String

    )