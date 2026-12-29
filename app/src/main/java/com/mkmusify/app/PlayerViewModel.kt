package com.mkmusify.app

import android.app.Application
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken

class PlayerViewModel(app: Application) : AndroidViewModel(app) {

    var tracks by mutableStateOf<List<Track>>(emptyList())
        private set

    var current by mutableStateOf<Track?>(null)
        private set

    var playing by mutableStateOf(false)
        private set

    var loading by mutableStateOf(false)
        private set

    var shuffle by mutableStateOf(false)
        private set

    var repeat by mutableStateOf(Player.REPEAT_MODE_OFF)
        private set

    private val prefs =
        app.getSharedPreferences("library", Context.MODE_PRIVATE)

    var favourites by mutableStateOf(
        prefs.getStringSet("fav", emptySet())?.toSet() ?: emptySet()
    )
        private set

    var paletteId by mutableStateOf(when (val saved = prefs.getString("palette", "neon")) {
        "neon", "vinyl", "glass" -> saved
        "sunset" -> "vinyl"
        "ocean" -> "glass"
        else -> "neon"
    })
        private set
    var speed by mutableStateOf(1f)
        private set
    var sleepMinutes by mutableStateOf(0)
        private set
    private val timer = Handler(Looper.getMainLooper())
    private val stopPlayback = Runnable {
        player?.pause()
        sleepMinutes = 0
    }

    fun setPalette(id: String) {
        if (musifyPalettes.any { it.id == id }) {
            paletteId = id
            prefs.edit().putString("palette", id).apply()
        }
    }

    fun lyrics(id: String): String = prefs.getString("lyrics:$id", "") ?: ""

    fun saveLyrics(id: String, value: String) {
        prefs.edit().putString("lyrics:$id", value).apply()
    }

    fun positionMs(): Long = player?.currentPosition?.coerceAtLeast(0L) ?: 0L

    fun cycleSpeed() {
        val options = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
        speed = options[(options.indexOf(speed) + 1) % options.size]
        player?.setPlaybackSpeed(speed)
    }

    fun setSleepTimer(minutes: Int) {
        timer.removeCallbacks(stopPlayback)
        sleepMinutes = minutes.coerceAtLeast(0)
        if (sleepMinutes > 0) timer.postDelayed(stopPlayback, sleepMinutes * 60_000L)
    }

    private var player: MediaController? = null

    private val future = MediaController.Builder(
        app,
        SessionToken(app, ComponentName(app, PlaybackService::class.java))
    ).buildAsync()

    init {
        future.addListener({
            if (future.isCancelled) return@addListener

            try {
                player = future.get().also { p ->
                    p.addListener(object : Player.Listener {
                        override fun onEvents(
                            player: Player,
                            events: Player.Events
                        ) {
                            sync(player)
                        }
                    })
                    sync(p)
                }
            } catch (_: Exception) {
                loading = false
            }
        }, ContextCompat.getMainExecutor(app))
    }

    private fun sync(p: Player) {
        val id = p.currentMediaItem?.mediaId
        current = tracks.find { it.id == id }
        playing = p.isPlaying
        shuffle = p.shuffleModeEnabled
        repeat = p.repeatMode
    }

    fun scanDeviceAudio() {
        val app = getApplication<Application>()
        loading = true

        val found = mutableListOf<Track>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION
        )

        try {
            app.contentResolver.query(
                collection,
                projection,
                "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                null,
                "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
            )?.use { cursor ->

                val idColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media._ID
                )
                val titleColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media.TITLE
                )
                val artistColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media.ARTIST
                )
                val albumColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media.ALBUM
                )
                val durationColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media.DURATION
                )

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)

                    val uri = ContentUris.withAppendedId(
                        collection,
                        id
                    ).toString()

                    found.add(
                        Track(
                            id = id.toString(),
                            title = cursor.getString(titleColumn)
                                ?: "Unknown title",
                            artist = cursor.getString(artistColumn)
                                ?.takeIf { it != "<unknown>" }
                                ?: "Unknown artist",
                            album = cursor.getString(albumColumn)
                                ?.takeIf { it != "<unknown>" }
                                ?: "Unknown album",
                            uri = uri,
                            duration = cursor.getLong(durationColumn)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Permission or MediaStore error
        }

        tracks = found
        loading = false
    }

    fun play(track: Track) {
        val p = player ?: return

        val index = tracks.indexOfFirst { it.id == track.id }
        if (index == -1) return

        val items = tracks.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id)
                .setUri(song.uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .build()
                )
                .build()
        }

        p.setMediaItems(items, index, 0L)
        p.shuffleModeEnabled = shuffle
        p.repeatMode = repeat
        p.prepare()
        p.play()
    }

    fun toggle() {
        player?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    fun next() {
        player?.seekToNextMediaItem()
    }

    fun previous() {
        player?.seekToPreviousMediaItem()
    }

    fun seek(fraction: Float) {
        player?.let {
            if (it.duration > 0) {
                val safe = fraction.coerceIn(0f, 1f)
                it.seekTo((it.duration * safe).toLong())
            }
        }
    }

    fun progress(): Float {
        val p = player ?: return 0f

        return if (p.duration > 0) {
            (p.currentPosition.toFloat() / p.duration)
                .coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    fun toggleShuffle() {
        shuffle = !shuffle
        player?.shuffleModeEnabled = shuffle
    }

    fun toggleRepeat() {
        cycleRepeat()
    }

    fun cycleRepeat() {
        repeat = when (repeat) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }

        player?.repeatMode = repeat
    }

    fun toggleFavourite(id: String) {
        favourites = if (id in favourites) {
            favourites - id
        } else {
            favourites + id
        }

        prefs.edit()
            .putStringSet("fav", favourites.toSet())
            .apply()
    }

    override fun onCleared() {
        timer.removeCallbacks(stopPlayback)
        MediaController.releaseFuture(future)
        super.onCleared()
    }
}
