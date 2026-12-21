package cn.lux.music.android

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cn.lux.music.android.domain.model.LibraryAction
import cn.lux.music.android.domain.model.PlaybackAction
import cn.lux.music.android.domain.model.PlaybackUiState
import cn.lux.music.android.domain.model.Playlist
import cn.lux.music.android.domain.model.PlaylistOrigin
import cn.lux.music.android.domain.model.SystemPlaylistId
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.playback.LibraryViewModel
import cn.lux.music.android.playback.PlaybackViewModel
import cn.lux.music.android.ui.components.GlassDock
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.components.LuxPromptDialog
import cn.lux.music.android.ui.components.SearchOverlay
import cn.lux.music.android.ui.hall.MusicHallTab
import cn.lux.music.android.ui.home.HomeTab
import cn.lux.music.android.ui.player.AddToPlaylistSheet
import cn.lux.music.android.ui.player.FullScreenPlayerOverlay
import cn.lux.music.android.ui.player.PlayQueueSheet
import cn.lux.music.android.ui.playlist.LocalSongsScreen
import cn.lux.music.android.ui.playlist.PlaylistDetailScreen
import cn.lux.music.android.ui.playlist.PlaylistTab
import cn.lux.music.android.ui.radar.RadarTab
import cn.lux.music.android.ui.settings.SettingsScreen
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxThemeId
import cn.lux.music.android.ui.theme.LuxType
import cn.lux.music.android.update.UpdateAction
import cn.lux.music.android.update.UpdateState
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

private val appTabs = listOf(R.string.tab_home, R.string.tab_hall, R.string.tab_radar, R.string.tab_me)

private sealed interface MainSubScreen {
    data object LocalSongs : MainSubScreen

    data object RecentTracks : MainSubScreen

    data class PlaylistDetail(val playlistId: String) : MainSubScreen
}

@Immutable
private data class LibrarySnapshot(
    val playlists: List<Playlist>,
    val likedTrackIds: Set<String>,
    val localTracks: List<Track>,
    val recentTracks: List<Track>,
)

@Immutable
private data class BackdropActions(
    val onSelectTab: (Int) -> Unit,
    val onOpenSearch: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onNavigateSubScreen: (MainSubScreen?) -> Unit,
    val onOpenAddToPlaylist: (Track) -> Unit,
    val onRequestCreatePlaylist: () -> Unit,
    val onShowNotice: (String) -> Unit,
)

@Immutable
private data class SettingsOverlayProps(
    val selectedTheme: LuxThemeId,
    val onSelectTheme: (LuxThemeId) -> Unit,
    val updateState: UpdateState,
    val onUpdateAction: (UpdateAction) -> Unit,
)

@Immutable
private data class RootOverlayState(
    val isSearchOpen: Boolean,
    val isSettingsOpen: Boolean,
    val isPlayerOpen: Boolean,
    val isQueueSheetOpen: Boolean,
    val showCreatePlaylistDialog: Boolean,
    val addToPlaylistTarget: Track?,
    val noticeMessage: String?,
)

@Immutable
private data class RootOverlayCallbacks(
    val onDismissSearch: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onDismissSettings: () -> Unit,
    val onOpenPlayer: () -> Unit,
    val onDismissPlayer: () -> Unit,
    val onDismissCreatePlaylist: () -> Unit,
    val onShowNotice: (String) -> Unit,
)

@Composable
internal fun LuxApp(
    selectedTheme: LuxThemeId,
    onSelectTheme: (LuxThemeId) -> Unit,
    updateState: UpdateState,
    onUpdateAction: (UpdateAction) -> Unit,
    playbackViewModel: PlaybackViewModel,
    libraryViewModel: LibraryViewModel,
) {
    val playbackState by playbackViewModel.playbackState.collectAsStateWithLifecycle()
    val isQueueSheetOpen by playbackViewModel.isQueueSheetOpen.collectAsStateWithLifecycle()
    val addToPlaylistTarget by playbackViewModel.addToPlaylistTarget.collectAsStateWithLifecycle()
    val playlists by libraryViewModel.playlists.collectAsStateWithLifecycle()
    val likedTrackIds by libraryViewModel.likedTrackIds.collectAsStateWithLifecycle()
    val localTracks by libraryViewModel.localTracks.collectAsStateWithLifecycle()
    val recentTracks by libraryViewModel.recentTracks.collectAsStateWithLifecycle()
    var isSearchOpen by rememberSaveable { mutableStateOf(false) }
    var isSettingsOpen by rememberSaveable { mutableStateOf(false) }
    var isPlayerOpen by rememberSaveable { mutableStateOf(false) }
    var showCreatePlaylistDialog by rememberSaveable { mutableStateOf(false) }
    var noticeMessage by remember { mutableStateOf<String?>(null) }

    LuxAppEffects(playbackState.isPlaying, noticeMessage) { noticeMessage = null }
    val overlayState =
        RootOverlayState(
            isSearchOpen,
            isSettingsOpen,
            isPlayerOpen,
            isQueueSheetOpen,
            showCreatePlaylistDialog,
            addToPlaylistTarget,
            noticeMessage,
        )
    val overlayCallbacks =
        RootOverlayCallbacks(
            { isSearchOpen = false },
            { isSettingsOpen = true },
            { isSettingsOpen = false },
            { isPlayerOpen = true },
            { isPlayerOpen = false },
            { showCreatePlaylistDialog = false },
            { noticeMessage = it },
        )
    LuxAppScaffold(
        SettingsOverlayProps(selectedTheme, onSelectTheme, updateState, onUpdateAction),
        playbackState,
        LibrarySnapshot(playlists, likedTrackIds, localTracks, recentTracks),
        overlayState,
        overlayCallbacks,
        { isSearchOpen = true },
        { showCreatePlaylistDialog = true },
        playbackViewModel,
        libraryViewModel,
    )
}

@Composable
private fun LuxAppScaffold(
    settingsProps: SettingsOverlayProps,
    playbackState: PlaybackUiState,
    library: LibrarySnapshot,
    overlayState: RootOverlayState,
    overlayCallbacks: RootOverlayCallbacks,
    onOpenSearch: () -> Unit,
    onRequestCreatePlaylist: () -> Unit,
    playbackViewModel: PlaybackViewModel,
    libraryViewModel: LibraryViewModel,
) {
    val palette = LocalLuxPalette.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { appTabs.size })
    var activeSubScreen by remember { mutableStateOf<MainSubScreen?>(null) }
    val mainBackdrop =
        rememberLayerBackdrop {
            drawRect(palette.paper)
            drawContent()
        }
    val selectTab: (Int) -> Unit = { idx ->
        activeSubScreen = null
        scope.launch { pagerState.animateScrollToPage(idx) }
    }
    BackHandler(enabled = pagerState.currentPage != 0 && activeSubScreen == null) {
        scope.launch { pagerState.animateScrollToPage(0) }
    }
    val backdropActions =
        BackdropActions(
            selectTab,
            onOpenSearch,
            overlayCallbacks.onOpenSettings,
            { activeSubScreen = it },
            playbackViewModel::openAddToPlaylist,
            onRequestCreatePlaylist,
            overlayCallbacks.onShowNotice,
        )
    Box(modifier = Modifier.fillMaxSize().background(palette.paper)) {
        MainBackdropContent(
            mainBackdrop,
            pagerState,
            activeSubScreen,
            playbackState,
            library,
            libraryViewModel,
            playbackViewModel::onAction,
            backdropActions,
        )
        GlassDock(
            backdrop = mainBackdrop, playbackState = playbackState, tabs = appTabs,
            selectedTab = pagerState.currentPage, onSelectTab = selectTab,
            onOpenPlayer = overlayCallbacks.onOpenPlayer,
            onTogglePlayPause = { playbackViewModel.onAction(PlaybackAction.TogglePlayPause) },
            onOpenQueue = playbackViewModel::openQueueSheet,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        MainRootOverlays(
            mainBackdrop,
            settingsProps,
            playbackState,
            library,
            overlayState,
            playbackViewModel,
            libraryViewModel,
            overlayCallbacks,
        )
    }
}

@Composable
private fun LuxAppEffects(
    isPlaying: Boolean,
    noticeMessage: String?,
    onClearNotice: () -> Unit,
) {
    val context = LocalContext.current
    var hasRequestedNotification by rememberSaveable { mutableStateOf(false) }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(isPlaying) {
        if (isPlaying && !hasRequestedNotification) {
            hasRequestedNotification = true
            val granted =
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
            if (!granted) notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    LaunchedEffect(noticeMessage) {
        if (noticeMessage != null) {
            delay(2200L)
            onClearNotice()
        }
    }
}

@Composable
private fun MainBackdropContent(
    mainBackdrop: LayerBackdrop,
    pagerState: PagerState,
    activeSubScreen: MainSubScreen?,
    playbackState: PlaybackUiState,
    library: LibrarySnapshot,
    libraryViewModel: LibraryViewModel,
    onPlaybackAction: (PlaybackAction) -> Unit,
    actions: BackdropActions,
) {
    val currentTrackId = playbackState.currentTrack?.id
    val playTracks: (List<Track>, Int, String?, String?) -> Unit = { tracks, index, id, name ->
        onPlaybackAction(PlaybackAction.PlayQueue(tracks, index, id, name))
    }
    Box(modifier = Modifier.fillMaxSize().layerBackdrop(mainBackdrop)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            when (page) {
                0 ->
                    HomeTab(
                        mainBackdrop, library.localTracks, library.recentTracks, library.playlists,
                        currentTrackId, playbackState.isPlaying, actions.onSelectTab, actions.onOpenSearch,
                        actions.onOpenSettings, { actions.onNavigateSubScreen(MainSubScreen.LocalSongs) },
                        { actions.onNavigateSubScreen(MainSubScreen.PlaylistDetail(it)) }, playTracks,
                    )
                1 ->
                    MusicHallTab(
                        library.localTracks,
                        currentTrackId,
                        playbackState.isPlaying,
                        actions.onOpenSearch,
                        { actions.onNavigateSubScreen(MainSubScreen.LocalSongs) },
                        playTracks,
                        actions.onOpenAddToPlaylist,
                        actions.onShowNotice,
                    )
                2 -> RadarTab(onShowNotice = actions.onShowNotice)
                else ->
                    PlaylistTab(
                        library.playlists, library.likedTrackIds, library.localTracks, library.recentTracks,
                        actions.onOpenSearch, actions.onOpenSettings,
                        { actions.onNavigateSubScreen(MainSubScreen.LocalSongs) },
                        { actions.onNavigateSubScreen(MainSubScreen.RecentTracks) },
                        { actions.onNavigateSubScreen(MainSubScreen.PlaylistDetail(it)) },
                        actions.onRequestCreatePlaylist, actions.onShowNotice,
                    )
            }
        }
        if (activeSubScreen != null) {
            MainSubScreenHost(
                mainBackdrop,
                activeSubScreen,
                library,
                currentTrackId,
                playbackState.isPlaying,
                libraryViewModel,
                onPlaybackAction,
                actions.onOpenAddToPlaylist,
            ) { actions.onNavigateSubScreen(null) }
        }
    }
}

@Composable
private fun MainSubScreenHost(
    backdrop: LayerBackdrop,
    subScreen: MainSubScreen,
    library: LibrarySnapshot,
    currentTrackId: String?,
    isPlaying: Boolean,
    libraryViewModel: LibraryViewModel,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onOpenAddToPlaylist: (Track) -> Unit,
    onBack: () -> Unit,
) {
    when (subScreen) {
        MainSubScreen.LocalSongs ->
            LocalSongsScreen(
                library.localTracks, currentTrackId, isPlaying, onBack,
                { libraryViewModel.onAction(LibraryAction.ScanLocalAudio) },
                { idx -> onPlaybackAction(PlaybackAction.PlayQueue(library.localTracks, idx, "local", "本地歌曲")) },
                {
                    val shuffled = library.localTracks.shuffled()
                    onPlaybackAction(PlaybackAction.PlayQueue(shuffled, 0, "local", "本地歌曲"))
                },
                { onPlaybackAction(PlaybackAction.EnqueueNext(it)) },
                { onPlaybackAction(PlaybackAction.EnqueueLast(it)) },
                onOpenAddToPlaylist,
            )
        MainSubScreen.RecentTracks -> {
            val recentPlaylist =
                remember(library.recentTracks) {
                    Playlist(
                        "recent",
                        "最近播放",
                        PlaylistOrigin.SYSTEM,
                        library.recentTracks.size,
                        library.recentTracks.firstOrNull()?.coverUri,
                        0,
                        0L,
                    )
                }
            PlaylistDetailScreen(
                backdrop, recentPlaylist, library.recentTracks, currentTrackId, isPlaying, false, false, onBack,
                { idx -> onPlaybackAction(PlaybackAction.PlayQueue(library.recentTracks, idx, "recent", "最近播放")) },
                {
                    val shuffled = library.recentTracks.shuffled()
                    onPlaybackAction(PlaybackAction.PlayQueue(shuffled, 0, "recent", "最近播放"))
                },
                { onPlaybackAction(PlaybackAction.EnqueueNext(it)) }, onOpenAddToPlaylist, {}, {}, {},
            )
        }
        is MainSubScreen.PlaylistDetail -> {
            val playlist = library.playlists.firstOrNull { it.id == subScreen.playlistId } ?: return
            val tracks by libraryViewModel.observePlaylistTracks(playlist.id)
                .collectAsStateWithLifecycle(initialValue = emptyList())
            PlaylistDetailScreen(
                backdrop, playlist, tracks, currentTrackId, isPlaying,
                playlist.origin == PlaylistOrigin.USER_LOCAL,
                playlist.id != SystemPlaylistId.LOVE || tracks.isNotEmpty(),
                onBack,
                { idx -> onPlaybackAction(PlaybackAction.PlayQueue(tracks, idx, playlist.id, playlist.name)) },
                { onPlaybackAction(PlaybackAction.PlayQueue(tracks.shuffled(), 0, playlist.id, playlist.name)) },
                { onPlaybackAction(PlaybackAction.EnqueueNext(it)) },
                onOpenAddToPlaylist,
                { trackId -> libraryViewModel.onAction(LibraryAction.RemoveTrackFromPlaylist(playlist.id, trackId)) },
                { name -> libraryViewModel.onAction(LibraryAction.RenamePlaylist(playlist.id, name)) },
                { libraryViewModel.onAction(LibraryAction.DeletePlaylist(playlist.id)) },
            )
        }
    }
}

@Composable
private fun MainRootOverlays(
    mainBackdrop: LayerBackdrop,
    settingsProps: SettingsOverlayProps,
    playbackState: PlaybackUiState,
    library: LibrarySnapshot,
    overlayState: RootOverlayState,
    playbackViewModel: PlaybackViewModel,
    libraryViewModel: LibraryViewModel,
    callbacks: RootOverlayCallbacks,
) {
    val targetId = overlayState.addToPlaylistTarget?.id
    val existingIds by remember(targetId) {
        targetId?.let { libraryViewModel.observeTrackPlaylistIds(it) } ?: flowOf(emptySet())
    }.collectAsStateWithLifecycle(emptySet())

    Box(modifier = Modifier.fillMaxSize()) {
        if (overlayState.isSearchOpen) {
            SearchOverlay(
                localTracks = library.localTracks,
                currentTrackId = playbackState.currentTrack?.id,
                isPlaying = playbackState.isPlaying,
                onPlayTrack = { tracks, index ->
                    playbackViewModel.onAction(PlaybackAction.PlayQueue(tracks, index, "search", "搜索结果"))
                    callbacks.onDismissSearch()
                    callbacks.onOpenPlayer()
                },
                onAddToPlaylist = playbackViewModel::openAddToPlaylist,
                onDismiss = callbacks.onDismissSearch,
            )
        }
        if (overlayState.isSettingsOpen) {
            SettingsScreen(
                selectedTheme = settingsProps.selectedTheme,
                onSelectTheme = settingsProps.onSelectTheme,
                updateState = settingsProps.updateState,
                onUpdateAction = settingsProps.onUpdateAction,
                onShowNotice = callbacks.onShowNotice,
                onBack = callbacks.onDismissSettings,
            )
        }
        FullScreenPlayerOverlay(
            visible = overlayState.isPlayerOpen,
            playbackState = playbackState,
            playlists = library.playlists,
            likedTrackIds = library.likedTrackIds,
            isQueueSheetOpen = overlayState.isQueueSheetOpen,
            addToPlaylistTarget = overlayState.addToPlaylistTarget,
            onPlaybackAction = playbackViewModel::onAction,
            onLibraryAction = libraryViewModel::onAction,
            onOpenQueue = playbackViewModel::openQueueSheet,
            onDismissQueue = playbackViewModel::closeQueueSheet,
            onOpenAddToPlaylist = playbackViewModel::openAddToPlaylist,
            onDismissAddToPlaylist = playbackViewModel::closeAddToPlaylist,
            onOpenSettings = {
                callbacks.onDismissPlayer()
                callbacks.onOpenSettings()
            },
            onDismiss = callbacks.onDismissPlayer,
            existingPlaylistIds = existingIds,
        )
        MainRootSheetsAndDialogs(
            mainBackdrop, playbackState, library, overlayState, existingIds,
            playbackViewModel, libraryViewModel, callbacks.onDismissCreatePlaylist, callbacks.onShowNotice,
        )
        PlaybackErrorBanner(
            errorMessage = playbackState.playbackError,
            onDismiss = { playbackViewModel.onAction(PlaybackAction.ClearError) },
            modifier = Modifier.align(Alignment.TopCenter),
        )
        AppNoticeBanner(overlayState.noticeMessage, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun MainRootSheetsAndDialogs(
    mainBackdrop: LayerBackdrop,
    playbackState: PlaybackUiState,
    library: LibrarySnapshot,
    overlayState: RootOverlayState,
    existingPlaylistIds: Set<String>,
    playbackViewModel: PlaybackViewModel,
    libraryViewModel: LibraryViewModel,
    onDismissCreatePlaylist: () -> Unit,
    onShowNotice: (String) -> Unit,
) {
    if (!overlayState.isPlayerOpen && overlayState.isQueueSheetOpen) {
        PlayQueueSheet(
            backdrop = mainBackdrop,
            playbackState = playbackState,
            onSelectIndex = { playbackViewModel.onAction(PlaybackAction.SelectQueueIndex(it)) },
            onRemoveEntry = { playbackViewModel.onAction(PlaybackAction.RemoveFromQueue(it)) },
            onClearTempQueue = { playbackViewModel.onAction(PlaybackAction.ClearTempQueue) },
            onCyclePlayMode = { playbackViewModel.onAction(PlaybackAction.CyclePlayMode) },
            onAddToPlaylist = playbackViewModel::openAddToPlaylist,
            onDismiss = playbackViewModel::closeQueueSheet,
        )
    }
    val addTarget = overlayState.addToPlaylistTarget
    if (!overlayState.isPlayerOpen && addTarget != null) {
        AddToPlaylistSheet(
            backdrop = mainBackdrop,
            track = addTarget,
            playlists = library.playlists,
            isLiked = addTarget.id in library.likedTrackIds,
            existingPlaylistIds = existingPlaylistIds,
            onAddToPlaylist = { playlistId, target ->
                libraryViewModel.onAction(LibraryAction.AddTracksToPlaylist(playlistId, listOf(target)))
                onShowNotice("已添加到歌单")
            },
            onCreatePlaylist = { name ->
                libraryViewModel.onAction(LibraryAction.CreatePlaylist(name))
                onShowNotice("已创建歌单「$name」")
            },
            onDismiss = playbackViewModel::closeAddToPlaylist,
        )
    }
    if (overlayState.showCreatePlaylistDialog) {
        LuxPromptDialog(
            backdrop = mainBackdrop,
            title = stringResource(R.string.me_create_playlist),
            placeholder = stringResource(R.string.me_playlist_name_hint),
            onConfirm = { name ->
                libraryViewModel.onAction(LibraryAction.CreatePlaylist(name))
                onDismissCreatePlaylist()
                onShowNotice("已创建歌单「$name」")
            },
            onDismiss = onDismissCreatePlaylist,
        )
    }
}

@Composable
private fun PlaybackErrorBanner(
    errorMessage: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxPalette.current
    val topInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    var renderedError by remember { mutableStateOf<String?>(null) }
    if (errorMessage != null) renderedError = errorMessage
    AnimatedVisibility(visible = errorMessage != null, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        val displayError = errorMessage ?: renderedError
        if (displayError != null) {
            Row(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(topInsets)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.danger)
                    .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = displayError,
                    style = LuxType.meta.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LuxIcons.Close,
                        contentDescription = "关闭错误提示",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppNoticeBanner(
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
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                    .padding(top = 14.dp, start = 24.dp, end = 24.dp)
                    .clip(CircleShape)
                    .background(palette.ink)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = displayMessage,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.onInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
