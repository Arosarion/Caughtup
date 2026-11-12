package com.example.caughtup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.caughtup.ui.theme.SecWordColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit


@Composable
fun PosterTile(
    title: String,
    year: String,
    posterUrl: String?,
    onClick: () -> Unit = {},
    width: Dp = 140.dp,            // new
    posterHeight: Dp = 208.dp,     // new
    titleSize: TextUnit = 16.sp,   // new
    yearSize: TextUnit = 14.sp     // new
) {
    Column(
        modifier = Modifier
            .width(width)                      // was .width(140.dp)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = posterUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(posterHeight)          // was .height(208.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF2A2A2A))
        )

    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PosterTilePreview() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(16.dp)
    ) {
        PosterTile(title = "Wonder Man", year = "2026", posterUrl = null)
        PosterTile(title = "A Knight Of The Seven Kingdoms", year = "2025", posterUrl = null)
    }
}