package cn.lux.music.android.ui.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.R
import cn.lux.music.android.domain.model.Playlist
import cn.lux.music.android.domain.model.PlaylistOrigin
import cn.lux.music.android.domain.model.SystemPlaylistId
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.player.PlayerCoverArt
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType

@Composable
internal fun PlaylistTab(
    playlists: List<Playlist>,
    likedTrackIds: Set<String>,
    localTracks: List<Track>,
    recentTracks: List<Track>,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLocalSongs: () -> Unit,
    onOpenRecent: () -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onRequestCreatePlaylist: () -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val safeDrawing = WindowInsets.safeDrawing
    var selectedGroup by rememberSaveable { mutableIntStateOf(0) }
    val minePlaylists =
        remember(playlists) {
            playlists.filter { it.origin == PlaylistOrigin.SYSTEM || it.origin == PlaylistOrigin.USER_LOCAL }
        }
    val favPlaylists =
        remember(playlists) {
            playlists.filter { it.origin == PlaylistOrigin.ONLINE_IMPORTED || it.origin == PlaylistOrigin.LX_SYNCED }
        }
    val visiblePlaylists = if (selectedGroup == 0) minePlaylists else favPlaylists
    val avatarCover = recentTracks.firstOrNull()?.coverUri ?: localTracks.firstOrNull()?.coverUri
    val downloadNotice = stringResource(R.string.batch3_notice)

    Column(
        modifier =
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .padding(horizontal = 16.dp)
            .padding(bottom = LuxDimens.dockBottomClearance),
    ) {
        MeTopActions(onOpenSearch = onOpenSearch, onOpenSettings = onOpenSettings)
        MeProfileHeader(avatarCoverUri = avatarCover, recentCount = recentTracks.size, likedCount = likedTrackIds.size)
        Spacer(modifier = Modifier.height(18.dp))
        MeAssetStrip(
            likedCount = likedTrackIds.size,
            localCount = localTracks.size,
            recentCount = recentTracks.size,
            onOpenLiked = { onOpenPlaylist(SystemPlaylistId.LOVE) },
            onOpenLocal = onOpenLocalSongs,
            onOpenDownloads = { onShowNotice(downloadNotice) },
            onOpenRecent = onOpenRecent,
        )
        Spacer(modifier = Modifier.height(16.dp))
        MePlaylistTabs(
            selectedGroup = selectedGroup,
            mineCount = minePlaylists.size,
            favCount = favPlaylists.size,
            onSelectGroup = { selectedGroup = it },
            onCreatePlaylist = onRequestCreatePlaylist,
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (visiblePlaylists.isEmpty()) {
            MeEmptyPlaylistsCard(isFavoritesTab = selectedGroup == 1, onClick = onRequestCreatePlaylist)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                visiblePlaylists.forEach { playlist ->
                    MePlaylistRow(playlist = playlist, onClick = { onOpenPlaylist(playlist.id) })
                }
            }
        }
    }
}

@Composable
private fun MeTopActions(
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
            Modifier
                .size(LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onOpenSearch),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LuxIcons.Search,
                contentDescription = "搜索",
                tint = palette.ink,
                modifier = Modifier.size(20.dp),
            )
        }
        Box(
            modifier =
            Modifier
                .size(LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onOpenSettings),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LuxIcons.Gear,
                contentDescription = "设置",
                tint = palette.ink,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun MeProfileHeader(
    avatarCoverUri: String?,
    recentCount: Int,
    likedCount: Int,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier =
            Modifier
                .size(54.dp)
                .clip(CircleShape)
                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
        ) {
            PlayerCoverArt(
                coverUri = avatarCoverUri,
                cornerRadius = 27.dp,
                modifier = Modifier.fillMaxSize(),
                placeholderIconSize = 24.dp,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.me_local_user),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.me_sync_idle),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accentInk,
                    modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(palette.accentSoft)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(R.string.me_stats_summary, recentCount, likedCount),
                fontSize = 11.5.sp,
                color = palette.muted,
            )
        }
    }
}

@Composable
private fun MeAssetStrip(
    likedCount: Int,
    localCount: Int,
    recentCount: Int,
    onOpenLiked: () -> Unit,
    onOpenLocal: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenRecent: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val items =
        listOf(
            Triple(LuxIcons.heart(filled = true), palette.like, R.string.me_asset_love to likedCount),
            Triple(LuxIcons.Folder, palette.accentInk, R.string.me_asset_local to localCount),
            Triple(LuxIcons.Download, palette.accentInk, R.string.me_asset_download to 0),
            Triple(LuxIcons.Clock, palette.accentInk, R.string.me_asset_recent to recentCount),
        )
    val actions = listOf(onOpenLiked, onOpenLocal, onOpenDownloads, onOpenRecent)

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { index, (icon: ImageVector, tint: Color, textPair: Pair<Int, Int>) ->
            Column(
                modifier =
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = actions[index])
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
                Text(
                    text = stringResource(textPair.first),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.ink,
                )
                Text(text = textPair.second.toString(), fontSize = 10.sp, color = palette.muted)
            }
        }
    }
}

@Composable
private fun MePlaylistTabs(
    selectedGroup: Int,
    mineCount: Int,
    favCount: Int,
    onSelectGroup: (Int) -> Unit,
    onCreatePlaylist: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val labels = listOf(stringResource(R.string.me_tab_mine, mineCount), stringResource(R.string.me_tab_fav, favCount))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
            labels.forEachIndexed { index, label ->
                val selected = selectedGroup == index
                Column(
                    modifier =
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(role = Role.Tab) { onSelectGroup(index) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = label,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) palette.ink else palette.muted,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier =
                        Modifier
                            .width(16.dp)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(if (selected) palette.accent else Color.Transparent),
                    )
                }
            }
        }
        Box(
            modifier =
            Modifier
                .size(LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onCreatePlaylist),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LuxIcons.Plus,
                contentDescription = stringResource(R.string.me_create_playlist),
                tint = palette.ink,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun MePlaylistRow(
    playlist: Playlist,
    onClick: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val originLabel =
        when (playlist.origin) {
            PlaylistOrigin.SYSTEM -> "系统列表"
            PlaylistOrigin.USER_LOCAL -> "本机歌单"
            PlaylistOrigin.ONLINE_IMPORTED -> "在线导入"
            PlaylistOrigin.LX_SYNCED -> "已同步"
        }
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PlayerCoverArt(
            coverUri = playlist.coverUri,
            cornerRadius = 8.dp,
            modifier = Modifier.size(50.dp),
            placeholderIconSize = 20.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${playlist.trackCount} 首 · $originLabel",
                fontSize = 11.sp,
                color = palette.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = LuxIcons.ChevronRight,
            contentDescription = null,
            tint = palette.quiet,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun MeEmptyPlaylistsCard(
    isFavoritesTab: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paperRaised)
            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
            .clickable(enabled = !isFavoritesTab, role = Role.Button, onClick = onClick)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(palette.placeholder),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isFavoritesTab) LuxIcons.MusicNote else LuxIcons.Plus,
                contentDescription = null,
                tint = palette.muted,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            val emptyTitleRes = if (isFavoritesTab) R.string.me_fav_empty_title else R.string.playlist_empty_title
            val emptyDescRes = if (isFavoritesTab) R.string.me_fav_empty_desc else R.string.playlist_empty_desc
            Text(text = stringResource(emptyTitleRes), style = LuxType.rowTitle, color = palette.ink)
            Text(text = stringResource(emptyDescRes), style = LuxType.meta, color = palette.muted)
        }
    }
}
