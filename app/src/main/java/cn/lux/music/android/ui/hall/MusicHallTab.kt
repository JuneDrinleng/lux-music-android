package cn.lux.music.android.ui.hall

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.R
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.components.TrackRow
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType

private data class HallChartSpec(
    val titleRes: Int,
    val startColor: Color,
    val endColor: Color,
    val offset: Int,
)

private val chartSpecs =
    listOf(
        HallChartSpec(R.string.hall_chart_hot, Color(0xFF1B4332), Color(0xFF0B1D15), 0),
        HallChartSpec(R.string.hall_chart_soar, Color(0xFF1E3A8A), Color(0xFF0F172A), 1),
        HallChartSpec(R.string.hall_chart_new, Color(0xFF831843), Color(0xFF3B0720), 2),
    )

@Composable
internal fun MusicHallTab(
    localTracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onOpenSearch: () -> Unit,
    onOpenLocalSongs: () -> Unit,
    onPlayTracks: (tracks: List<Track>, startIndex: Int, listId: String?, listName: String?) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val safeDrawing = WindowInsets.safeDrawing
    val batch3Notice = stringResource(R.string.batch3_notice)
    val batch5Notice = stringResource(R.string.batch5_notice)

    Column(
        modifier =
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .padding(bottom = LuxDimens.dockBottomClearance),
    ) {
        HallHeader(onOpenSearch = onOpenSearch)
        Spacer(modifier = Modifier.height(10.dp))
        HallShortcutGrid(
            onOpenLocalSongs = onOpenLocalSongs,
            onShowChartNotice = { onShowNotice(batch3Notice) },
            onShowRadioNotice = { onShowNotice(batch5Notice) },
        )
        Spacer(modifier = Modifier.height(18.dp))
        HallChartsCarousel(
            tracks = localTracks,
            onPlayTracks = onPlayTracks,
            onShowNotice = { onShowNotice(batch3Notice) },
        )
        Spacer(modifier = Modifier.height(20.dp))
        HallNewTracksSection(
            tracks = localTracks.take(8),
            currentTrackId = currentTrackId,
            isPlaying = isPlaying,
            onPlayAt = { idx -> onPlayTracks(localTracks, idx, "hall_new", "新歌速递") },
            onAddToPlaylist = onAddToPlaylist,
            onOpenLocalSongs = onOpenLocalSongs,
        )
    }
}

@Composable
private fun HallHeader(onOpenSearch: () -> Unit) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.hall_title),
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.ink,
        )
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
    }
}

@Composable
private fun HallShortcutGrid(
    onOpenLocalSongs: () -> Unit,
    onShowChartNotice: () -> Unit,
    onShowRadioNotice: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val shortcuts =
        listOf(
            Triple(LuxIcons.Chart, stringResource(R.string.hall_shortcut_chart), onShowChartNotice),
            Triple(LuxIcons.hall(filled = false), stringResource(R.string.hall_shortcut_playlist), onShowChartNotice),
            Triple(LuxIcons.Radio, stringResource(R.string.hall_shortcut_radio), onShowRadioNotice),
            Triple(LuxIcons.Wave, stringResource(R.string.hall_shortcut_new), onShowChartNotice),
            Triple(LuxIcons.Folder, stringResource(R.string.hall_shortcut_local), onOpenLocalSongs),
        )
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        shortcuts.forEach { (icon: ImageVector, label: String, action: () -> Unit) ->
            Column(
                modifier =
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = action)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(palette.accentSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.ink, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HallChartsCarousel(
    tracks: List<Track>,
    onPlayTracks: (tracks: List<Track>, startIndex: Int, listId: String?, listName: String?) -> Unit,
    onShowNotice: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.hall_section_peak),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = palette.ink,
            )
            Row(
                modifier = Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onShowNotice),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = stringResource(R.string.hall_all_charts), fontSize = 11.5.sp, color = palette.muted)
                Icon(
                    imageVector = LuxIcons.ChevronRight,
                    contentDescription = null,
                    tint = palette.muted,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(chartSpecs) { _, spec ->
                val title = stringResource(spec.titleRes)
                val chartTracks =
                    if (tracks.isEmpty()) {
                        emptyList()
                    } else {
                        List(minOf(3, tracks.size)) { rank -> tracks[(spec.offset + rank) % tracks.size] }
                    }
                HallChartCard(
                    title = title,
                    brush = Brush.linearGradient(listOf(spec.startColor, spec.endColor)),
                    chartTracks = chartTracks,
                    onPlayAt = { rank ->
                        if (chartTracks.isNotEmpty()) {
                            onPlayTracks(chartTracks, rank, "hall_${spec.offset}", title)
                        } else {
                            onShowNotice()
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun HallChartCard(
    title: String,
    brush: Brush,
    chartTracks: List<Track>,
    onPlayAt: (Int) -> Unit,
) {
    Column(
        modifier =
        Modifier
            .width(240.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(brush)
            .clickable(role = Role.Button) { onPlayAt(0) }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Box(
                modifier = Modifier.size(24.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LuxIcons.Play,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(9.dp),
                )
            }
        }
        if (chartTracks.isEmpty()) {
            Text(
                text = stringResource(R.string.batch3_notice),
                fontSize = 11.5.sp,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 2,
            )
        } else {
            chartTracks.forEachIndexed { rank, track ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) { onPlayAt(rank) },
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${rank + 1}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                    Text(
                        text = track.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(text = track.artist, fontSize = 11.sp, color = Color.White.copy(alpha = 0.68f), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun HallNewTracksSection(
    tracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlayAt: (Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onOpenLocalSongs: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(
            text = stringResource(R.string.hall_section_new),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = palette.ink,
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (tracks.isEmpty()) {
            Box(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.paperRaised)
                    .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onOpenLocalSongs)
                    .padding(16.dp),
            ) {
                Text(text = stringResource(R.string.hall_empty_tracks), style = LuxType.meta, color = palette.muted)
            }
        } else {
            tracks.forEachIndexed { index, track ->
                TrackRow(
                    track = track,
                    isCurrent = track.id == currentTrackId,
                    isPlaying = isPlaying,
                    onClick = { onPlayAt(index) },
                    showDivider = index < tracks.lastIndex,
                    onMoreClick = { onAddToPlaylist(track) },
                )
            }
        }
    }
}
