package com.example.caughtup.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.caughtup.ui.components.ProfileAvatar
import com.example.caughtup.ui.components.ProfileBanner
import com.example.caughtup.ui.theme.HighlightedColor
import com.example.caughtup.ui.theme.SecWordColor

@Composable
fun EditProfileScreen(
    navController: NavHostController,
    profile: ProfileInfo
) {
    var name by remember { mutableStateOf(profile.name) }
    var username by remember { mutableStateOf(profile.handle.removePrefix("@")) }
    // Photos picked this session. They aren't stored anywhere until you have a backend.
    var bannerUri by remember { mutableStateOf<Uri?>(null) }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }

    val pickBanner = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) bannerUri = uri
    }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) avatarUri = uri
    }
    val imageOnly = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)

    val canSave = name.isNotBlank() && username.length >= 3

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        // Header: back, title, save.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "Edit Profile",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                enabled = canSave,
                onClick = { /* save to your database later */ navController.popBackStack() }
            ) {
                Text("Save", color = if (canSave) HighlightedColor else SecWordColor)
            }
        }

        // Banner + avatar, same layout as the profile page. Tap either to change it.
        Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
            ProfileBanner(
                model = bannerUri ?: profile.bannerUrl,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { pickBanner.launch(imageOnly) }
            )
            CameraBadge(modifier = Modifier.align(Alignment.Center))

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 16.dp, y = 24.dp)
            ) {
                ProfileAvatar(
                    model = avatarUri ?: profile.avatarUrl,
                    size = 72.dp,
                    modifier = Modifier.clickable { pickAvatar.launch(imageOnly) }
                )
                CameraBadge(modifier = Modifier.align(Alignment.BottomEnd))
            }
        }
        Spacer(Modifier.height(36.dp))

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileTextField(
                label = "Display name",
                value = name,
                onValueChange = { name = it.take(30) }
            )
            ProfileTextField(
                label = "Username",
                value = username,
                // Letters, numbers and underscores only.
                onValueChange = { username = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(20) },
                prefix = "@"
            )
            Text(
                "Tap your banner or photo to change it.",
                color = SecWordColor,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun CameraBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.PhotoCamera, contentDescription = "Change photo", tint = Color.White, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    prefix: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = prefix?.let { p -> @androidx.compose.runtime.Composable { Text(p, color = SecWordColor) } },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = HighlightedColor,
            unfocusedBorderColor = SecWordColor,
            focusedLabelColor = HighlightedColor,
            unfocusedLabelColor = SecWordColor,
            cursorColor = HighlightedColor
        )
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 402, heightDp = 874)
@Composable
private fun EditProfileScreenPreview() {
    EditProfileScreen(navController = rememberNavController(), profile = sampleProfile)
}