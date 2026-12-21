package cn.lux.music.android.playback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cn.lux.music.android.domain.model.PlaybackAction
import cn.lux.music.android.domain.model.PlaybackUiState
import cn.lux.music.android.domain.model.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PlaybackViewModel(
    private val controller: PlaybackController,
) : ViewModel() {
    val playbackState: StateFlow<PlaybackUiState> = controller.state

    private val _isQueueSheetOpen = MutableStateFlow(false)
    val isQueueSheetOpen: StateFlow<Boolean> = _isQueueSheetOpen.asStateFlow()

    private val _addToPlaylistTarget = MutableStateFlow<Track?>(null)
    val addToPlaylistTarget: StateFlow<Track?> = _addToPlaylistTarget.asStateFlow()

    fun onAction(action: PlaybackAction) {
        controller.dispatch(action)
    }

    fun openQueueSheet() {
        _isQueueSheetOpen.value = true
    }

    fun closeQueueSheet() {
        _isQueueSheetOpen.value = false
    }

    fun openAddToPlaylist(track: Track) {
        _addToPlaylistTarget.value = track
    }

    fun closeAddToPlaylist() {
        _addToPlaylistTarget.value = null
    }

    class Factory(private val controller: PlaybackController) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = PlaybackViewModel(controller) as T
    }
}
