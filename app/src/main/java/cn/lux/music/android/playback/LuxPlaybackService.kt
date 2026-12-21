@file:Suppress("TooManyFunctions")

package cn.lux.music.android.playback

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ShuffleOrder
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import cn.lux.music.android.LuxApplication
import cn.lux.music.android.data.media.LuxBitmapLoader
import cn.lux.music.android.domain.model.PlayMode
import cn.lux.music.android.domain.model.QueueEntry
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private const val EXTRA_TRACK_ID = "lux_track_id"
private const val END_THRESHOLD_MS = 200L

internal fun QueueEntry.toMediaItem(): MediaItem {
    val extras = Bundle().apply { putString(EXTRA_TRACK_ID, track.id) }
    val metadata =
        MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artist)
            .setAlbumTitle(track.album)
            .setArtworkUri(track.coverUri?.let(Uri::parse))
            .setExtras(extras)
            .build()
    val builder = MediaItem.Builder().setMediaId(entryId).setMediaMetadata(metadata)
    track.mediaUri?.let { uriStr ->
        val parsed = Uri.parse(uriStr)
        builder.setUri(parsed)
        builder.setRequestMetadata(MediaItem.RequestMetadata.Builder().setMediaUri(parsed).build())
    }
    return builder.build()
}

@UnstableApi
class LuxPlaybackService : MediaSessionService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaSession: MediaSession? = null
    private var appliedShuffleKey: Pair<List<String>, List<Int>>? = null

    override fun onCreate() {
        super.onCreate()
        val container = (application as LuxApplication).container
        val audioAttributes =
            AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .setUsage(C.USAGE_MEDIA)
                .build()
        val player =
            ExoPlayer.Builder(this)
                .setAudioAttributes(audioAttributes, true)
                .setHandleAudioBecomingNoisy(true)
                .build()
        val forwardingPlayer = LuxForwardingPlayer(player, container.playQueueEngine)
        player.addListener(createPlayerListener(player, forwardingPlayer))
        mediaSession =
            MediaSession.Builder(this, forwardingPlayer)
                .setBitmapLoader(LuxBitmapLoader(this))
                .setCallback(LuxSessionCallback())
                .build()

        serviceScope.launch {
            container.playbackController.restoreLastSessionIfIdle()
        }
        serviceScope.launch {
            container.playbackController.modeState.collectLatest { (mode, order) ->
                forwardingPlayer.playMode = mode
                forwardingPlayer.shuffleOrder = order
                player.pauseAtEndOfMediaItems = (mode == PlayMode.SINGLE_STOP)
                player.repeatMode =
                    when (mode) {
                        PlayMode.LIST_LOOP, PlayMode.RANDOM -> Player.REPEAT_MODE_ALL
                        PlayMode.SINGLE_LOOP -> Player.REPEAT_MODE_ONE
                        PlayMode.LIST_ORDER, PlayMode.SINGLE_STOP -> Player.REPEAT_MODE_OFF
                    }
                player.shuffleModeEnabled = mode == PlayMode.RANDOM
                applyShuffleOrderIfNeeded(player, mode, order)
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        serviceScope.cancel()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        appliedShuffleKey = null
        super.onDestroy()
    }

    private fun createPlayerListener(
        exoPlayer: ExoPlayer,
        forwardingPlayer: LuxForwardingPlayer,
    ): Player.Listener = object : Player.Listener {
        override fun onEvents(
            player: Player,
            events: Player.Events,
        ) {
            if (events.contains(Player.EVENT_TIMELINE_CHANGED)) {
                applyShuffleOrderIfNeeded(
                    exoPlayer,
                    forwardingPlayer.playMode,
                    forwardingPlayer.shuffleOrder,
                )
            }
            val stateOrPlayingChanged =
                events.contains(Player.EVENT_IS_PLAYING_CHANGED) ||
                    events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED)
            val nearEnd =
                player.playbackState == Player.STATE_READY &&
                    player.duration > 0L &&
                    player.currentPosition > 0L &&
                    player.currentPosition >= player.duration - END_THRESHOLD_MS
            val endedOrNearEnd = player.playbackState == Player.STATE_ENDED || nearEnd
            val stoppedUnsuppressed =
                !player.isPlaying &&
                    player.playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_NONE
            if (stateOrPlayingChanged && forwardingPlayer.playMode == PlayMode.SINGLE_STOP) {
                if (stoppedUnsuppressed && endedOrNearEnd) {
                    val idx = player.currentMediaItemIndex
                    if (idx in 0 until player.mediaItemCount) {
                        player.pause()
                        player.seekTo(idx, 0L)
                    }
                }
            }
        }
    }

    private fun applyShuffleOrderIfNeeded(
        player: ExoPlayer,
        mode: PlayMode,
        order: List<Int>,
    ) {
        if (mode == PlayMode.RANDOM && order.size == player.mediaItemCount && order.isNotEmpty()) {
            val key = List(player.mediaItemCount) { i -> player.getMediaItemAt(i).mediaId } to order
            if (key != appliedShuffleKey) {
                appliedShuffleKey = key
                player.setShuffleOrder(LuxShuffleOrder(order.toIntArray()))
            }
        } else if (mode != PlayMode.RANDOM) {
            appliedShuffleKey = null
        }
    }

    private class LuxShuffleOrder(
        private val order: IntArray,
    ) : ShuffleOrder {
        private val indexInShuffled =
            IntArray(order.size) { -1 }.apply {
                for (i in order.indices) {
                    val itemIdx = order[i]
                    if (itemIdx in indices) this[itemIdx] = i
                }
            }

        override fun getLength(): Int = order.size

        override fun getFirstIndex(): Int = if (order.isNotEmpty()) order[0] else C.INDEX_UNSET

        override fun getLastIndex(): Int = if (order.isNotEmpty()) order[order.lastIndex] else C.INDEX_UNSET

        override fun getNextIndex(index: Int): Int {
            val pos = indexInShuffled.getOrElse(index) { -1 }
            return if (pos >= 0 && pos + 1 < order.size) order[pos + 1] else C.INDEX_UNSET
        }

        override fun getPreviousIndex(index: Int): Int {
            val pos = indexInShuffled.getOrElse(index) { -1 }
            return if (pos - 1 >= 0 && pos - 1 < order.size) order[pos - 1] else C.INDEX_UNSET
        }

        override fun cloneAndInsert(
            insertionIndex: Int,
            insertionCount: Int,
        ): ShuffleOrder {
            val shifted = IntArray(order.size + insertionCount)
            for (i in order.indices) {
                val value = order[i]
                shifted[i] = if (value >= insertionIndex) value + insertionCount else value
            }
            for (j in 0 until insertionCount) {
                shifted[order.size + j] = insertionIndex + j
            }
            return LuxShuffleOrder(shifted)
        }

        override fun cloneAndRemove(
            indexFrom: Int,
            indexToExclusive: Int,
        ): ShuffleOrder {
            val removedCount = indexToExclusive - indexFrom
            val updated = ArrayList<Int>(order.size)
            for (value in order) {
                if (value !in indexFrom until indexToExclusive) {
                    updated.add(if (value >= indexToExclusive) value - removedCount else value)
                }
            }
            return LuxShuffleOrder(updated.toIntArray())
        }

        override fun cloneAndClear(): ShuffleOrder = LuxShuffleOrder(IntArray(0))
    }

    private class LuxSessionCallback : MediaSession.Callback {
        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>,
        ): ListenableFuture<MutableList<MediaItem>> {
            val resolved =
                mediaItems.map { item ->
                    val uri = item.localConfiguration?.uri ?: item.requestMetadata.mediaUri
                    if (uri != null) item.buildUpon().setUri(uri).build() else item
                }.toMutableList()
            return Futures.immediateFuture(resolved)
        }
    }

    private class LuxForwardingPlayer(
        private val player: ExoPlayer,
        private val queueEngine: PlayQueueEngine,
    ) : ForwardingPlayer(player) {
        var playMode: PlayMode = PlayMode.LIST_LOOP
        var shuffleOrder: List<Int> = emptyList()

        override fun getAvailableCommands(): Player.Commands = super.getAvailableCommands().buildUpon()
            .remove(COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            .remove(COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
            .apply {
                if (mediaItemCount > 0) {
                    add(COMMAND_SEEK_TO_NEXT)
                    add(COMMAND_SEEK_TO_PREVIOUS)
                }
            }
            .build()

        override fun isCommandAvailable(command: Int): Boolean = when (command) {
            COMMAND_SEEK_TO_NEXT, COMMAND_SEEK_TO_PREVIOUS -> mediaItemCount > 0
            COMMAND_SEEK_TO_NEXT_MEDIA_ITEM, COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> false
            else -> super.isCommandAvailable(command)
        }

        override fun seekToNext() {
            val next =
                queueEngine.nextIndex(
                    queueSize = mediaItemCount,
                    currentIndex = currentMediaItemIndex,
                    mode = playMode,
                    shuffleOrder = shuffleOrder,
                    manualSkip = true,
                )
            if (next != null) {
                player.seekToDefaultPosition(next)
                player.prepare()
                player.play()
            }
        }

        override fun seekToPrevious() {
            val prev =
                queueEngine.prevIndex(
                    queueSize = mediaItemCount,
                    currentIndex = currentMediaItemIndex,
                    mode = playMode,
                    shuffleOrder = shuffleOrder,
                )
            if (prev != null) {
                player.seekToDefaultPosition(prev)
                player.prepare()
                player.play()
            }
        }
    }
}
