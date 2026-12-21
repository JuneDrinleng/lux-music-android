package cn.lux.music.android.ui.player

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cn.lux.music.android.domain.model.LibraryAction
import cn.lux.music.android.domain.model.PlaybackAction
import cn.lux.music.android.domain.model.PlaybackUiState
import cn.lux.music.android.domain.model.Playlist
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxPalette
import cn.lux.music.android.ui.theme.LuxType
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PlayerEnterEasing = CubicBezierEasing(0.22f, 1.04f, 0.36f, 1f)
private val PlayerExitEasing = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

@Composable
internal fun FullScreenPlayerOverlay(
    visible: Boolean,
    playbackState: PlaybackUiState,
    playlists: List<Playlist>,
    likedTrackIds: Set<String>,
    isQueueSheetOpen: Boolean,
    addToPlaylistTarget: Track?,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onLibraryAction: (LibraryAction) -> Unit,
    onOpenQueue: () -> Unit,
    onDismissQueue: () -> Unit,
    onOpenAddToPlaylist: (Track) -> Unit,
    onDismissAddToPlaylist: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    existingPlaylistIds: Set<String> = emptySet(),
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.fillMaxSize(),
        enter = slideInVertically(tween(420, easing = PlayerEnterEasing)) { it },
        exit = slideOutVertically(tween(300, easing = PlayerExitEasing)) { it },
    ) {
        PlayerOverlayContent(
            playbackState = playbackState,
            playlists = playlists,
            likedTrackIds = likedTrackIds,
            existingPlaylistIds = existingPlaylistIds,
            isQueueSheetOpen = isQueueSheetOpen,
            addToPlaylistTarget = addToPlaylistTarget,
            onPlaybackAction = onPlaybackAction,
            onLibraryAction = onLibraryAction,
            onOpenQueue = onOpenQueue,
            onDismissQueue = onDismissQueue,
            onOpenAddToPlaylist = onOpenAddToPlaylist,
            onDismissAddToPlaylist = onDismissAddToPlaylist,
            onOpenSettings = onOpenSettings,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun PlayerOverlayContent(
    playbackState: PlaybackUiState,
    playlists: List<Playlist>,
    likedTrackIds: Set<String>,
    existingPlaylistIds: Set<String>,
    isQueueSheetOpen: Boolean,
    addToPlaylistTarget: Track?,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onLibraryAction: (LibraryAction) -> Unit,
    onOpenQueue: () -> Unit,
    onDismissQueue: () -> Unit,
    onOpenAddToPlaylist: (Track) -> Unit,
    onDismissAddToPlaylist: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    val playerBg = remember(palette) { playerAmbientBrush(palette) }
    val playerBackdrop = rememberLayerBackdrop {
        drawRect(playerBg)
        drawContent()
    }
    val lrcLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val track = playbackState.currentTrack
        if (uri != null && track != null) {
            onLibraryAction(LibraryAction.ImportTrackLrc(track.id, uri.toString()))
            feedbackMessage = "已导入歌词文件"
        }
    }
    val launchLrcImport = { lrcLauncher.launch(arrayOf("text/*", "application/octet-stream", "*/*")) }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            delay(2200L)
            feedbackMessage = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(playerBg)) {
        PlayerOverlayBody(
            pagerState = pagerState,
            playerBackdrop = playerBackdrop,
            playbackState = playbackState,
            likedTrackIds = likedTrackIds,
            onSelectPage = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
            onImportLrc = launchLrcImport,
            onPlaybackAction = onPlaybackAction,
            onLibraryAction = onLibraryAction,
            onOpenQueue = onOpenQueue,
            onOpenAddToPlaylist = onOpenAddToPlaylist,
            onOpenSettings = onOpenSettings,
            onFeedback = { feedbackMessage = it },
            onDismiss = onDismiss,
        )
        PlayerOverlayHostOverlays(
            playerBackdrop = playerBackdrop,
            playbackState = playbackState,
            playlists = playlists,
            likedTrackIds = likedTrackIds,
            existingPlaylistIds = existingPlaylistIds,
            isQueueSheetOpen = isQueueSheetOpen,
            addToPlaylistTarget = addToPlaylistTarget,
            feedbackMessage = feedbackMessage,
            onPlaybackAction = onPlaybackAction,
            onLibraryAction = onLibraryAction,
            onDismissQueue = onDismissQueue,
            onOpenAddToPlaylist = onOpenAddToPlaylist,
            onDismissAddToPlaylist = onDismissAddToPlaylist,
            onFeedback = { feedbackMessage = it },
        )
    }
}

@Composable
private fun PlayerOverlayBody(
    pagerState: PagerState,
    playerBackdrop: LayerBackdrop,
    playbackState: PlaybackUiState,
    likedTrackIds: Set<String>,
    onSelectPage: (Int) -> Unit,
    onImportLrc: () -> Unit,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onLibraryAction: (LibraryAction) -> Unit,
    onOpenQueue: () -> Unit,
    onOpenAddToPlaylist: (Track) -> Unit,
    onOpenSettings: () -> Unit,
    onFeedback: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var showTranslation by rememberSaveable { mutableStateOf(true) }
    var showRoma by rememberSaveable { mutableStateOf(false) }
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Bottom)
    BackHandler {
        if (pagerState.currentPage != 0) onSelectPage(0) else onDismiss()
    }
    Column(
        modifier =
        Modifier
            .fillMaxSize()
            .layerBackdrop(playerBackdrop)
            .windowInsetsPadding(insets)
            .padding(bottom = 12.dp),
    ) {
        PlayerChrome(
            backdrop = playerBackdrop,
            selectedPage = pagerState.currentPage,
            hasTrack = playbackState.currentTrack != null,
            onSelectPage = onSelectPage,
            onBack = onDismiss,
            onImportLrc = onImportLrc,
            onAddToPlaylist = { playbackState.currentTrack?.let(onOpenAddToPlaylist) },
            onOpenSettings = onOpenSettings,
        )
        PlayerOverlayPager(
            pagerState = pagerState,
            backdrop = playerBackdrop,
            playbackState = playbackState,
            likedTrackIds = likedTrackIds,
            showTranslation = showTranslation,
            showRoma = showRoma,
            onShowOriginalOnly = {
                showTranslation = false
                showRoma = false
            },
            onToggleTranslation = { showTranslation = !showTranslation },
            onToggleRoma = { showRoma = !showRoma },
            onOpenLyrics = { onSelectPage(1) },
            onImportLrc = onImportLrc,
            onToggleLike = { onLibraryAction(LibraryAction.ToggleLike(it)) },
            onOpenAddToPlaylist = onOpenAddToPlaylist,
            onPlaybackAction = onPlaybackAction,
            onOpenQueue = onOpenQueue,
            onQuickActionFeedback = onFeedback,
            modifier = Modifier.weight(1f).fillMaxSize(),
        )
    }
}

@Composable
private fun PlayerOverlayHostOverlays(
    playerBackdrop: Backdrop,
    playbackState: PlaybackUiState,
    playlists: List<Playlist>,
    likedTrackIds: Set<String>,
    existingPlaylistIds: Set<String>,
    isQueueSheetOpen: Boolean,
    addToPlaylistTarget: Track?,
    feedbackMessage: String?,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onLibraryAction: (LibraryAction) -> Unit,
    onDismissQueue: () -> Unit,
    onOpenAddToPlaylist: (Track) -> Unit,
    onDismissAddToPlaylist: () -> Unit,
    onFeedback: (String) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        PlayerFeedbackToast(
            message = feedbackMessage,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 72.dp),
        )
        if (isQueueSheetOpen) {
            PlayQueueSheet(
                backdrop = playerBackdrop,
                playbackState = playbackState,
                onSelectIndex = { onPlaybackAction(PlaybackAction.SelectQueueIndex(it)) },
                onRemoveEntry = { onPlaybackAction(PlaybackAction.RemoveFromQueue(it)) },
                onClearTempQueue = { onPlaybackAction(PlaybackAction.ClearTempQueue) },
                onCyclePlayMode = { onPlaybackAction(PlaybackAction.CyclePlayMode) },
                onAddToPlaylist = onOpenAddToPlaylist,
                onDismiss = onDismissQueue,
            )
        }
        if (addToPlaylistTarget != null) {
            AddToPlaylistSheet(
                backdrop = playerBackdrop,
                track = addToPlaylistTarget,
                playlists = playlists,
                isLiked = addToPlaylistTarget.id in likedTrackIds,
                existingPlaylistIds = existingPlaylistIds,
                onAddToPlaylist = { playlistId, target ->
                    onLibraryAction(LibraryAction.AddTracksToPlaylist(playlistId, listOf(target)))
                    onFeedback("已添加到歌单")
                },
                onCreatePlaylist = { name ->
                    onLibraryAction(LibraryAction.CreatePlaylist(name))
                    onFeedback("已创建歌单「$name」")
                },
                onDismiss = onDismissAddToPlaylist,
            )
        }
    }
}

@Composable
private fun PlayerOverlayPager(
    pagerState: PagerState,
    backdrop: Backdrop,
    playbackState: PlaybackUiState,
    likedTrackIds: Set<String>,
    showTranslation: Boolean,
    showRoma: Boolean,
    onShowOriginalOnly: () -> Unit,
    onToggleTranslation: () -> Unit,
    onToggleRoma: () -> Unit,
    onOpenLyrics: () -> Unit,
    onImportLrc: () -> Unit,
    onToggleLike: (Track) -> Unit,
    onOpenAddToPlaylist: (Track) -> Unit,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onOpenQueue: () -> Unit,
    onQuickActionFeedback: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackId = playbackState.currentTrack?.id
    val isLiked = trackId != null && trackId in likedTrackIds
    HorizontalPager(state = pagerState, modifier = modifier) { page ->
        if (page == 0) {
            PlayerArtworkPage(
                backdrop = backdrop,
                playbackState = playbackState,
                isLiked = isLiked,
                showTranslation = showTranslation,
                showRoma = showRoma,
                onToggleTranslation = onToggleTranslation,
                onToggleRoma = onToggleRoma,
                onOpenLyrics = onOpenLyrics,
                onToggleLike = onToggleLike,
                onOpenAddToPlaylist = onOpenAddToPlaylist,
                onPlaybackAction = onPlaybackAction,
                onOpenQueue = onOpenQueue,
                onQuickActionFeedback = onQuickActionFeedback,
            )
        } else {
            FullLyricPage(
                backdrop = backdrop,
                playbackState = playbackState,
                isLiked = isLiked,
                showTranslation = showTranslation,
                showRoma = showRoma,
                onShowOriginalOnly = onShowOriginalOnly,
                onToggleTranslation = onToggleTranslation,
                onToggleRoma = onToggleRoma,
                onImportLrc = onImportLrc,
                onToggleLike = onToggleLike,
                onPlaybackAction = onPlaybackAction,
                onOpenQueue = onOpenQueue,
                onQuickActionFeedback = onQuickActionFeedback,
            )
        }
    }
}

@Composable
private fun PlayerFeedbackToast(
    message: String?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxPalette.current
    var renderedMessage by remember { mutableStateOf<String?>(null) }
    if (message != null) renderedMessage = message
    AnimatedVisibility(visible = message != null, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        val displayMessage = message ?: renderedMessage
        if (displayMessage != null) {
            Box(
                modifier =
                Modifier
                    .clip(CircleShape)
                    .background(palette.ink)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = displayMessage,
                    style = LuxType.meta.copy(fontWeight = FontWeight.Bold),
                    color = palette.onInk,
                )
            }
        }
    }
}

private fun playerAmbientBrush(palette: LuxPalette): Brush = Brush.verticalGradient(
    colors =
    listOf(
        lerp(Color(0xFF10181D), palette.accent, 0.24f),
        lerp(Color(0xFF0A0F14), palette.accent, 0.12f),
        Color(0xFF07090C),
    ),
)
