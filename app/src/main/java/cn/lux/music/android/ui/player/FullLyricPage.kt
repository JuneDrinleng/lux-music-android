package cn.lux.music.android.ui.player

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.domain.model.LyricDocument
import cn.lux.music.android.domain.model.LyricLine
import cn.lux.music.android.domain.model.PlaybackAction
import cn.lux.music.android.domain.model.PlaybackUiState
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.domain.model.TrackSource
import cn.lux.music.android.ui.components.LuxIcons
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
import kotlinx.coroutines.delay

@Composable
internal fun FullLyricPage(
    backdrop: Backdrop,
    playbackState: PlaybackUiState,
    isLiked: Boolean,
    showTranslation: Boolean,
    showRoma: Boolean,
    onShowOriginalOnly: () -> Unit,
    onToggleTranslation: () -> Unit,
    onToggleRoma: () -> Unit,
    onImportLrc: () -> Unit,
    onToggleLike: (Track) -> Unit,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
    onQuickActionFeedback: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var pendingSeekIndex by remember { mutableIntStateOf(-1) }
    val lyrics = playbackState.lyrics
    val lines = lyrics.lines
    val activeIndex = playbackState.activeLyricIndex
    val seekToLine: (LyricLine) -> Unit = { line ->
        pendingSeekIndex = -1
        onPlaybackAction(PlaybackAction.SeekTo((line.timeMs - lyrics.offsetMs).coerceAtLeast(0L)))
    }

    LaunchedEffect(activeIndex, listState.isScrollInProgress, pendingSeekIndex) {
        if (!listState.isScrollInProgress && pendingSeekIndex == -1 && activeIndex in lines.indices) {
            listState.animateScrollToItem(index = (activeIndex - 2).coerceAtLeast(0))
        }
    }
    LaunchedEffect(pendingSeekIndex) {
        if (pendingSeekIndex != -1) {
            delay(3500L)
            pendingSeekIndex = -1
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = LuxDimens.pageGutter)) {
            LyricCompactHeader(playbackState.currentTrack, isLiked, onToggleLike)
            Spacer(modifier = Modifier.height(10.dp))
            LyricToolbarRow(
                lyrics, showTranslation, showRoma, playbackState.currentTrack != null,
                onShowOriginalOnly, onToggleTranslation, onToggleRoma, onImportLrc,
                { shareLyrics(context, playbackState.currentTrack, lyrics) },
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (lines.isEmpty()) {
                LyricEmptyState(hasTrack = playbackState.currentTrack != null, onImportLrc = onImportLrc)
            } else {
                LyricLinesColumn(
                    listState,
                    lines,
                    activeIndex,
                    showTranslation,
                    showRoma,
                    { index, line -> if (pendingSeekIndex == index) seekToLine(line) else pendingSeekIndex = index },
                    Modifier.weight(1f).fillMaxWidth(),
                )
            }
        }
        LyricFloatingTransport(
            backdrop = backdrop,
            playbackState = playbackState,
            pendingSeekLine = lines.getOrNull(pendingSeekIndex),
            onQuickSeek = { timeMs ->
                pendingSeekIndex = -1
                onPlaybackAction(PlaybackAction.SeekTo(timeMs))
            },
            onPlaybackAction = onPlaybackAction,
            onOpenQueue = onOpenQueue,
            onQuickActionFeedback = onQuickActionFeedback,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun LyricLinesColumn(
    listState: LazyListState,
    lines: List<LyricLine>,
    activeIndex: Int,
    showTranslation: Boolean,
    showRoma: Boolean,
    onTapLine: (Int, LyricLine) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(top = 18.dp, bottom = 220.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        itemsIndexed(items = lines, key = { index, line -> "$index:${line.timeMs}" }) { index, line ->
            LyricLineItem(
                line = line,
                isActive = index == activeIndex,
                showTranslation = showTranslation,
                showRoma = showRoma,
                onClick = { onTapLine(index, line) },
            )
        }
    }
}

@Composable
private fun LyricFloatingTransport(
    backdrop: Backdrop,
    playbackState: PlaybackUiState,
    pendingSeekLine: LyricLine?,
    onQuickSeek: (Long) -> Unit,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onOpenQueue: () -> Unit,
    onQuickActionFeedback: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val track = playbackState.currentTrack
    val sourceLabel =
        when {
            track == null -> ""
            track.source == TrackSource.LOCAL -> "本地"
            else -> track.source.shortLabel
        }
    var renderedSeekLine by remember { mutableStateOf<LyricLine?>(null) }
    if (pendingSeekLine != null) renderedSeekLine = pendingSeekLine
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = LuxDimens.pageGutter),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedVisibility(visible = pendingSeekLine != null, enter = fadeIn(), exit = fadeOut()) {
            val seekLine = pendingSeekLine ?: renderedSeekLine
            if (seekLine != null) {
                val seekTimeMs = (seekLine.timeMs - playbackState.lyrics.offsetMs).coerceAtLeast(0L)
                QuickSeekPill(
                    backdrop = backdrop,
                    timeMs = seekTimeMs,
                    onSeek = { onQuickSeek(seekTimeMs) },
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        PlayerTransport(
            backdrop = backdrop,
            isPlaying = playbackState.isPlaying,
            positionMs = playbackState.positionMs,
            durationMs = playbackState.durationMs,
            playMode = playbackState.playMode,
            sourceLabel = sourceLabel,
            onSeek = { onPlaybackAction(PlaybackAction.SeekTo(it)) },
            onTogglePlayPause = { onPlaybackAction(PlaybackAction.TogglePlayPause) },
            onPrevious = { onPlaybackAction(PlaybackAction.PlayPrevious) },
            onNext = { onPlaybackAction(PlaybackAction.PlayNext) },
            onCyclePlayMode = { onPlaybackAction(PlaybackAction.CyclePlayMode) },
            onOpenQueue = onOpenQueue,
            onUtilityFeedback = onQuickActionFeedback,
        )
    }
}

@Composable
private fun LyricCompactHeader(
    track: Track?,
    isLiked: Boolean,
    onToggleLike: (Track) -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerCoverArt(
            coverUri = track?.coverUri,
            cornerRadius = 10.dp,
            modifier = Modifier.size(48.dp),
            placeholderIconSize = 20.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track?.title ?: "未在播放",
                style = LuxType.rowTitle,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track?.artist ?: "Lux Music",
                style = LuxType.meta,
                color = Color.White.copy(alpha = 0.70f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier =
            Modifier
                .size(LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(enabled = track != null, role = Role.Button) {
                    if (track != null) onToggleLike(track)
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LuxIcons.heart(isLiked),
                contentDescription = if (isLiked) "取消喜欢" else "喜欢",
                tint = when {
                    track == null -> Color.White.copy(alpha = 0.30f)
                    isLiked -> palette.like
                    else -> Color.White
                },
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun LyricToolbarRow(
    lyrics: LyricDocument,
    showTranslation: Boolean,
    showRoma: Boolean,
    hasTrack: Boolean,
    onShowOriginalOnly: () -> Unit,
    onToggleTranslation: () -> Unit,
    onToggleRoma: () -> Unit,
    onImportLrc: () -> Unit,
    onShare: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LyricToolbarPill(
            label = "原文",
            selected = !(showTranslation && lyrics.hasTranslation) && !(showRoma && lyrics.hasRoma),
            enabled = true,
            onClick = onShowOriginalOnly,
        )
        LyricToolbarPill(
            label = "译",
            selected = showTranslation && lyrics.hasTranslation,
            enabled = lyrics.hasTranslation,
            onClick = onToggleTranslation,
        )
        LyricToolbarPill(
            label = "音",
            selected = showRoma && lyrics.hasRoma,
            enabled = lyrics.hasRoma,
            onClick = onToggleRoma,
        )
        LyricToolbarPill(
            label = "导入 .lrc",
            icon = LuxIcons.Upload,
            selected = false,
            enabled = hasTrack,
            onClick = onImportLrc,
        )
        LyricToolbarPill(
            label = "分享",
            icon = LuxIcons.Share,
            selected = false,
            enabled = hasTrack,
            onClick = onShare,
        )
    }
}

@Composable
private fun LyricToolbarPill(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
) {
    val palette = LocalLuxPalette.current
    val bgColor =
        when {
            !enabled -> Color.White.copy(alpha = 0.06f)
            selected -> palette.accent
            else -> Color.White.copy(alpha = 0.14f)
        }
    val fgColor =
        when {
            !enabled -> Color.White.copy(alpha = 0.30f)
            selected -> palette.onAccent
            else -> Color.White
        }
    Box(
        modifier =
        Modifier
            .heightIn(min = LuxDimens.playerButtonTap)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
            Modifier
                .height(30.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(
                    width = 0.5.dp,
                    color = if (selected) Color.Transparent else Color.White.copy(alpha = 0.22f),
                    shape = CircleShape,
                )
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = fgColor, modifier = Modifier.size(15.dp))
            }
            Text(text = label, style = LuxType.meta.copy(fontWeight = FontWeight.Bold), color = fgColor)
        }
    }
}

@Composable
private fun LyricLineItem(
    line: LyricLine,
    isActive: Boolean,
    showTranslation: Boolean,
    showRoma: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier =
            Modifier
                .padding(top = 6.dp)
                .width(3.dp)
                .height(if (isActive) 24.dp else 16.dp)
                .clip(CircleShape)
                .background(if (isActive) palette.accent else Color.Transparent),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = line.text,
                fontSize = if (isActive) 26.sp else 17.sp,
                lineHeight = if (isActive) 33.sp else 24.sp,
                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (isActive) Color.White else Color.White.copy(alpha = 0.42f),
            )
            val translation = line.translation?.takeIf { showTranslation && it.isNotBlank() }
            if (translation != null) {
                Text(
                    text = translation,
                    fontSize = 13.5.sp,
                    color = if (isActive) Color.White.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.36f),
                )
            }
            val roma = line.roma?.takeIf { showRoma && it.isNotBlank() }
            if (roma != null) {
                Text(
                    text = roma,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = if (isActive) 0.56f else 0.30f),
                )
            }
        }
    }
}

@Composable
private fun QuickSeekPill(
    backdrop: Backdrop,
    timeMs: Long,
    onSeek: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier =
        Modifier
            .heightIn(min = LuxDimens.playerButtonTap)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    vibrancy()
                    blur(10.dp.toPx())
                    lens(12.dp.toPx(), 24.dp.toPx(), depthEffect = true)
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 16.dp, color = Color.Black.copy(alpha = 0.42f)) },
                innerShadow = { InnerShadow(radius = 4.dp, color = Color.White.copy(alpha = 0.22f)) },
                onDrawSurface = { drawRect(Color(0xFF181A20).copy(alpha = 0.76f)) },
            )
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onSeek)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = LuxIcons.Play,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = "从此处播放 · ${formatTimecode(timeMs)}",
            style = LuxType.meta.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
    }
}

@Composable
private fun LyricEmptyState(
    hasTrack: Boolean,
    onImportLrc: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(text = "LYRICS · EMPTY", style = LuxType.eyebrow, color = Color.White.copy(alpha = 0.55f))
        Text(text = "暂无歌词", style = LuxType.h2, color = Color.White)
        Text(
            text = "可导入本地 .lrc 歌词文件，系统将自动同步滚动。",
            style = LuxType.body,
            color = Color.White.copy(alpha = 0.68f),
        )
        if (hasTrack) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier =
                Modifier
                    .heightIn(min = LuxDimens.playerButtonTap)
                    .clip(CircleShape)
                    .background(palette.accent)
                    .clickable(role = Role.Button, onClick = onImportLrc)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "导入 .lrc 歌词",
                    style = LuxType.body.copy(fontWeight = FontWeight.Bold),
                    color = palette.onAccent,
                )
            }
        }
    }
}

private fun shareLyrics(
    context: Context,
    track: Track?,
    lyrics: LyricDocument,
) {
    if (track == null) return
    val header = "${track.title} - ${track.artist}"
    val body =
        if (lyrics.lines.isNotEmpty()) {
            lyrics.lines.joinToString(separator = "\n") { it.text }
        } else {
            "正在收听：$header"
        }
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, header)
            putExtra(Intent.EXTRA_TEXT, "$header\n\n$body")
        }
    context.startActivity(Intent.createChooser(intent, "分享歌词"))
}
