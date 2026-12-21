package cn.lux.music.android.playback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cn.lux.music.android.data.media.MediaStoreScanner
import cn.lux.music.android.data.repository.LibraryRepository
import cn.lux.music.android.data.repository.PlaybackSnapshotStore
import cn.lux.music.android.domain.model.LibraryAction
import cn.lux.music.android.domain.model.Playlist
import cn.lux.music.android.domain.model.SystemPlaylistId
import cn.lux.music.android.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MS = 5_000L

class LibraryViewModel(
    private val repository: LibraryRepository,
    private val snapshotStore: PlaybackSnapshotStore,
    private val scanner: MediaStoreScanner,
    private val playbackController: PlaybackController,
) : ViewModel() {
    val playlists: StateFlow<List<Playlist>> =
        repository.observePlaylists()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val likedTrackIds: StateFlow<Set<String>> =
        repository.observePlaylistTracks(SystemPlaylistId.LOVE)
            .map { tracks -> tracks.mapTo(HashSet()) { it.id } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val localTracks: StateFlow<List<Track>> =
        snapshotStore.observeLocalTracks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val recentTracks: StateFlow<List<Track>> =
        repository.observeRecentTracks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    fun observePlaylistTracks(playlistId: String): Flow<List<Track>> = repository.observePlaylistTracks(playlistId)

    fun observeTrackPlaylistIds(trackId: String): Flow<Set<String>> = repository.observeTrackPlaylistIds(trackId)

    fun ensureDefaultPlaylists(
        loveName: String,
        defaultName: String,
    ) {
        viewModelScope.launch {
            repository.ensureDefaultPlaylists(loveName = loveName, defaultName = defaultName)
        }
    }

    fun onAction(action: LibraryAction) {
        viewModelScope.launch {
            when (action) {
                LibraryAction.ScanLocalAudio -> snapshotStore.saveLocalTracks(scanner.scanDeviceAudio())
                is LibraryAction.ToggleLike -> repository.toggleLike(action.track)
                is LibraryAction.CreatePlaylist -> repository.createPlaylist(action.name)
                is LibraryAction.RenamePlaylist -> repository.renamePlaylist(action.playlistId, action.newName)
                is LibraryAction.DeletePlaylist -> repository.deletePlaylist(action.playlistId)
                is LibraryAction.AddTracksToPlaylist ->
                    repository.updatePlaylistTracks(action.playlistId, add = action.tracks)
                is LibraryAction.RemoveTrackFromPlaylist ->
                    repository.updatePlaylistTracks(action.playlistId, removeTrackId = action.trackId)
                is LibraryAction.ReorderPlaylistTracks ->
                    repository.updatePlaylistTracks(action.playlistId, reorderIds = action.orderedTrackIds)
                is LibraryAction.ImportTrackLrc -> {
                    val savedUri = scanner.importLrcFromUri(action.trackId, action.uri)
                    if (savedUri != null) {
                        snapshotStore.updateTrackLyricUri(action.trackId, savedUri)
                        playbackController.reloadTrackLyrics(action.trackId, savedUri)
                    }
                }
            }
        }
    }

    class Factory(
        private val repository: LibraryRepository,
        private val snapshotStore: PlaybackSnapshotStore,
        private val scanner: MediaStoreScanner,
        private val playbackController: PlaybackController,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val viewModel = LibraryViewModel(repository, snapshotStore, scanner, playbackController)
            return viewModel as T
        }
    }
}
