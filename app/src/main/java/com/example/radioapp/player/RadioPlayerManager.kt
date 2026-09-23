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
                        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                            _isPlaying.value = playWhenReady
                        }
                        
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            if (playbackState == Player.STATE_ENDED) {
                                _isPlaying.value = false
                            }
                        }
                        
                        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                            super.onPlayerError(error)
                            val currentPos = controller?.currentPosition ?: 0L
                            if (currentPos > 5000L) {
                                // It was playing fine, then failed (e.g. network drop). Reconnect.
                                Log.w("RadioPlayerManager", "Network drop detected. Attempting automatic reconnect.", error)
                                controller?.prepare()
                                controller?.play()
                            } else {
                                // Stream is dead or unplayable from the start.
                                Log.e("RadioPlayerManager", "Stream is dead or unplayable. Skipping to next.", error)
                                if (controller?.hasNextMediaItem() == true) {
                                    controller?.seekToNextMediaItem()
                                    controller?.prepare()
                                    controller?.play()
                                } else {
                                    _isPlaying.value = false
                                }
                            }
                        }

                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            super.onMediaItemTransition(mediaItem, reason)
                            mediaItem?.mediaId?.let { mediaId ->
                                val station = currentPlaylist.find {
                                    val streamUrl = it.url_resolved?.takeIf { url -> url.isNotBlank() } ?: it.url
                                    val expectedId = it.stationuuid?.takeIf { uuid -> uuid.isNotBlank() } ?: streamUrl
                                    expectedId == mediaId
                                }
                                if (station != null) {
                                    _currentStation.value = station
                                } else {
                                    Log.w("RadioPlayerManager", "Station not found for mediaId: $mediaId")
                                }
                            }
                            updateNextPrevState()
                        }
                        
                        override fun onAvailableCommandsChanged(availableCommands: Player.Commands) {
                            super.onAvailableCommandsChanged(availableCommands)
                            updateNextPrevState()
                        }
                        
                        override fun onPlaybackParametersChanged(playbackParameters: androidx.media3.common.PlaybackParameters) {
                            super.onPlaybackParametersChanged(playbackParameters)
                            if (playbackParameters.speed != 1.0f) {
                                Log.w("RadioPlayerManager", "FALLBACK TRIGGERED: ExoPlayer sped up to ${playbackParameters.speed}x. Forcing back to 1.0x and reconnecting.")
                                controller?.playbackParameters = androidx.media3.common.PlaybackParameters(1.0f)
                                controller?.seekToDefaultPosition()
                            }
                        }
                    }
                )
                pendingMediaItems?.let { items ->
                    Log.d("RadioPlayerManager", "Playing pending items: ${items.size}")
                    controller?.setMediaItems(items, pendingIndex, androidx.media3.common.C.TIME_UNSET)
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
            controller?.setMediaItems(mediaItems, safeIndex, androidx.media3.common.C.TIME_UNSET)
            controller?.prepare()
            controller?.play()
        }
    }

    fun playPause() {
        controller?.let {
            Log.d("RadioPlayerManager", "playPause called. playWhenReady=${it.playWhenReady}, state=${it.playbackState}")
            if (it.playWhenReady) {
                Log.d("RadioPlayerManager", "Pausing and stopping to prevent stale buffer glitches")
                it.pause()
                it.stop()
            } else {
                Log.d("RadioPlayerManager", "Resuming playback. Preparing if needed.")
                if (it.playbackState == Player.STATE_IDLE || it.playbackState == Player.STATE_ENDED) {
                    it.prepare()
                }
                it.play()
            }
        }
    }

    fun skipToNext() {
        controller?.let {
            if (it.hasNextMediaItem()) {
                it.seekToNextMediaItem()
                it.prepare()
                it.play()
            }
        }
    }

    fun skipToPrevious() {
        controller?.let {
            if (it.hasPreviousMediaItem()) {
                it.seekToPreviousMediaItem()
                it.prepare()
                it.play()
            }
        }
    }

    fun stop() {
        controller?.stop()
        _currentStation.value = null
        currentPlaylist = emptyList()
        updateNextPrevState()
    }
}
