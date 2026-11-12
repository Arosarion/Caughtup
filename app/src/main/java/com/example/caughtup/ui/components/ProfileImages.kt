package com.example.caughtup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.caughtup.ui.theme.HighlightedColor
import com.example.caughtup.ui.theme.SecWordColor

// `model` can be a URL String or a Uri; null shows the placeholder.
@Composable
fun ProfileBanner(model: Any?, modifier: Modifier = Modifier) {
    if (model != null) {
        AsyncImage(
            model = model,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.background(Color(0xFF1C1C1E))
        )
    } else {
        Box(
            modifier = modifier.background(Color(0xFF1C1C1E)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Landscape, contentDescription = null, tint = SecWordColor, modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
fun ProfileAvatar(model: Any?, size: Dp, modifier: Modifier = Modifier) {
    val base = modifier
        .size(size)
        .clip(CircleShape)
        .border(2.dp, HighlightedColor, CircleShape)

    if (model != null) {
        AsyncImage(
            model = model,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = base.background(Color(0xFF2A2A2A))
        )
    } else {
        Box(modifier = base.background(Color(0xFF0B0B0D)), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Person, contentDescription = null, tint = HighlightedColor, modifier = Modifier.size(size * 0.55f))
        }
    }
}