package com.example.caughtup.ui.screens

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.caughtup.ui.components.DiscoverItem
import com.example.caughtup.ui.components.DiscoverState
import com.example.caughtup.ui.components.MediaType
import com.example.caughtup.ui.components.PosterTile
import com.example.caughtup.ui.navigation.movieDetailRoute
import com.example.caughtup.ui.navigation.showDetailRoute
import com.example.caughtup.ui.theme.HighlightedColor
import com.example.caughtup.ui.theme.SecWordColor
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.IconButton
import androidx.compose.runtime.LaunchedEffect
import com.example.caughtup.data.SearchRepository
import com.example.caughtup.ui.components.SegmentedToggle
import com.example.caughtup.ui.components.TitleResultRow
import kotlinx.coroutines.delay

@Composable
fun SearchTitleScreen(
    navController: NavHostController,
    state: DiscoverState = DiscoverState(),
    onPick: ((DiscoverItem) -> Unit)? = null
) {
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(0) }            // 0 = Titles, 1 = People
    var results by remember { mutableStateOf<List<DiscoverItem>>(emptyList()) }
    val onItemClick: (DiscoverItem) -> Unit = { item ->
        if (onPick != null) onPick(item) else openItem(navController, item)
    }
    var browseResults by remember { mutableStateOf<List<DiscoverItem>>(emptyList()) }
    var selectedFilters by remember { mutableStateOf(setOf<String>()) }
    val onFilterToggle: (String) -> Unit = { label ->
        selectedFilters = when {
            label in selectedFilters -> selectedFilters - label
            // Movies and Shows can't both be on, so picking one turns the other off.
            label == "Movies" -> selectedFilters - "Shows" + label
            label == "Shows" -> selectedFilters - "Movies" + label
            else -> selectedFilters + label
        }
    }

    // Re-runs whenever query changes. A new run cancels the old one, so the delay
    // works as a debounce: it only searches after you pause typing for 400 ms.
    LaunchedEffect(query) {
        if (query.isBlank()) {
            results = emptyList()
            return@LaunchedEffect
        }
        delay(400)
        results = try {
            SearchRepository.searchTitles(query.trim())
        } catch (e: Exception) {
            emptyList()
        }
    }
    // Reloads whenever the selected chips change.
    LaunchedEffect(selectedFilters) {
        if (selectedFilters.isEmpty()) {
            browseResults = emptyList()
            return@LaunchedEffect
        }
        delay(300)   // lets quick successive taps settle before one request
        browseResults = try {
            SearchRepository.browseByFilters(selectedFilters)
        } catch (e: Exception) {
            emptyList()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (query.isBlank() && selectedFilters.isEmpty()) {
            if(onPick != null){
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ){Text("Search for a Title to add", color = SecWordColor)}

            }else{
                // ---- Discover view (unchanged) ----
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        Text(
                            text = "Discover",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp)
                        )
                    }
                    item { DiscoverRow("Recommended for you", state.recommended, onItemClick) }

                    item { SectionLabel("Shows") }
                    item { DiscoverRow("New Shows", state.newShows, onItemClick) }
                    item { DiscoverRow("Popular Shows", state.popularShows, onItemClick) }
                    item { DiscoverRow("Trending Shows", state.trendingShows, onItemClick) }
                    item { DiscoverRow("Most anticipated", state.anticipatedShows, onItemClick) }

                    item { SectionLabel("Movies") }
                    item { DiscoverRow("New Movies", state.newMovies, onItemClick) }
                    item { DiscoverRow("Popular Movies", state.popularMovies, onItemClick) }
                    item { DiscoverRow("Trending Movies", state.trendingMovies, onItemClick) }
                    item { DiscoverRow("Most anticipated", state.anticipatedMovies, onItemClick) }
                }
            }
        } else if (query.isBlank()) {
            // ---- Browse view: chips are selected, search box is empty ----
            if (browseResults.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) { Text("No results", color = SecWordColor) }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(browseResults) { item ->
                        TitleResultRow(item = item, onClick = { onItemClick(item) })
                    }
                }
            }
        }  else {
            // ---- Search view: back arrow + toggle ----
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 8.dp)
            ) {
                IconButton(
                    onClick = { query = "" },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                SegmentedToggle(
                    options = listOf("Titles", "People"),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            if (tab == 0) {
                if (results.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) { Text("No results", color = SecWordColor) }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(results) { item ->
                            TitleResultRow(item = item, onClick = { onItemClick(item) })
                        }
                    }
                }
            } else {
                // People come from your own backend later.
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) { Text("People search coming soon", color = SecWordColor) }
            }
        }

        SearchBottomBar(
            query = query,
            onQueryChange = { query = it },
            showChips = query.isBlank(),
            selectedFilters = selectedFilters,
            onFilterToggle = onFilterToggle
        )
    }
}



 fun openItem(navController: NavHostController, item: DiscoverItem) {
    val id = item.tmdbId ?: return
    when (item.type) {
        MediaType.MOVIE -> navController.navigate(movieDetailRoute(id))
        MediaType.SHOW -> navController.navigate(showDetailRoute(id))
    }
}

@Composable
private fun DiscoverRow(
    heading: String,
    items: List<DiscoverItem>,
    onItemClick: (DiscoverItem) -> Unit
) {
    Column(modifier = Modifier.padding(top = 20.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = heading,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White)
        }

        LazyRow(
            modifier = Modifier.padding(top = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { item ->
                PosterTile(
                    title = item.title,
                    year = item.year,
                    posterUrl = item.posterUrl,
                    onClick = { onItemClick(item) }
                )
            }
        }
    }
}
@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SearchBottomBar(
    query: String,
    onQueryChange: (String) -> Unit,
    showChips: Boolean,
    selectedFilters: Set<String>,
    onFilterToggle: (String) -> Unit
) {
    // Movies/Shows first (type), then genres. Add or remove freely.
    val filters = listOf(
        "Movies", "Shows",
        "Action", "Adventure", "Animation", "Comedy", "Crime", "Documentary",
        "Drama", "Family", "Fantasy", "Horror", "Mystery", "Romance", "Sci-fi", "Thriller"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        if (showChips) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { label ->
                    CategoryChip(
                        label = label,
                        selected = label in selectedFilters,
                        onClick = { onFilterToggle(label) }
                    )
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            placeholder = { Text("Search titles and people...", color = SecWordColor) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SecWordColor) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = HighlightedColor,
                unfocusedBorderColor = SecWordColor,
                cursorColor = HighlightedColor
            )
        )
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Text(
        text = label,
        color = if (selected) HighlightedColor else SecWordColor,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) HighlightedColor.copy(alpha = 0.15f) else Color.Transparent)
            .border(1.dp, if (selected) HighlightedColor else SecWordColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}










@Preview(showBackground = false, widthDp = 402, heightDp = 874)
@Composable
private fun SearchTitleScreenPreview() {
    val sample = List(4) { DiscoverItem("Title", "2026", null) }
    SearchTitleScreen(
        navController = rememberNavController(),
        state = DiscoverState(
            newShows = sample,
            popularShows = sample,
            trendingShows = sample,
            anticipatedShows = sample,
            newMovies = sample,
            popularMovies = sample,
            trendingMovies = sample,
            anticipatedMovies = sample
        )
    )
}