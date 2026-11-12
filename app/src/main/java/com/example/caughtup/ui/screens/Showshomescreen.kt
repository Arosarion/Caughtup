package com.example.caughtup.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

// Just the screen's content - CaughtupApp.kt owns the Scaffold/TopBar/BottomBar.
// Every card is one EPISODE (S1E1 etc.) and opens that episode when tapped.
@Composable
fun ShowsHomeScreen(
    navController: NavController,
    vm: ShowsHomeViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    TrackedMediaScreen(
        sections = listOf(
            MediaSection(title = "Next Up", shows = state.nextUp),
            MediaSection(title = "Watch Next", shows = state.watchNext),
            MediaSection(title = "Last Seen", shows = state.lastSeen)
        ),
        emptyMessage = "Nothing here yet. Add a show from Explore.",
        navController = navController
    )
}
