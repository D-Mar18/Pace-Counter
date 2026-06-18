package com.rizkidamararum0002.pacecounter.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.delay

class RoutePostService {
    suspend fun uploadPost(context: Context) {
        requireInternet(context)
        delay(900)
    }

    suspend fun deletePost(context: Context) {
        requireInternet(context)
        delay(500)
    }

    fun hasInternet(context: Context): Boolean {
        return try {
            requireInternet(context)
            true
        } catch (_: NoInternetException) {
            false
        }
    }

    private fun requireInternet(context: Context) {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        val activeNetwork = connectivityManager.activeNetwork
            ?: throw NoInternetException()
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
            ?: throw NoInternetException()

        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

        if (!hasInternet || !isValidated) {
            throw NoInternetException()
        }
    }
}

class NoInternetException : RuntimeException()
