package com.example.caughtup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.caughtup.ui.components.PersonRow
import com.example.caughtup.ui.components.SearchField
import com.example.caughtup.ui.components.SegmentedToggle
import com.example.caughtup.ui.theme.SecWordColor

// Placeholder model until your own database exists.
data class PersonItem(
    val name: String,
    val handle: String,
    val isFollowing: Boolean = true
)

@Composable
fun FollowListScreen(
    navController: NavHostController,
    following: List<PersonItem> = emptyList(),
    followers: List<PersonItem> = emptyList(),
    startTab: Int = 0                         // 0 = Following, 1 = Followers
) {
    var tab by remember { mutableStateOf(startTab) }
    var query by remember { mutableStateOf("") }

    // The list is small and already on the device, so "search" is just a local filter.
    val people = if (tab == 0) following else followers
    val visible = people.filter {
        query.isBlank() ||
                it.name.contains(query, ignoreCase = true) ||
                it.handle.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            SegmentedToggle(
                options = listOf("Following", "Followers"),
                selectedIndex = tab,
                onSelect = { tab = it },
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (visible.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) { Text("Nobody here yet", color = SecWordColor) }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(visible) { person ->
                    PersonRow(
                        name = person.name,
                        handle = person.handle,
                        buttonLabel = if (person.isFollowing) "Following" else "Follow",
                        onButtonClick = { /* follow/unfollow once you have a backend */ }
                    )
                }
            }
        }

        SearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = "Search People",
            modifier = Modifier
                .background(Color.Black)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 402, heightDp = 874)
@Composable
private fun FollowListScreenPreview() {
    FollowListScreen(
        navController = rememberNavController(),
        following = listOf(
            PersonItem("Gina", "@gina_meladina"),
            PersonItem("Jordan_K", "@chief12Jordan"),
            PersonItem("theRealBaker", "@gingerbread_person")
        )
    )
}