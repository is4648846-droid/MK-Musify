package com.mkmusify.app

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.provider.MediaStore
import androidx.compose.runtime.*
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

    var shuffle by mutableStateOf(false)
        private set

    var repeat by mutableIntStateOf(Player.REPEAT_MODE_OFF)
        private set

    private val prefs =
        app.getSharedPreferences("vanta_library", Context.MODE_PRIVATE)

    var favourites by mutableStateOf(
        prefs.getStringSet("fav", emptySet())?.toSet() ?: emptySet()
    )
        private set

    private var player: MediaController? = null

    private val future = MediaController.Builder(
        app,
        SessionToken(app, ComponentName(app, PlaybackService::class.java))
    ).buildAsync()

    init {
        future.addListener({
            runCatching {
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
            }
        }, ContextCompat.getMainExecutor(app))
    }

    fun scanDeviceAudio() {
        val resolver = getApplication<Application>().contentResolver
        val found = mutableListOf<Track>()

        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        runCatching {
            resolver.query(
                collection,
                projection,
                selection,
                null,
                "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
            )?.use { cursor ->

                val idColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val uri = MediaStore.Audio.Media
                        .getContentUri(MediaStore.VOLUME_EXTERNAL)
                        .buildUpon()
                        .appendPath(id.toString())
                        .build()
                        .toString()

                    found.add(
                        Track(
                            id = uri,
                            title = cursor.getString(titleColumn) ?: "Unknown title",
                            artist = cursor.getString(artistColumn)
                                ?.takeIf { it != "<unknown>" } ?: "Unknown artist",
                            album = cursor.getString(albumColumn)
                                ?.takeIf { it != "<unknown>" } ?: "Unknown album",
                            uri = uri,
                            duration = cursor.getLong(durationColumn)
                        )
                    )
                }
            }
        }

        tracks = found
    }

    fun play(track: Track) {
        val p = player ?: return
        if (tracks.isEmpty()) return

        val index = tracks.indexOfFirst { it.id == track.id }
        if (index < 0) return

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

    private fun sync(p: Player) {
        current = tracks.find {
            it.id == p.currentMediaItem?.mediaId
        }
        playing = p.isPlaying
        shuffle = p.shuffleModeEnabled
        repeat = p.repeatMode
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
                it.seekTo((it.duration * fraction.coerceIn(0f, 1f)).toLong())
            }
        }
    }

    fun progress(): Float {
        val p = player ?: return 0f
        return if (p.duration > 0) {
            (p.currentPosition.toFloat() / p.duration).coerceIn(0f, 1f)
        } else 0f
    }

    fun toggleShuffle() {
        player?.let {
            it.shuffleModeEnabled = !it.shuffleModeEnabled
            shuffle = it.shuffleModeEnabled
        }
    }

    fun cycleRepeat() {
        player?.let {
            repeat = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
            it.repeatMode = repeat
        }
    }

    fun toggleFavourite(id: String) {
        favourites = if (id in favourites) {
            favourites - id
        } else {
            favourites + id
        }

        prefs.edit().putStringSet("fav", favourites).apply()
    }

    override fun onCleared() {
        MediaController.releaseFuture(future)
    }
}
