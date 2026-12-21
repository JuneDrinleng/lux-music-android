package cn.lux.music.android.ui.playlist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.R
import cn.lux.music.android.domain.model.Playlist
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.ui.components.LuxConfirmDialog
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.components.LuxPromptDialog
import cn.lux.music.android.ui.components.TrackRow
import cn.lux.music.android.ui.player.PlayerCoverArt
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType
import com.kyant.backdrop.Backdrop

@Composable
internal fun PlaylistDetailScreen(
    backdrop: Backdrop,
    playlist: Playlist,
    tracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    canModifyPlaylist: Boolean,
    canRemoveTrack: Boolean,
    onBack: () -> Unit,
    onPlayAll: (startIndex: Int) -> Unit,
    onShuffleAll: () -> Unit,
    onEnqueueNext: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onRemoveTrack: (String) -> Unit,
    onRenamePlaylist: (String) -> Unit,
    onDeletePlaylist: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val topInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)

    BackHandler(onBack = onBack)
    Box(
        modifier =
        Modifier
            .fillMaxSize()
            .background(palette.paper)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(topInsets)) {
            PlaylistDetailHeader(
                canModify = canModifyPlaylist,
                onBack = onBack,
                onRequestRename = { showRenameDialog = true },
                onRequestDelete = { showDeleteDialog = true },
            )
            PlaylistDetailHero(
                playlist = playlist,
                tracks = tracks,
                onPlayAll = { if (tracks.isNotEmpty()) onPlayAll(0) },
                onShuffleAll = { if (tracks.isNotEmpty()) onShuffleAll() },
            )
            if (tracks.isEmpty()) {
                PlaylistDetailEmpty()
            } else {
                PlaylistDetailTrackList(
                    tracks = tracks,
                    currentTrackId = currentTrackId,
                    isPlaying = isPlaying,
                    canRemoveTrack = canRemoveTrack,
                    onPlayAll = onPlayAll,
                    onEnqueueNext = onEnqueueNext,
                    onAddToPlaylist = onAddToPlaylist,
                    onRemoveTrack = onRemoveTrack,
                )
            }
        }
        PlaylistDetailDialogs(
            backdrop = backdrop,
            playlist = playlist,
            showRenameDialog = showRenameDialog,
            showDeleteDialog = showDeleteDialog,
            onDismissRename = { showRenameDialog = false },
            onConfirmRename = {
                showRenameDialog = false
                onRenamePlaylist(it)
            },
            onDismissDelete = { showDeleteDialog = false },
            onConfirmDelete = {
                showDeleteDialog = false
                onDeletePlaylist()
                onBack()
            },
        )
    }
}

@Composable
private fun PlaylistDetailTrackList(
    tracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    canRemoveTrack: Boolean,
    onPlayAll: (startIndex: Int) -> Unit,
    onEnqueueNext: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onRemoveTrack: (String) -> Unit,
) {
    var menuTrack by remember { mutableStateOf<Track?>(null) }
    val contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = LuxDimens.dockBottomClearance)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = contentPadding) {
        itemsIndexed(items = tracks, key = { _, track -> track.id }) { index, track ->
            Box {
                TrackRow(
                    track = track,
                    isCurrent = track.id == currentTrackId,
                    isPlaying = isPlaying,
                    onClick = { onPlayAll(index) },
                    showDivider = index < tracks.lastIndex,
                    onMoreClick = { menuTrack = track },
                )
                if (menuTrack?.id == track.id) {
                    PlaylistTrackMoreMenu(
                        canRemove = canRemoveTrack,
                        onDismiss = { menuTrack = null },
                        onEnqueueNext = { onEnqueueNext(track) },
                        onAddToPlaylist = { onAddToPlaylist(track) },
                        onRemoveTrack = { onRemoveTrack(track.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistDetailDialogs(
    backdrop: Backdrop,
    playlist: Playlist,
    showRenameDialog: Boolean,
    showDeleteDialog: Boolean,
    onDismissRename: () -> Unit,
    onConfirmRename: (String) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    if (showRenameDialog) {
        LuxPromptDialog(
            backdrop = backdrop,
            title = stringResource(R.string.playlist_detail_rename),
            initialValue = playlist.name,
            placeholder = stringResource(R.string.me_playlist_name_hint),
            onConfirm = onConfirmRename,
            onDismiss = onDismissRename,
        )
    }
    if (showDeleteDialog) {
        LuxConfirmDialog(
            backdrop = backdrop,
            title = stringResource(R.string.playlist_detail_delete),
            message = stringResource(R.string.playlist_detail_delete_confirm, playlist.name),
            confirmLabel = "删除",
            isDanger = true,
            onConfirm = onConfirmDelete,
            onDismiss = onDismissDelete,
        )
    }
}

@Composable
private fun PlaylistDetailHeader(
    canModify: Boolean,
    onBack: () -> Unit,
    onRequestRename: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val backModifier =
            Modifier
                .size(LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBack)
        Box(modifier = backModifier, contentAlignment = Alignment.Center) {
            Icon(
                imageVector = LuxIcons.ChevronRight,
                contentDescription = "返回",
                tint = palette.ink,
                modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = 180f },
            )
        }
        if (canModify) {
            Box {
                val moreModifier =
                    Modifier
                        .size(LuxDimens.playerButtonTap)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { menuOpen = true }
                Box(modifier = moreModifier, contentAlignment = Alignment.Center) {
                    Icon(LuxIcons.MoreVert, "歌单操作", tint = palette.ink, modifier = Modifier.size(20.dp))
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = palette.paperRaised,
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.playlist_detail_rename),
                                style = LuxType.body,
                                color = palette.ink,
                            )
                        },
                        onClick = {
                            menuOpen = false
                            onRequestRename()
                        },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.playlist_detail_delete),
                                style = LuxType.body,
                                color = palette.danger,
                            )
                        },
                        onClick = {
                            menuOpen = false
                            onRequestDelete()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistDetailHero(
    playlist: Playlist,
    tracks: List<Track>,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val coverUri = playlist.coverUri ?: tracks.firstOrNull()?.coverUri
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayerCoverArt(coverUri, 14.dp, Modifier.size(112.dp), placeholderIconSize = 36.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = playlist.name,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.playlist_track_count, tracks.size),
                    style = LuxType.meta,
                    color = palette.muted,
                )
            }
        }
        if (tracks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            PlaylistHeroActions(onPlayAll = onPlayAll, onShuffleAll = onShuffleAll)
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun PlaylistHeroActions(
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier =
            Modifier
                .heightIn(min = 38.dp)
                .clip(CircleShape)
                .background(palette.accent)
                .clickable(role = Role.Button, onClick = onPlayAll)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(LuxIcons.Play, null, tint = palette.onAccent, modifier = Modifier.size(12.dp))
            Text(
                text = stringResource(R.string.playlist_detail_play_all),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.onAccent,
            )
        }
        Box(
            modifier =
            Modifier
                .heightIn(min = 38.dp)
                .clip(CircleShape)
                .background(palette.paperRaised)
                .border(1.dp, palette.hairline, CircleShape)
                .clickable(role = Role.Button, onClick = onShuffleAll)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.playlist_detail_shuffle),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.ink,
            )
        }
    }
}

@Composable
private fun PlaylistTrackMoreMenu(
    canRemove: Boolean,
    onDismiss: () -> Unit,
    onEnqueueNext: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRemoveTrack: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    DropdownMenu(expanded = true, onDismissRequest = onDismiss, containerColor = palette.paperRaised) {
        DropdownMenuItem(
            text = { Text("下一首播放", style = LuxType.body, color = palette.ink) },
            onClick = {
                onDismiss()
                onEnqueueNext()
            },
        )
        DropdownMenuItem(
            text = { Text("添加到歌单", style = LuxType.body, color = palette.ink) },
            onClick = {
                onDismiss()
                onAddToPlaylist()
            },
        )
        if (canRemove) {
            DropdownMenuItem(
                text = { Text("从歌单移除", style = LuxType.body, color = palette.danger) },
                onClick = {
                    onDismiss()
                    onRemoveTrack()
                },
            )
        }
    }
}

@Composable
private fun PlaylistDetailEmpty() {
    val palette = LocalLuxPalette.current
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paperRaised)
            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(text = stringResource(R.string.playlist_detail_empty), style = LuxType.rowTitle, color = palette.ink)
        Text(text = stringResource(R.string.playlist_detail_empty_desc), style = LuxType.meta, color = palette.muted)
    }
}
