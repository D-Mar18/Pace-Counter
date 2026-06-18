package com.rizkidamararum0002.pacecounter.network

import android.content.Context
import com.rizkidamararum0002.pacecounter.model.RunningRoute
import java.net.URL
import org.json.JSONArray

class RunningRouteService {
    fun getBandungRoutes(context: Context): List<RunningRoute> {
        val routeMetadata = readRouteMetadata(context)
        val imageUrls = fetchImageUrls()

        return routeMetadata.map { route ->
            val fileName = route.imageUrl.substringAfterLast("/")
            route.copy(imageUrl = imageUrls[fileName] ?: route.imageUrl)
        }
    }

    private fun readRouteMetadata(context: Context): List<RunningRoute> {
        val response = context.assets.open(ROUTE_FILE_NAME).bufferedReader().use { it.readText() }
        val jsonArray = JSONArray(response)

        return List(jsonArray.length()) { index ->
            val item = jsonArray.getJSONObject(index)
            RunningRoute(
                id = item.getLong("id"),
                routeName = item.getString("route_name"),
                distanceKm = item.getDouble("distance_km"),
                city = item.getString("city"),
                startPoint = item.getString("start_point"),
                imageUrl = item.getString("image_url")
            )
        }
    }

    private fun fetchImageUrls(): Map<String, String> {
        val response = URL(GITHUB_CONTENTS_URL).readText()
        val jsonArray = JSONArray(response)

        return buildMap {
            for (index in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(index)
                val name = item.optString("name")
                val downloadUrl = item.optString("download_url")
                if (name.endsWith(".png", ignoreCase = true) && downloadUrl.isNotBlank()) {
                    put(name, downloadUrl)
                }
            }
        }
    }

    private companion object {
        const val ROUTE_FILE_NAME = "rute_lari.json"
        const val GITHUB_CONTENTS_URL =
            "https://api.github.com/repos/D-Mar18/foto-rute-lari-/contents"
    }
}
