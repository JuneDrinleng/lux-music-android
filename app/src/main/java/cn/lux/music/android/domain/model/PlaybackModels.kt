package cn.lux.music.android.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class QueueEntry(
    val entryId: String,
    val track: Track,
)

enum class PlayMode {
    LIST_LOOP,
    RANDOM,
    LIST_ORDER,
    SINGLE_LOOP,
    SINGLE_STOP,
    ;

    fun next(): PlayMode = entries[(ordinal + 1) % entries.size]
}

@Immutable
data class PlaybackUiState(
    val queue: List<QueueEntry> = emptyList(),
    val currentIndex: Int = -1,
    val sourceListId: String? = null,
    val sourceListName: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playMode: PlayMode = PlayMode.LIST_LOOP,
    val lyrics: LyricDocument = LyricDocument(emptyList()),
    val activeLyricIndex: Int = -1,
    val isRestored: Boolean = false,
    val playbackError: String? = null,
) {
    val currentEntry: QueueEntry? get() = queue.getOrNull(currentIndex)
    val currentTrack: Track? get() = currentEntry?.track
}

@Immutable
data class PlaybackRestoreSnapshot(
    val entries: List<QueueEntry>,
    val currentIndex: Int,
    val positionMs: Long,
    val playMode: PlayMode,
    val sourceListId: String?,
    val sourceListName: String?,
    val updatedAtMs: Long,
)

sealed interface PlaybackAction {
    data class PlayQueue(
        val tracks: List<Track>,
        val startIndex: Int = 0,
        val listId: String? = null,
        val listName: String? = null,
    ) : PlaybackAction

    data class EnqueueLast(val track: Track) : PlaybackAction

    data class EnqueueNext(val track: Track) : PlaybackAction

    data class RemoveFromQueue(val entryId: String) : PlaybackAction

    data class MoveQueueItem(val fromIndex: Int, val toIndex: Int) : PlaybackAction

    data object ClearTempQueue : PlaybackAction

    data class SelectQueueIndex(val index: Int) : PlaybackAction

    data object TogglePlayPause : PlaybackAction

    data object PlayNext : PlaybackAction

    data object PlayPrevious : PlaybackAction

    data class SeekTo(val positionMs: Long) : PlaybackAction

    data object CyclePlayMode : PlaybackAction

    data object ClearError : PlaybackAction
}

sealed interface LibraryAction {
    data object ScanLocalAudio : LibraryAction

    data class ToggleLike(val track: Track) : LibraryAction

    data class CreatePlaylist(val name: String) : LibraryAction

    data class RenamePlaylist(val playlistId: String, val newName: String) : LibraryAction

    data class DeletePlaylist(val playlistId: String) : LibraryAction

    data class AddTracksToPlaylist(val playlistId: String, val tracks: List<Track>) : LibraryAction

    data class RemoveTrackFromPlaylist(val playlistId: String, val trackId: String) : LibraryAction

    data class ReorderPlaylistTracks(val playlistId: String, val orderedTrackIds: List<String>) : LibraryAction

    data class ImportTrackLrc(val trackId: String, val uri: String) : LibraryAction
}
