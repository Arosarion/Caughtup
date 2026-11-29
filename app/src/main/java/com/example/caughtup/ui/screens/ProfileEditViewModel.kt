package com.example.caughtup.ui.screens

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.caughtup.data.local.AppDatabase
import com.example.caughtup.data.local.entity.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val USER = 1
private val HANDLE_REGEX = Regex("^[A-Za-z0-9_]{3,20}$")

// ---- input sanitizing / validation (used by the screen and the save) ----
fun cleanName(raw: String): String = raw.filter { !it.isISOControl() }.trim()

fun validateName(clean: String): String? = when {
    clean.isEmpty() -> "Enter a display name"
    clean.length > 30 -> "Max 30 characters"
    else -> null
}

fun validateHandle(raw: String): String? = when {
    raw.length < 3 -> "At least 3 characters"
    !HANDLE_REGEX.matches(raw) -> "Letters, numbers and underscores only"
    else -> null
}

data class SaveErrors(
    val name: String? = null,
    val handle: String? = null,
    val general: String? = null
) {
    val ok: Boolean get() = name == null && handle == null && general == null
}

class ProfileEditViewModel(app: Application) : AndroidViewModel(app) {
    private val userDao = AppDatabase.get(app).userDao()

    val user: StateFlow<User?> = userDao.observeUser(USER)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun save(
        rawName: String,
        rawHandle: String,
        newAvatar: Uri?,
        newBanner: Uri?,
        onResult: (SaveErrors) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val name = cleanName(rawName)
                val handle = rawHandle.trim()

                val nameErr = validateName(name)
                val handleErr = validateHandle(handle)
                if (nameErr != null || handleErr != null) {
                    onResult(SaveErrors(name = nameErr, handle = handleErr)); return@launch
                }

                val taken = userDao.findByHandle(handle)
                if (taken != null && taken.userId != USER) {
                    onResult(SaveErrors(handle = "That username is taken")); return@launch
                }

                val current = userDao.get(USER)
                var avatar = current?.avatarUri
                var banner = current?.bannerUri

                if (newAvatar != null) {
                    val stored = storeImage(newAvatar, "avatar")
                        ?: run { onResult(SaveErrors(general = "Couldn't save that photo. Try another.")); return@launch }
                    deleteStored(avatar)
                    avatar = stored
                }
                if (newBanner != null) {
                    val stored = storeImage(newBanner, "banner")
                        ?: run { onResult(SaveErrors(general = "Couldn't save that photo. Try another.")); return@launch }
                    deleteStored(banner)
                    banner = stored
                }

                userDao.updateProfile(USER, name, handle, avatar, banner)
                onResult(SaveErrors())
            } catch (e: Exception) {
                Log.e("CU_PROFILE", "save failed", e)
                onResult(SaveErrors(general = "Something went wrong. Please try again."))
            }
        }
    }

    // Copy the picked image into the app's private storage so it keeps working after restarts.
    private suspend fun storeImage(uri: Uri, prefix: String): String? = withContext(Dispatchers.IO) {
        try {
            val ctx = getApplication<Application>()
            val file = File(ctx.filesDir, "${prefix}_${System.currentTimeMillis()}.jpg")
            val input = ctx.contentResolver.openInputStream(uri) ?: return@withContext null
            input.use { src -> file.outputStream().use { out -> src.copyTo(out) } }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            Log.e("CU_PROFILE", "copy failed", e)
            null
        }
    }

    private suspend fun deleteStored(stored: String?) = withContext(Dispatchers.IO) {
        try {
            if (stored != null && stored.startsWith("file:")) Uri.parse(stored).path?.let { File(it).delete() }
        } catch (_: Exception) { }
    }
}