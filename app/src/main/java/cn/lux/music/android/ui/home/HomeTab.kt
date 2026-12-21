package cn.lux.music.android.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.R
import cn.lux.music.android.domain.model.Playlist
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.components.TopSearchCapsule
import cn.lux.music.android.ui.components.TrackRow
import cn.lux.music.android.ui.player.PlayerCoverArt
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType
import com.kyant.backdrop.Backdrop

private val homeChannels =
    listOf(R.string.home_sub_rec, R.string.home_sub_chart, R.string.home_sub_noise, R.string.home_sub_radar)

@Composable
internal fun HomeTab(
    backdrop: Backdrop,
    localTracks: List<Track>,
    recentTracks: List<Track>,
    playlists: List<Playlist>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onSelectTab: (Int) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLocalSongs: () -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onPlayTracks: (tracks: List<Track>, startIndex: Int, listId: String?, listName: String?) -> Unit,
) {
    val palette = LocalLuxPalette.current
    val safeDrawing = WindowInsets.safeDrawing
    var selectedChannel by rememberSaveable { mutableIntStateOf(0) }
    val pool = remember(localTracks, recentTracks) { localTracks.ifEmpty { recentTracks } }

    Column(
        modifier =
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .padding(bottom = LuxDimens.dockBottomClearance),
    ) {
        HomeChannelBar(
            selectedChannel = selectedChannel,
            onSelectChannel = { idx ->
                when (idx) {
                    0 -> selectedChannel = 0
                    1 -> onSelectTab(1)
                    else -> onSelectTab(2)
                }
            },
            onOpenSearch = onOpenSearch,
            onOpenSettings = onOpenSettings,
        )
        TopSearchCapsule(
            backdrop = backdrop,
            hint = stringResource(R.string.home_search_hint),
            onClick = onOpenSearch,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
        Text(
            text = stringResource(R.string.home_greeting_user),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = palette.ink,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
        )
        HomeHeroCards(pool, recentTracks, onPlayTracks, onOpenLocalSongs)
        Spacer(modifier = Modifier.height(20.dp))
        HomeFeaturedPlaylists(playlists, pool, onOpenPlaylist, onOpenLocalSongs, onPlayTracks)
        Spacer(modifier = Modifier.height(20.dp))
        HomeListeningPager(pool, currentTrackId, isPlaying, onPlayTracks, onOpenLocalSongs)
    }
}

@Composable
private fun HomeChannelBar(
    selectedChannel: Int,
    onSelectChannel: (Int) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.Bottom) {
            homeChannels.forEachIndexed { index, labelRes ->
                val selected = selectedChannel == index
                Column(
                    modifier =
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(role = Role.Tab) { onSelectChannel(index) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(labelRes),
                        fontSize = if (selected) 21.sp else 15.5.sp,
                        lineHeight = if (selected) 25.sp else 20.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (selected) palette.ink else palette.muted,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier =
                        Modifier
                            .width(16.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(if (selected) palette.accent else Color.Transparent),
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            HomeChannelActionButton(LuxIcons.Wave, "听歌识曲与搜索", onOpenSearch)
            HomeChannelActionButton(LuxIcons.Menu, "设置与菜单", onOpenSettings)
        }
    }
}

@Composable
private fun HomeChannelActionButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Box(
        modifier =
        Modifier
            .size(LuxDimens.playerButtonTap)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = description, tint = palette.ink, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun HomeHeroCards(
    tracks: List<Track>,
    recentTracks: List<Track>,
    onPlayTracks: (tracks: List<Track>, startIndex: Int, listId: String?, listName: String?) -> Unit,
    onOpenLocalSongs: () -> Unit,
) {
    val leadTrack = recentTracks.firstOrNull() ?: tracks.firstOrNull()
    val dailyTracks = tracks.take(30)
    val thirdTrack = tracks.getOrNull(2) ?: tracks.lastOrNull()
    val guessLabel = stringResource(R.string.home_hero_guess)
    val dailyLabel = stringResource(R.string.home_hero_daily)
    val millionLabel = stringResource(R.string.home_hero_million)

    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            val title = leadTrack?.let { "${it.title} · ${it.artist}" } ?: stringResource(R.string.home_empty_title)
            HomeHeroCard(
                width = 198.dp,
                badge = guessLabel,
                title = title,
                subtitle = stringResource(R.string.home_hero_guess_sub),
                coverUri = leadTrack?.coverUri,
                highlightValue = null,
            ) {
                val startIdx = tracks.indexOfFirst { it.id == leadTrack?.id }
                when {
                    startIdx >= 0 -> onPlayTracks(tracks, startIdx, "home_guess", guessLabel)
                    leadTrack != null -> onPlayTracks(listOf(leadTrack), 0, "home_guess", guessLabel)
                    else -> onOpenLocalSongs()
                }
            }
        }
        item {
            HomeHeroCard(
                width = 124.dp,
                badge = dailyLabel,
                title = null,
                subtitle = stringResource(R.string.home_hero_daily_sub),
                coverUri = dailyTracks.getOrNull(1)?.coverUri ?: leadTrack?.coverUri,
                highlightValue = dailyTracks.size.coerceAtLeast(1).toString(),
            ) {
                if (dailyTracks.isNotEmpty()) {
                    onPlayTracks(dailyTracks, 0, "home_daily", dailyLabel)
                } else {
                    onOpenLocalSongs()
                }
            }
        }
        item {
            HomeHeroCard(
                width = 124.dp,
                badge = millionLabel,
                title = thirdTrack?.title ?: millionLabel,
                subtitle = stringResource(R.string.home_hero_million_sub),
                coverUri = thirdTrack?.coverUri,
                highlightValue = null,
            ) {
                if (tracks.isNotEmpty()) {
                    onPlayTracks(tracks, tracks.indexOf(thirdTrack).coerceAtLeast(0), "home_picks", millionLabel)
                } else {
                    onOpenLocalSongs()
                }
            }
        }
    }
}

@Composable
private fun HomeHeroCard(
    width: Dp,
    badge: String,
    title: String?,
    subtitle: String,
    coverUri: String?,
    highlightValue: String?,
    onClick: () -> Unit,
) {
    val overlay = Brush.verticalGradient(listOf(Color.Black.copy(0.16f), Color.Black.copy(0.72f)))
    Box(
        modifier =
        Modifier
            .width(width)
            .height(118.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        PlayerCoverArt(coverUri, 12.dp, Modifier.fillMaxSize(), placeholderIconSize = 36.dp)
        Box(modifier = Modifier.fillMaxSize().background(overlay).padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = badge,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(0.30f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
                if (title != null && highlightValue == null) {
                    Box(
                        modifier = Modifier.size(26.dp).clip(CircleShape).background(Color.White.copy(0.28f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(LuxIcons.Play, null, tint = Color.White, modifier = Modifier.size(11.dp))
                    }
                }
            }
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                if (highlightValue != null) {
                    Text(highlightValue, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                } else if (title != null) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    color = Color.White.copy(0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun HomeFeaturedPlaylists(
    playlists: List<Playlist>,
    tracks: List<Track>,
    onOpenPlaylist: (String) -> Unit,
    onOpenLocalSongs: () -> Unit,
    onPlayTracks: (tracks: List<Track>, startIndex: Int, listId: String?, listName: String?) -> Unit,
) {
    val palette = LocalLuxPalette.current
    val featured =
        remember(playlists, tracks) {
            if (playlists.size >= 3) {
                playlists.take(3).mapIndexed { i, p ->
                    Triple(p.id, p.name, p.coverUri ?: tracks.getOrNull(i)?.coverUri)
                }
            } else {
                listOf(
                    Triple("mix_0", "深夜纯音 · 液态玻璃", tracks.getOrNull(0)?.coverUri),
                    Triple("mix_1", "本地精选 · 无损典藏", tracks.getOrNull(1)?.coverUri),
                    Triple("mix_2", "舒缓旋律 · 耳机时刻", tracks.getOrNull(2)?.coverUri),
                )
            }
        }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_section_playlists),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = palette.ink,
            )
            Row(
                modifier = Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onOpenLocalSongs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = stringResource(R.string.home_more), fontSize = 11.5.sp, color = palette.muted)
                Icon(
                    imageVector = LuxIcons.ChevronRight,
                    contentDescription = null,
                    tint = palette.muted,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            featured.forEachIndexed { index, (id, title, coverUri) ->
                val countBadge =
                    playlists.firstOrNull { it.id == id }?.let { "${it.trackCount} 首" } ?: "${tracks.size} 首"
                HomeFeaturedPlaylistCard(
                    title = title,
                    coverUri = coverUri,
                    countBadge = countBadge,
                    onClick = {
                        if (playlists.any { it.id == id }) {
                            onOpenPlaylist(id)
                        } else if (tracks.isNotEmpty()) {
                            onPlayTracks(tracks, index.coerceAtMost(tracks.lastIndex), id, title)
                        } else {
                            onOpenLocalSongs()
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HomeFeaturedPlaylistCard(
    title: String,
    coverUri: String?,
    countBadge: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxPalette.current
    Column(modifier = modifier.clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button, onClick = onClick)) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp))) {
            PlayerCoverArt(coverUri, 10.dp, Modifier.fillMaxSize(), placeholderIconSize = 28.dp)
            val grad = Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.56f)))
            Row(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(grad)
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(LuxIcons.Play, null, tint = Color.White, modifier = Modifier.size(8.dp))
                    Text(countBadge, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
                Box(
                    modifier = Modifier.size(20.dp).clip(CircleShape).background(Color.White.copy(0.86f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(LuxIcons.Play, null, tint = Color(0xFF111827), modifier = Modifier.size(8.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.5.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Medium,
            color = palette.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HomeListeningPager(
    tracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlayTracks: (tracks: List<Track>, startIndex: Int, listId: String?, listName: String?) -> Unit,
    onOpenLocalSongs: () -> Unit,
) {
    val sectionTitle = stringResource(R.string.home_section_listening)
    val pages = remember(tracks) { tracks.take(9).chunked(3) }

    Column(modifier = Modifier.fillMaxWidth()) {
        HomeListeningHeader(
            sectionTitle = sectionTitle,
            showSwipeHint = pages.size > 1,
            onPlayAll = {
                if (tracks.isNotEmpty()) onPlayTracks(tracks, 0, "home_listening", sectionTitle) else onOpenLocalSongs()
            },
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (pages.isEmpty()) {
            HomeEmptyLibraryCard(onOpenLocalSongs = onOpenLocalSongs)
            return
        }
        val pagerState = rememberPagerState(pageCount = { pages.size })
        val pad = PaddingValues(horizontal = 16.dp)
        HorizontalPager(state = pagerState, contentPadding = pad, pageSpacing = 12.dp) { pageIdx ->
            val chunk = pages[pageIdx]
            Column(modifier = Modifier.fillMaxWidth()) {
                chunk.forEachIndexed { rowIdx, track ->
                    TrackRow(
                        track = track,
                        isCurrent = track.id == currentTrackId,
                        isPlaying = isPlaying,
                        onClick = { onPlayTracks(tracks, pageIdx * 3 + rowIdx, "home_listening", sectionTitle) },
                        showDivider = rowIdx < chunk.lastIndex,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeListeningHeader(
    sectionTitle: String,
    showSwipeHint: Boolean,
    onPlayAll: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = sectionTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.ink)
            Row(
                modifier =
                Modifier
                    .clip(CircleShape)
                    .background(palette.accentSoft)
                    .clickable(role = Role.Button, onClick = onPlayAll)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(LuxIcons.Play, null, tint = palette.accentInk, modifier = Modifier.size(9.dp))
                Text(
                    text = stringResource(R.string.home_play_all),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accentInk,
                )
            }
        }
        if (showSwipeHint) {
            Text(text = stringResource(R.string.home_swipe_more), fontSize = 11.sp, color = palette.muted)
        }
    }
}

@Composable
private fun HomeEmptyLibraryCard(onOpenLocalSongs: () -> Unit) {
    val palette = LocalLuxPalette.current
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paperRaised)
            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onOpenLocalSongs)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(text = stringResource(R.string.home_empty_title), style = LuxType.rowTitle, color = palette.ink)
        Text(text = stringResource(R.string.home_empty_desc), style = LuxType.meta, color = palette.muted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.home_empty_cta),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = palette.accentInk,
        )
    }
}
