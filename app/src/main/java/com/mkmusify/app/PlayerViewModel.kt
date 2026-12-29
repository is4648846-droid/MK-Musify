
package com.mkmusify.app

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken

class PlayerViewModel(app: Application) : AndroidViewModel(app) {

    var current by mutableStateOf<Track?>(null)
        private set

    var playing by mutableStateOf(false)
        private set

    private val prefs =
        app.getSharedPreferences("library", Context.MODE_PRIVATE)

    var favourites by mutableStateOf(
        prefs.getStringSet("fav", emptySet())!!.toSet()
    )
        private set

    private var player: MediaController? = null

    private var activeCatalogTrack: Track? = null
    private var jamendoQueue: List<JamendoTrack> = emptyList()

    private val future = MediaController.Builder(
        app,
        SessionToken(app, ComponentName(app, PlaybackService::class.java))
    ).buildAsync()

    init {
        future.addListener({
            if (future.isCancelled) return@addListener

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
        }, ContextCompat.getMainExecutor(app))
    }

    private fun sync(p: Player) {
        val item = p.currentMediaItem
        val active = activeCatalogTrack

        current = if (
            active != null &&
            item?.mediaId == active.id &&
            p.currentMediaItemIndex in jamendoQueue.indices
        ) {
            val found = jamendoQueue[p.currentMediaItemIndex]

            active.copy(
                title = found.title,
                artist = found.artist,
                album = "Jamendo Music",
                res = null
            )
        } else {
            catalog.find { it.id == item?.mediaId }
        }

        playing = p.isPlaying
    }

    fun play(track: Track) {
        if (track.res != null) {
            playLocal(track)
            return
        }

        JamendoApi.search(track.title, track.artist) { result ->
            result.onSuccess { tracks ->
                if (tracks.isEmpty()) {
                    showMessage("এই গানের অডিও পাওয়া যায়নি")
                    return@onSuccess
                }

                val p = player
                if (p == null) {
                    showMessage("Player এখনো প্রস্তুত নয়")
                    return@onSuccess
                }

                activeCatalogTrack = track
                jamendoQueue = tracks

                val items = tracks.map { song ->
                    MediaItem.Builder()
                        .setMediaId(track.id)
                        .setUri(song.audioUrl)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(song.title)
                                .setArtist(song.artist)
                                .setAlbumTitle("Jamendo Music")
                                .build()
                        )
                        .build()
                }

                p.setMediaItems(items, 0, 0L)
                p.repeatMode = Player.REPEAT_MODE_ALL
                p.prepare()
                p.play()
            }.onFailure {
                showMessage("গান খুঁজতে সমস্যা হয়েছে। Internet চেক করো।")
            }
        }
    }

    private fun playLocal(track: Track) {
        val p = player ?: return
        val playableTracks = catalog.filter { it.res != null }

        val index = playableTracks.indexOfFirst {
            it.id == track.id
        }

        if (index == -1) return

        activeCatalogTrack = null
        jamendoQueue = emptyList()

        val pkg = getApplication<Application>().packageName

        val items = playableTracks.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id)
                .setUri("android.resource://$pkg/${song.res}")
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
        p.repeatMode = Player.REPEAT_MODE_ALL
        p.prepare()
        p.play()
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            getApplication(),
            message,
            Toast.LENGTH_SHORT
        ).show()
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
                it.seekTo((it.duration * fraction).toLong())
            }
        }
    }

    fun progress(): Float =
        player?.let {
            if (it.duration > 0) {
                it.currentPosition.toFloat() / it.duration
            } else 0f
        } ?: 0f

    fun toggleFavourite(id: String) {
        favourites =
            if (id in favourites) favourites - id
            else favourites + id

        prefs.edit()
            .putStringSet("fav", favourites)
            .apply()
    }

    override fun onCleared() {
        MediaController.releaseFuture(future)
    }
}
