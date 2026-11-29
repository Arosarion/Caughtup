package com.example.caughtup.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

fun isOnline(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

fun errorMessage(e: Throwable, context: Context, what: String): String = when {
    !isOnline(context) || e is UnknownHostException ->
        "No internet connection. Connect and try again."
    e is SocketTimeoutException ->
        "The server is taking too long to respond. Try again."
    e is HttpException -> when (e.code()) {
        401 -> "Data service rejected the API key."
        404 -> "We couldn't find $what."
        429 -> "Too many requests. Wait a moment and try again."
        in 500..599 -> "The data service is having problems. Try again later."
        else -> "Data service error (${e.code()})."
    }
    e is IOException -> "Network problem. Check your connection."
    else -> "Couldn't load $what."
}