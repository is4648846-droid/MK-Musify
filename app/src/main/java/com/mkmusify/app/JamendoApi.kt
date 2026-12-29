
package com.mkmusify.app

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class JamendoTrack(
    val id: String,
    val title: String,
    val artist: String,
    val audioUrl: String,
    val licenseUrl: String
)

object JamendoApi {

    // Official test client ID. Testing only.
    private const val CLIENT_ID = "709fa152"

    fun search(
        title: String,
        artist: String,
        callback: (Result<List<JamendoTrack>>) -> Unit
    ) {
        Thread {
            val result = runCatching {
                val song = URLEncoder.encode(title, "UTF-8")
                val singer = URLEncoder.encode(artist, "UTF-8")

                val address =
                    "https://api.jamendo.com/v3.0/tracks/" +
                    "?client_id=$CLIENT_ID" +
                    "&format=json" +
                    "&namesearch=$song" +
                    "&artist_name=$singer" +
                    "&include=licenses" +
                    "&audioformat=mp31" +
                    "&limit=10"

                val connection =
                    URL(address).openConnection() as HttpURLConnection

                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.requestMethod = "GET"

                try {
                    val response =
                        connection.inputStream.bufferedReader().use {
                            it.readText()
                        }

                    val results =
                        JSONObject(response).getJSONArray("results")

                    (0 until results.length()).mapNotNull { index ->
                        val item = results.getJSONObject(index)
                        val audio = item.optString("audio")

                        if (audio.isBlank()) {
                            null
                        } else {
                            JamendoTrack(
                                id = item.optString("id"),
                                title = item.optString("name"),
                                artist = item.optString("artist_name"),
                                audioUrl = audio,
                                licenseUrl = item.optString("license_ccurl")
                            )
                        }
                    }
                } finally {
                    connection.disconnect()
                }
            }

            Handler(Looper.getMainLooper()).post {
                callback(result)
            }
        }.start()
    }
}
