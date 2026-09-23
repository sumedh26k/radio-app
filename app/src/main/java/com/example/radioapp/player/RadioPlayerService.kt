package com.example.radioapp.player

import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class RadioPlayerService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val renderersFactory = androidx.media3.exoplayer.DefaultRenderersFactory(this)
            .setEnableDecoderFallback(true)

        val loadControl = androidx.media3.exoplayer.DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                32000, // Min buffer 32s
                64000, // Max buffer 64s
                2500,  // Min buffer to start playback
                5000   // Min buffer to resume playback after rebuffer
            ).build()

        val dataSourceFactory = androidx.media3.datasource.DefaultDataSource.Factory(this)
        
        val customMediaSourceFactory = object : androidx.media3.exoplayer.source.MediaSource.Factory {
            private val hlsFactory = androidx.media3.exoplayer.hls.HlsMediaSource.Factory(dataSourceFactory)
            private val progressiveFactory = androidx.media3.exoplayer.source.ProgressiveMediaSource.Factory(dataSourceFactory)

            @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
            override fun setDrmSessionManagerProvider(drmSessionManagerProvider: androidx.media3.exoplayer.drm.DrmSessionManagerProvider): androidx.media3.exoplayer.source.MediaSource.Factory {
                hlsFactory.setDrmSessionManagerProvider(drmSessionManagerProvider)
                progressiveFactory.setDrmSessionManagerProvider(drmSessionManagerProvider)
                return this
            }

            @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
            override fun setLoadErrorHandlingPolicy(loadErrorHandlingPolicy: androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy): androidx.media3.exoplayer.source.MediaSource.Factory {
                hlsFactory.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
                progressiveFactory.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
                return this
            }

            @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
            override fun getSupportedTypes(): IntArray {
                return intArrayOf(C.TYPE_HLS, C.TYPE_OTHER)
            }

            @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
            override fun createMediaSource(mediaItem: androidx.media3.common.MediaItem): androidx.media3.exoplayer.source.MediaSource {
                val uri = mediaItem.localConfiguration?.uri ?: android.net.Uri.EMPTY
                val type = androidx.media3.common.util.Util.inferContentType(uri)
                return if (type == C.TYPE_HLS) {
                    hlsFactory.createMediaSource(mediaItem)
                } else {
                    progressiveFactory.createMediaSource(mediaItem)
                }
            }
        }

        exoPlayer = ExoPlayer.Builder(this, renderersFactory)
            .setMediaSourceFactory(customMediaSourceFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
            
        mediaSession = MediaSession.Builder(this, exoPlayer!!)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
