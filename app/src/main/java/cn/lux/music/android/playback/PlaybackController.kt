package cn.lux.music.android.playback

import android.content.ComponentName
import android.content.Context
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import cn.lux.music.android.data.db.toRestoreSnapshot
import cn.lux.music.android.data.media.MediaStoreScanner
import cn.lux.music.android.data.repository.PlaybackSnapshotStore
import cn.lux.music.android.domain.model.LyricDocument
import cn.lux.music.android.domain.model.PlayMode
import cn.lux.music.android.domain.model.PlaybackAction
import cn.lux.music.android.domain.model.PlaybackUiState
import cn.lux.music.android.domain.model.QueueEntry
import cn.lux.music.android.domain.model.SystemPlaylistId
import cn.lux.music.android.domain.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ExecutionException
import kotlin.coroutines.resume

private const val TICK_INTERVAL_MS = 200L
private const val SNAPSHOT_TICK_INTERVAL = 25

@OptIn(UnstableApi::class)
class PlaybackController(
    private val context: Context,
    private val playQueueEngine: PlayQueueEngine,
    private val snapshotStore: PlaybackSnapshotStore,
    private val mediaStoreScanner: MediaStoreScanner,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val controllerMutex = Mutex()
    private val restoreMutex = Mutex()
    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    internal val modeState = MutableStateFlow(PlayMode.LIST_LOOP to emptyList<Int>())
    private var mediaController: MediaController? = null
    private var tickerJob: Job? = null
    private var lyricJob: Job? = null
    private var restoreCompleted = false
    private var userInitiatedPlayback = false
    private var lastRecordedEntryId: String? = null

    private val playerListener =
        object : Player.Listener {
            override fun onEvents(
                player: Player,
                events: Player.Events,
            ) {
                if (events.contains(Player.EVENT_PLAYER_ERROR)) {
                    val message = player.playerError?.localizedMessage ?: "播放失败"
                    _state.update { it.copy(isPlaying = false, playbackError = message) }
                    tickerJob?.cancel()
                    return
                }
                val transitionIdx =
                    if (events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)) player.currentMediaItemIndex else -1
                if (transitionIdx in _state.value.queue.indices && transitionIdx != _state.value.currentIndex) {
                    val entry = _state.value.queue[transitionIdx]
                    val track = entry.track
                    val dur = player.duration.takeIf { it > 0L } ?: track.durationMs
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    _state.update {
                        it.copy(currentIndex = transitionIdx, positionMs = pos, durationMs = dur, playbackError = null)
                    }
                    loadLyricsFor(track)
                    if (restoreCompleted) {
                        val shouldRecord = entry.entryId != lastRecordedEntryId
                        if (shouldRecord) lastRecordedEntryId = entry.entryId
                        scope.launch {
                            if (shouldRecord) snapshotStore.recordPlayHistory(track)
                            snapshotStore.savePlaybackSnapshot(_state.value.toRestoreSnapshot())
                        }
                    }
                }
                if (
                    !events.contains(Player.EVENT_IS_PLAYING_CHANGED) &&
                    !events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED)
                ) {
                    return
                }
                val playing = player.isPlaying
                val dur = player.duration.takeIf { it > 0L } ?: _state.value.currentTrack?.durationMs ?: 0L
                val pos = player.currentPosition.coerceAtLeast(0L)
                _state.update {
                    val lineIdx = LyricParser.findActiveLineIndex(it.lyrics.lines, pos, it.lyrics.offsetMs)
                    it.copy(isPlaying = playing, durationMs = dur, positionMs = pos, activeLyricIndex = lineIdx)
                }
                tickerJob?.cancel()
                if (!playing) {
                    if (restoreCompleted) {
                        scope.launch { snapshotStore.savePlaybackSnapshot(_state.value.toRestoreSnapshot()) }
                    }
                } else {
                    tickerJob =
                        scope.launch {
                            var ticks = 0
                            while (isActive) {
                                delay(TICK_INTERVAL_MS)
                                val active = mediaController ?: continue
                                val tickPos = active.currentPosition.coerceAtLeast(0L)
                                val tickDur = active.duration.takeIf { it > 0L } ?: _state.value.durationMs
                                _state.update {
                                    val line =
                                        LyricParser.findActiveLineIndex(it.lyrics.lines, tickPos, it.lyrics.offsetMs)
                                    it.copy(positionMs = tickPos, durationMs = tickDur, activeLyricIndex = line)
                                }
                                ticks = (ticks + 1) % SNAPSHOT_TICK_INTERVAL
                                if (ticks == 0 && restoreCompleted) {
                                    snapshotStore.savePlaybackSnapshot(_state.value.toRestoreSnapshot())
                                }
                            }
                        }
                }
            }
        }

    fun dispatch(action: PlaybackAction) {
        if (action == PlaybackAction.ClearError) {
            _state.update { it.copy(playbackError = null) }
            return
        }
        scope.launch {
            val controller = ensureController() ?: return@launch
            when (action) {
                is PlaybackAction.PlayQueue,
                is PlaybackAction.SelectQueueIndex,
                is PlaybackAction.MoveQueueItem,
                PlaybackAction.ClearTempQueue,
                PlaybackAction.PlayNext,
                PlaybackAction.PlayPrevious,
                -> applyQueueStartOrToggle(action, controller)
                is PlaybackAction.EnqueueLast,
                is PlaybackAction.EnqueueNext,
                is PlaybackAction.RemoveFromQueue,
                -> mutateQueue(action, controller)
                PlaybackAction.TogglePlayPause -> {
                    val cur = _state.value
                    _state.update { it.copy(playbackError = null) }
                    if (controller.isPlaying) {
                        controller.pause()
                    } else if (cur.queue.isEmpty()) {
                        Unit
                    } else if (controller.mediaItemCount == 0) {
                        syncPlayerQueue(controller, cur.queue, cur.currentIndex, cur.positionMs, true)
                    } else {
                        if (controller.playbackState == Player.STATE_ENDED) {
                            controller.seekToDefaultPosition(cur.currentIndex.coerceAtLeast(0))
                        }
                        controller.prepare()
                        controller.play()
                    }
                }
                is PlaybackAction.SeekTo -> {
                    val clamped = action.positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
                    controller.seekTo(clamped)
                    _state.update {
                        val line = LyricParser.findActiveLineIndex(it.lyrics.lines, clamped, it.lyrics.offsetMs)
                        it.copy(positionMs = clamped, activeLyricIndex = line)
                    }
                }
                PlaybackAction.CyclePlayMode -> {
                    val cur = _state.value
                    val mode = cur.playMode.next()
                    _state.update { it.copy(playMode = mode) }
                    val order =
                        playQueueEngine
                            .buildShuffleOrder(cur.queue.size, cur.currentIndex)
                            .takeIf { mode == PlayMode.RANDOM }
                            .orEmpty()
                    modeState.value = mode to order
                }
                else -> Unit
            }
            if (restoreCompleted) snapshotStore.savePlaybackSnapshot(_state.value.toRestoreSnapshot())
        }
    }

    suspend fun restoreLastSessionIfIdle() {
        restoreMutex.withLock {
            if (restoreCompleted || userInitiatedPlayback || _state.value.queue.isNotEmpty()) return@withLock
            val snapshot = snapshotStore.loadPlaybackSnapshot()
            if (snapshot != null && snapshot.entries.isNotEmpty()) {
                val controller = ensureController()
                controllerMutex.withLock {
                    if (!userInitiatedPlayback && _state.value.queue.isEmpty()) {
                        val safeIndex = snapshot.currentIndex.coerceIn(0, snapshot.entries.lastIndex)
                        val currentTrack = snapshot.entries[safeIndex].track
                        _state.update {
                            it.copy(
                                queue = snapshot.entries,
                                currentIndex = safeIndex,
                                sourceListId = snapshot.sourceListId,
                                sourceListName = snapshot.sourceListName,
                                positionMs = snapshot.positionMs,
                                durationMs = currentTrack.durationMs,
                                playMode = snapshot.playMode,
                                isRestored = true,
                            )
                        }
                        if (controller != null) {
                            syncPlayerQueue(controller, snapshot.entries, safeIndex, snapshot.positionMs, false)
                        }
                        loadLyricsFor(currentTrack)
                    }
                }
            }
            restoreCompleted = true
        }
    }

    fun reloadTrackLyrics(
        trackId: String,
        lyricUri: String,
    ) {
        _state.update { current ->
            val updatedQueue =
                current.queue.map { entry ->
                    if (entry.track.id == trackId) {
                        entry.copy(track = entry.track.copy(lyricUri = lyricUri))
                    } else {
                        entry
                    }
                }
            current.copy(queue = updatedQueue)
        }
        val currentTrack = _state.value.currentTrack
        if (currentTrack?.id == trackId) loadLyricsFor(currentTrack)
    }

    fun release() {
        tickerJob?.cancel()
        lyricJob?.cancel()
        mediaController?.removeListener(playerListener)
        mediaController?.release()
        mediaController = null
    }

    private suspend fun ensureController(): MediaController? = controllerMutex.withLock {
        val existing = mediaController
        if (existing != null) return@withLock existing
        val token = SessionToken(context, ComponentName(context, LuxPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        val controller =
            suspendCancellableCoroutine<MediaController?> { cont ->
                future.addListener(
                    {
                        val resolved =
                            try {
                                future.get()
                            } catch (_: ExecutionException) {
                                null
                            } catch (_: InterruptedException) {
                                null
                            }
                        cont.resume(resolved)
                    },
                    ContextCompat.getMainExecutor(context),
                )
            }
        controller?.addListener(playerListener)
        mediaController = controller
        controller
    }

    private fun applyQueueStartOrToggle(action: PlaybackAction, controller: MediaController) {
        userInitiatedPlayback = true
        var switchedEntry: QueueEntry? = null
        when (action) {
            is PlaybackAction.PlayQueue -> {
                val (entries, idx) = playQueueEngine.replaceQueue(action.tracks, action.startIndex)
                val entry = entries.getOrNull(idx)
                _state.update {
                    it.copy(
                        queue = entries,
                        currentIndex = idx,
                        sourceListId = action.listId,
                        sourceListName = action.listName,
                        positionMs = 0L,
                        isRestored = false,
                        durationMs = entry?.track?.durationMs ?: 0L,
                        playbackError = null,
                    )
                }
                syncPlayerQueue(controller, entries, idx, 0L, entries.isNotEmpty())
                loadLyricsFor(entry?.track)
                switchedEntry = entry
            }
            is PlaybackAction.SelectQueueIndex -> {
                val entry = _state.value.queue.getOrNull(action.index) ?: return
                _state.update {
                    it.copy(
                        currentIndex = action.index,
                        positionMs = 0L,
                        durationMs = entry.track.durationMs,
                        playbackError = null,
                    )
                }
                controller.seekToDefaultPosition(action.index)
                controller.prepare()
                controller.play()
                loadLyricsFor(entry.track)
                switchedEntry = entry
            }
            is PlaybackAction.MoveQueueItem -> {
                val cur = _state.value
                val (newQueue, newIdx) =
                    playQueueEngine.move(cur.queue, cur.currentIndex, action.fromIndex, action.toIndex)
                if (newQueue == cur.queue) return
                _state.update {
                    it.copy(
                        queue = newQueue,
                        currentIndex = newIdx,
                        sourceListId = SystemPlaylistId.TEMP,
                        sourceListName = null,
                    )
                }
                controller.moveMediaItem(action.fromIndex, action.toIndex)
                val mode = cur.playMode
                val order = playQueueEngine.buildShuffleOrder(newQueue.size, newIdx).takeIf { mode == PlayMode.RANDOM }
                modeState.value = mode to order.orEmpty()
            }
            PlaybackAction.ClearTempQueue -> {
                lyricJob?.cancel()
                lastRecordedEntryId = null
                _state.update { PlaybackUiState(playMode = it.playMode) }
                syncPlayerQueue(controller, emptyList(), -1, 0L, false)
            }
            PlaybackAction.PlayNext, PlaybackAction.PlayPrevious -> {
                _state.update { it.copy(playbackError = null) }
                if (action == PlaybackAction.PlayNext) controller.seekToNext() else controller.seekToPrevious()
            }
            else -> Unit
        }
        if (switchedEntry != null && switchedEntry.entryId != lastRecordedEntryId) {
            lastRecordedEntryId = switchedEntry.entryId
            scope.launch { snapshotStore.recordPlayHistory(switchedEntry.track) }
        }
    }

    private fun mutateQueue(action: PlaybackAction, controller: MediaController) {
        userInitiatedPlayback = true
        val cur = _state.value
        val newQueue: List<QueueEntry>
        val newIdx: Int
        val shouldSwitch: Boolean
        var removeIdx = -1
        var insertPos = -1
        if (action is PlaybackAction.RemoveFromQueue) {
            removeIdx = cur.queue.indexOfFirst { it.entryId == action.entryId }
            if (removeIdx !in cur.queue.indices) return
            val (q, idx) = playQueueEngine.removeAt(cur.queue, cur.currentIndex, removeIdx)
            newQueue = q
            newIdx = idx
            if (newQueue.isEmpty()) {
                lyricJob?.cancel()
                lastRecordedEntryId = null
                _state.update { PlaybackUiState(playMode = it.playMode) }
                controller.removeMediaItem(removeIdx)
                modeState.value = _state.value.playMode to emptyList()
                return
            }
            shouldSwitch = removeIdx == cur.currentIndex
        } else {
            shouldSwitch = cur.queue.isEmpty()
            if (action is PlaybackAction.EnqueueLast) {
                newQueue = playQueueEngine.enqueue(cur.queue, action.track)
                insertPos = newQueue.lastIndex
            } else {
                val enq = action as PlaybackAction.EnqueueNext
                newQueue = playQueueEngine.enqueueNext(cur.queue, cur.currentIndex, enq.track)
                insertPos = (cur.currentIndex + 1).coerceIn(0, newQueue.lastIndex)
            }
            newIdx = if (shouldSwitch) 0 else cur.currentIndex
        }
        val switchedTrack = if (shouldSwitch) newQueue[newIdx].track else null
        _state.update {
            val base =
                it.copy(
                    queue = newQueue,
                    currentIndex = newIdx,
                    sourceListId = SystemPlaylistId.TEMP,
                    sourceListName = null,
                )
            if (switchedTrack != null) {
                base.copy(positionMs = 0L, durationMs = switchedTrack.durationMs, playbackError = null)
            } else {
                base
            }
        }
        if (removeIdx >= 0) {
            controller.removeMediaItem(removeIdx)
            if (shouldSwitch) controller.seekToDefaultPosition(newIdx)
        } else if (shouldSwitch) {
            syncPlayerQueue(controller, newQueue, 0, 0L, true)
        } else {
            controller.addMediaItem(insertPos, newQueue[insertPos].toMediaItem())
        }
        if (switchedTrack != null) {
            loadLyricsFor(switchedTrack)
            val entry = newQueue[newIdx]
            if (entry.entryId != lastRecordedEntryId) {
                lastRecordedEntryId = entry.entryId
                scope.launch { snapshotStore.recordPlayHistory(switchedTrack) }
            }
        }
        val mode = _state.value.playMode
        val order =
            playQueueEngine.buildShuffleOrder(newQueue.size, newIdx)
                .takeIf { mode == PlayMode.RANDOM }.orEmpty()
        modeState.value = mode to order
    }

    private fun syncPlayerQueue(
        controller: MediaController,
        entries: List<QueueEntry>,
        index: Int,
        startPosMs: Long,
        playWhenReady: Boolean,
    ) {
        val mode = _state.value.playMode
        val order =
            if (mode == PlayMode.RANDOM) {
                playQueueEngine.buildShuffleOrder(entries.size, index)
            } else {
                emptyList()
            }
        modeState.value = mode to order
        val items = entries.map(QueueEntry::toMediaItem)
        if (items.isEmpty() || index !in items.indices) {
            controller.clearMediaItems()
            controller.stop()
            return
        }
        controller.setMediaItems(items, index, startPosMs)
        controller.prepare()
        if (playWhenReady) controller.play() else controller.pause()
    }

    private fun loadLyricsFor(track: Track?) {
        lyricJob?.cancel()
        _state.update { it.copy(lyrics = LyricDocument(emptyList()), activeLyricIndex = -1) }
        if (track == null) return
        lyricJob =
            scope.launch {
                val document =
                    withContext(Dispatchers.IO) {
                        val raw = mediaStoreScanner.readLyricsText(track)
                        if (raw.isNullOrBlank()) LyricDocument(emptyList()) else LyricParser.parse(raw)
                    }
                _state.update {
                    val lineIdx = LyricParser.findActiveLineIndex(document.lines, it.positionMs, document.offsetMs)
                    it.copy(lyrics = document, activeLyricIndex = lineIdx)
                }
            }
    }
}
