package com.example.caughtup.ui.screens

import android.net.Uri
import android.widget.Toast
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.caughtup.ui.components.ProfileAvatar
import com.example.caughtup.ui.components.ProfileBanner
import com.example.caughtup.ui.theme.HighlightedColor
import com.example.caughtup.ui.theme.SecWordColor
import com.example.caughtup.ui.components.showToast

private val ErrorRed = Color(0xFFFF6B6B)

@Composable
fun EditProfileScreen(
    navController: NavHostController,
    profile: ProfileInfo,
    vm: ProfileEditViewModel = viewModel()
) {
    val context = LocalContext.current
    val user by vm.user.collectAsState()

    var name by rememberSaveable(user?.userId) { mutableStateOf(user?.displayName ?: profile.name) }
    var username by rememberSaveable(user?.userId) {
        mutableStateOf(user?.handle ?: profile.handle.removePrefix("@"))
    }
    // Photos picked this session; they're copied into app storage on Save.
    var bannerUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var avatarUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    val pickBanner = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) bannerUri = uri
    }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) avatarUri = uri
    }
    val imageOnly = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)

    val nameError = validateName(cleanName(name))
    val handleError = validateHandle(username)
    val canSave = !saving

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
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
                onClick = {
                    val problem = nameError ?: handleError
                    if (problem != null) {
                        showToast(context, problem)
                    } else {
                        saving = true
                        formError = null
                        vm.save(name, username, avatarUri, bannerUri) { result ->
                            saving = false
                            if (result.ok) {
                                showToast(context, "Profile saved")
                                navController.popBackStack()
                            } else {
                                formError = result.handle ?: result.name ?: result.general
                                formError?.let { showToast(context, it) }
                            }
                        }
                    }
                }
            ) {
                Text("Save", color = if (canSave) HighlightedColor else SecWordColor)
            }
        }

        Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
            ProfileBanner(
                model = bannerUri ?: user?.bannerUri ?: profile.bannerUrl,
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
                    model = avatarUri ?: user?.avatarUri ?: profile.avatarUrl,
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
                error = nameError,
                onValueChange = {
                    if (it.length > 30) showToast(context, "Names can be at most 30 characters")
                    name = it.take(30)
                    formError = null
                }
            )
            ProfileTextField(
                label = "Username",
                value = username,
                error = handleError,
                onValueChange = { raw ->
                    val cleaned = raw.filter { c -> c.isLetterOrDigit() || c == '_' }
                    if (cleaned.length < raw.length) {
                        showToast(context, "Usernames can only use letters, numbers and underscores")
                    } else if (cleaned.length > 20) {
                        showToast(context, "Usernames can be at most 20 characters")
                    }
                    username = cleaned.take(20)
                    formError = null
                },
                prefix = "@"
            )
            formError?.let { Text(it, color = ErrorRed, fontSize = 13.sp) }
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
    error: String? = null,
    prefix: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = prefix?.let { p -> @androidx.compose.runtime.Composable { Text(p, color = SecWordColor) } },
        isError = error != null,
        supportingText = error?.let { e -> @androidx.compose.runtime.Composable { Text(e, color = ErrorRed) } },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            errorTextColor = Color.White,
            focusedBorderColor = HighlightedColor,
            unfocusedBorderColor = SecWordColor,
            errorBorderColor = ErrorRed,
            focusedLabelColor = HighlightedColor,
            unfocusedLabelColor = SecWordColor,
            errorLabelColor = ErrorRed,
            cursorColor = HighlightedColor
        )
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 402, heightDp = 874)
@Composable
private fun EditProfileScreenPreview() {
    EditProfileScreen(navController = rememberNavController(), profile = sampleProfile)
}