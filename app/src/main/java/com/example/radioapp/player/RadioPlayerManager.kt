package com.example.radioapp.player

import android.util.Log

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.radioapp.data.models.RadioStation
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RadioPlayerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private var pendingMediaItems: List<MediaItem>? = null
    private var pendingIndex: Int = 0

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentStation = MutableStateFlow<RadioStation?>(null)
    val currentStation: StateFlow<RadioStation?> = _currentStation.asStateFlow()

    private val _hasNext = MutableStateFlow(false)
    val hasNext: StateFlow<Boolean> = _hasNext.asStateFlow()

    private val _hasPrevious = MutableStateFlow(false)
    val hasPrevious: StateFlow<Boolean> = _hasPrevious.asStateFlow()

    private val _isQueueActive = MutableStateFlow(false)
    val isQueueActive: StateFlow<Boolean> = _isQueueActive.asStateFlow()


    private var currentPlaylist: List<RadioStation> = emptyList()

    init {
        initializeController()
    }

    private fun initializeController() {
        Log.d("RadioPlayerManager", "initializeController called")
        val sessionToken = SessionToken(context, ComponentName(context, RadioPlayerService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture?.addListener(
            {
                try {
                    controller = controllerFuture?.get()
                    Log.d("RadioPlayerManager", "Controller initialized: $controller")
                    controller?.addListener(
                    object : Player.Listener {
                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            _isPlaying.value = isPlaying
                        }
                        
                        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                            super.onPlayerError(error)
                            Log.e("RadioPlayerManager", "ExoPlayer error: ${error.message}", error)
                        }

                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            super.onMediaItemTransition(mediaItem, reason)
                            mediaItem?.mediaId?.let { mediaId ->
                                val station = currentPlaylist.find { it.stationuuid == mediaId || (it.url_resolved ?: it.url) == mediaId }
                                if (station != null) {
                                    _currentStation.value = station
                                }
                            }
                            updateNextPrevState()
                        }
                        
                        override fun onAvailableCommandsChanged(availableCommands: Player.Commands) {
                            super.onAvailableCommandsChanged(availableCommands)
                            updateNextPrevState()
                        }
                    }
                )
                pendingMediaItems?.let { items ->
                    Log.d("RadioPlayerManager", "Playing pending items: ${items.size}")
                    controller?.setMediaItems(items, pendingIndex, 0)
                    controller?.prepare()
                    controller?.play()
                    pendingMediaItems = null
                }
            } catch (e: Exception) {
                Log.e("RadioPlayerManager", "Failed to initialize controller", e)
            }
            },
            MoreExecutors.directExecutor()
        )
    }

    private fun updateNextPrevState() {
        _hasNext.value = controller?.hasNextMediaItem() == true
        _hasPrevious.value = controller?.hasPreviousMediaItem() == true
    }

    fun playStation(station: RadioStation) {
        playList(listOf(station), 0)
    }

    fun playList(stations: List<RadioStation>, initialIndex: Int) {
        Log.d("RadioPlayerManager", "playList called with ${stations.size} stations, index: $initialIndex")
        val targetStation = stations.getOrNull(initialIndex)
        currentPlaylist = stations
        _isQueueActive.value = stations.size > 1
        
        val mediaItems = stations.mapNotNull { station ->
            val streamUrl = station.url_resolved?.takeIf { it.isNotBlank() } ?: station.url?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val mediaMetadata = MediaMetadata.Builder()
                .setTitle(station.name)
                .setArtist(station.tags)
                .setArtworkUri(if (!station.favicon.isNullOrEmpty()) android.net.Uri.parse(station.favicon) else null)
                .build()

            val id = station.stationuuid?.takeIf { it.isNotBlank() } ?: streamUrl

            MediaItem.Builder()
                .setMediaId(id)
                .setUri(streamUrl)
                .setMediaMetadata(mediaMetadata)
                .build()
        }

        if (mediaItems.isEmpty()) return

        var safeIndex = 0
        if (targetStation != null) {
            val targetStreamUrl = targetStation.url_resolved?.takeIf { it.isNotBlank() } ?: targetStation.url?.takeIf { it.isNotBlank() }
            val targetId = targetStation.stationuuid?.takeIf { it.isNotBlank() } ?: targetStreamUrl
            val foundIndex = mediaItems.indexOfFirst { it.mediaId == targetId }
            if (foundIndex >= 0) safeIndex = foundIndex
        }
        
        _currentStation.value = targetStation ?: stations.first()
        
        if (controller == null) {
            Log.d("RadioPlayerManager", "Controller is null, adding to pending items")
            pendingMediaItems = mediaItems
            pendingIndex = safeIndex
        } else {
            Log.d("RadioPlayerManager", "Playing ${mediaItems.size} items at index $safeIndex")
            controller?.setMediaItems(mediaItems, safeIndex, 0)
            controller?.prepare()
            controller?.play()
        }
    }

    fun playPause() {
        controller?.let {
            if (it.playbackState == Player.STATE_IDLE || it.playbackState == Player.STATE_ENDED) {
                it.prepare()
            }
            if (it.isPlaying) {
                it.pause()
            } else {
                it.play()
            }
        }
    }

    fun skipToNext() {
        controller?.seekToNextMediaItem()
    }

    fun skipToPrevious() {
        controller?.seekToPreviousMediaItem()
    }

    fun stop() {
        controller?.stop()
        _currentStation.value = null
        currentPlaylist = emptyList()
        updateNextPrevState()
    }
}
