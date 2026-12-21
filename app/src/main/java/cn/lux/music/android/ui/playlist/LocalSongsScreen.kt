package cn.lux.music.android.ui.playlist

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import cn.lux.music.android.R
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.components.TrackRow
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType

@Composable
internal fun LocalSongsScreen(
    localTracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onScanLocalAudio: () -> Unit,
    onPlayAll: (startIndex: Int) -> Unit,
    onShuffleAll: () -> Unit,
    onEnqueueNext: (Track) -> Unit,
    onEnqueueLast: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
) {
    val palette = LocalLuxPalette.current
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            hasPermission = granted
            if (granted) onScanLocalAudio()
        }

    val topInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    LaunchedEffect(hasPermission) { if (hasPermission && localTracks.isEmpty()) onScanLocalAudio() }
    BackHandler(onBack = onBack)
    Box(
        modifier =
        Modifier
            .fillMaxSize()
            .background(palette.paper)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(topInsets)) {
            LocalSongsHeader(
                trackCount = localTracks.size,
                hasPermission = hasPermission,
                onBack = onBack,
                onRescan = {
                    if (hasPermission) {
                        onScanLocalAudio()
                    } else {
                        permissionLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO)
                    }
                },
                onPlayAll = { if (localTracks.isNotEmpty()) onPlayAll(0) },
                onShuffleAll = { if (localTracks.isNotEmpty()) onShuffleAll() },
            )
            if (!hasPermission) {
                LocalSongsPermissionCard { permissionLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO) }
            } else if (localTracks.isEmpty()) {
                LocalSongsEmptyCard(onRescan = onScanLocalAudio)
            } else {
                LocalSongsTrackList(
                    localTracks,
                    currentTrackId,
                    isPlaying,
                    onPlayAll,
                    onEnqueueNext,
                    onEnqueueLast,
                    onAddToPlaylist,
                )
            }
        }
    }
}

@Composable
private fun LocalSongsTrackList(
    localTracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlayAll: (startIndex: Int) -> Unit,
    onEnqueueNext: (Track) -> Unit,
    onEnqueueLast: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
) {
    var menuTrack by remember { mutableStateOf<Track?>(null) }
    val contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = LuxDimens.dockBottomClearance)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = contentPadding) {
        itemsIndexed(items = localTracks, key = { _, track -> track.id }) { index, track ->
            Box {
                TrackRow(
                    track = track,
                    isCurrent = track.id == currentTrackId,
                    isPlaying = isPlaying,
                    onClick = { onPlayAll(index) },
                    showDivider = index < localTracks.lastIndex,
                    onMoreClick = { menuTrack = track },
                )
                if (menuTrack?.id == track.id) {
                    LocalTrackMoreMenu(
                        onDismiss = { menuTrack = null },
                        onEnqueueNext = { onEnqueueNext(track) },
                        onEnqueueLast = { onEnqueueLast(track) },
                        onAddToPlaylist = { onAddToPlaylist(track) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalSongsHeader(
    trackCount: Int,
    hasPermission: Boolean,
    onBack: () -> Unit,
    onRescan: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        LocalSongsTopBar(onBack = onBack, onRescan = onRescan)
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = trackCount.toString(), style = LuxType.displayNum, color = palette.display)
            Text(
                text = stringResource(R.string.local_songs_unit),
                style = LuxType.meta,
                color = palette.muted,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        if (hasPermission && trackCount > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            LocalSongsActionPills(onPlayAll = onPlayAll, onShuffleAll = onShuffleAll)
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun LocalSongsTopBar(
    onBack: () -> Unit,
    onRescan: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier =
                Modifier
                    .size(LuxDimens.playerButtonTap)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LuxIcons.ChevronRight,
                    contentDescription = "返回",
                    tint = palette.ink,
                    modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = 180f },
                )
            }
            Text(
                text = stringResource(R.string.local_songs_title),
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.ink,
            )
        }
        Box(
            modifier =
            Modifier
                .heightIn(min = LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onRescan)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.local_songs_rescan),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accentInk,
            )
        }
    }
}

@Composable
private fun LocalSongsActionPills(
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
            Icon(
                imageVector = LuxIcons.Play,
                contentDescription = null,
                tint = palette.onAccent,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = stringResource(R.string.local_songs_play_all),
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
                text = stringResource(R.string.local_songs_shuffle),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.ink,
            )
        }
    }
}

@Composable
private fun LocalSongsPermissionCard(onRequestPermission: () -> Unit) {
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.local_songs_permission_title),
            style = LuxType.rowTitle,
            color = palette.ink,
        )
        Text(text = stringResource(R.string.local_songs_permission_desc), style = LuxType.meta, color = palette.muted)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier =
            Modifier
                .clip(CircleShape)
                .background(palette.accent)
                .clickable(role = Role.Button, onClick = onRequestPermission)
                .padding(horizontal = 16.dp, vertical = 9.dp),
        ) {
            Text(
                text = stringResource(R.string.local_songs_grant_permission),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.onAccent,
            )
        }
    }
}

@Composable
private fun LocalSongsEmptyCard(onRescan: () -> Unit) {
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = stringResource(R.string.local_songs_empty_title), style = LuxType.rowTitle, color = palette.ink)
        Text(text = stringResource(R.string.local_songs_empty_desc), style = LuxType.meta, color = palette.muted)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier =
            Modifier
                .clip(CircleShape)
                .background(palette.accentSoft)
                .clickable(role = Role.Button, onClick = onRescan)
                .padding(horizontal = 16.dp, vertical = 9.dp),
        ) {
            Text(
                text = stringResource(R.string.local_songs_rescan),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accentInk,
            )
        }
    }
}

@Composable
private fun LocalTrackMoreMenu(
    onDismiss: () -> Unit,
    onEnqueueNext: () -> Unit,
    onEnqueueLast: () -> Unit,
    onAddToPlaylist: () -> Unit,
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
            text = { Text("加入播放队列", style = LuxType.body, color = palette.ink) },
            onClick = {
                onDismiss()
                onEnqueueLast()
            },
        )
        DropdownMenuItem(
            text = { Text("添加到歌单", style = LuxType.body, color = palette.ink) },
            onClick = {
                onDismiss()
                onAddToPlaylist()
            },
        )
    }
}
