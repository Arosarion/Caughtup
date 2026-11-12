package com.example.caughtup.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@Composable
fun MovieScreen(
    navController: NavController,
    vm: MoviesHomeViewModel = viewModel()
) {
    val watchNext by vm.watchNext.collectAsState()
    val watched by vm.watched.collectAsState()

    TrackedMediaScreen(
        sections = listOf(
            MediaSection(
                title = "Watch next",
                shows = watchNext,
                kind = MediaKind.MOVIE
            ),
            MediaSection(
                title = "Watched Recently",
                shows = watched,
                kind = MediaKind.MOVIE
            )
        ),
        emptyMessage = "You're not tracking any movies yet.",
        navController = navController
    )
}