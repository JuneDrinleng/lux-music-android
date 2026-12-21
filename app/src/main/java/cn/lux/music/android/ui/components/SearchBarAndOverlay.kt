package cn.lux.music.android.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.R
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

private val searchSources = listOf("全部", "本地", "自定义源")

@Composable
internal fun TopSearchCapsule(
    backdrop: Backdrop,
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxPalette.current
    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.35f else 0.10f)
    val innerColor = Color.White.copy(alpha = if (palette.isDark) 0.18f else 0.48f)
    Row(
        modifier =
        modifier
            .fillMaxWidth()
            .height(34.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(refractionHeight = 10.dp.toPx(), refractionAmount = 20.dp.toPx(), depthEffect = true)
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 14.dp, color = shadowColor) },
                innerShadow = { InnerShadow(radius = 4.dp, color = innerColor) },
                onDrawSurface = { drawRect(palette.glassTint) },
            )
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = LuxIcons.Search,
            contentDescription = null,
            tint = palette.muted,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = hint,
            fontSize = 12.5.sp,
            color = palette.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = LuxIcons.Mic,
            contentDescription = null,
            tint = palette.muted,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
internal fun SearchOverlay(
    localTracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlayTrack: (tracks: List<Track>, index: Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedSource by rememberSaveable { mutableStateOf(searchSources.first()) }
    val filteredTracks =
        remember(localTracks, query, selectedSource) {
            if (selectedSource == searchSources.last()) {
                emptyList()
            } else {
                val needle = query.trim().lowercase()
                if (needle.isEmpty()) {
                    localTracks
                } else {
                    localTracks.filter { track ->
                        track.title.lowercase().contains(needle) ||
                            track.artist.lowercase().contains(needle) ||
                            track.album.lowercase().contains(needle)
                    }
                }
            }
        }

    val topInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    BackHandler(onBack = onDismiss)
    Box(
        modifier =
        Modifier
            .fillMaxSize()
            .background(palette.paper)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(topInsets)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            SearchInputHeader(query = query, onQueryChange = { query = it }, onDismiss = onDismiss)
            Spacer(modifier = Modifier.height(12.dp))
            SearchSourceChips(selectedSource = selectedSource, onSelectSource = { selectedSource = it })
            Spacer(modifier = Modifier.height(10.dp))
            if (selectedSource == searchSources.last()) {
                SearchOnlineNoticeCard()
            } else {
                SearchResultList(
                    tracks = filteredTracks,
                    currentTrackId = currentTrackId,
                    isPlaying = isPlaying,
                    onPlayAt = { index -> onPlayTrack(filteredTracks, index) },
                    onAddToPlaylist = onAddToPlaylist,
                )
            }
        }
    }
}

@Composable
private fun SearchInputHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SearchInputField(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier =
            Modifier
                .heightIn(min = LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onDismiss)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.search_cancel),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = palette.ink,
            )
        }
    }
}

@Composable
private fun SearchInputField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier =
        modifier
            .height(38.dp)
            .clip(CircleShape)
            .background(palette.paperRaised)
            .border(1.dp, palette.hairline, CircleShape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = LuxIcons.Search,
            contentDescription = null,
            tint = palette.muted,
            modifier = Modifier.size(15.dp),
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_hint),
                    fontSize = 13.sp,
                    color = palette.quiet,
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = LuxType.body.copy(fontSize = 13.sp, color = palette.ink),
                cursorBrush = SolidColor(palette.ink),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier =
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onQueryChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LuxIcons.Close,
                    contentDescription = "清除搜索词",
                    tint = palette.muted,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun SearchSourceChips(
    selectedSource: String,
    onSelectSource: (String) -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        searchSources.forEach { source ->
            val selected = source == selectedSource
            Box(
                modifier =
                Modifier
                    .clip(CircleShape)
                    .background(if (selected) palette.accent else palette.paperRaised)
                    .border(0.8.dp, if (selected) palette.accent else palette.hairline, CircleShape)
                    .clickable(role = Role.Tab) { onSelectSource(source) }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(
                    text = source,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) palette.onAccent else palette.muted,
                )
            }
        }
    }
}

@Composable
private fun SearchResultList(
    tracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlayAt: (Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
) {
    val palette = LocalLuxPalette.current
    if (tracks.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
            Text(text = stringResource(R.string.search_empty), style = LuxType.body, color = palette.muted)
        }
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        itemsIndexed(items = tracks, key = { _, track -> track.id }) { index, track ->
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

@Composable
private fun SearchOnlineNoticeCard() {
    val palette = LocalLuxPalette.current
    Box(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paperRaised)
            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
            .padding(18.dp),
    ) {
        Text(text = stringResource(R.string.search_online_hint), style = LuxType.body, color = palette.muted)
    }
}
