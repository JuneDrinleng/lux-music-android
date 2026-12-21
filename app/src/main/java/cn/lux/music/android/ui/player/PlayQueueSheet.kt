package cn.lux.music.android.ui.player

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.lux.music.android.domain.model.PlayMode
import cn.lux.music.android.domain.model.PlaybackUiState
import cn.lux.music.android.domain.model.QueueEntry
import cn.lux.music.android.domain.model.SystemPlaylistId
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.ui.components.Hairline
import cn.lux.music.android.ui.components.LuxConfirmDialog
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.components.SourceTag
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
import java.util.Locale

@Composable
internal fun PlayQueueSheet(
    backdrop: Backdrop,
    playbackState: PlaybackUiState,
    onSelectIndex: (Int) -> Unit,
    onRemoveEntry: (String) -> Unit,
    onClearTempQueue: () -> Unit,
    onCyclePlayMode: () -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxPalette.current
    val queue = playbackState.queue
    val isTempQueue =
        playbackState.sourceListId == null || playbackState.sourceListId == SystemPlaylistId.TEMP
    var showClearConfirm by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        if (playbackState.currentIndex in queue.indices) {
            listState.scrollToItem((playbackState.currentIndex - 2).coerceAtLeast(0))
        }
    }

    BackHandler(onBack = onDismiss)
    BoxWithConstraints(
        modifier =
        modifier
            .fillMaxSize()
            .background(palette.scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        PlayQueueSheetCard(
            backdrop = backdrop,
            maxSheetHeight = maxHeight * 0.66f,
            playbackState = playbackState,
            isTempQueue = isTempQueue,
            listState = listState,
            onSelectIndex = onSelectIndex,
            onRemoveEntry = onRemoveEntry,
            onRequestClear = { showClearConfirm = true },
            onCyclePlayMode = onCyclePlayMode,
            onAddToPlaylist = onAddToPlaylist,
            onDismiss = onDismiss,
        )
        if (showClearConfirm) {
            LuxConfirmDialog(
                backdrop = backdrop,
                title = "清空临时队列",
                message = "确定清空当前临时播放队列中的所有歌曲吗？",
                confirmLabel = "清空",
                isDanger = true,
                onConfirm = {
                    showClearConfirm = false
                    onClearTempQueue()
                },
                onDismiss = { showClearConfirm = false },
            )
        }
    }
}

@Composable
private fun PlayQueueSheetCard(
    backdrop: Backdrop,
    maxSheetHeight: Dp,
    playbackState: PlaybackUiState,
    isTempQueue: Boolean,
    listState: LazyListState,
    onSelectIndex: (Int) -> Unit,
    onRemoveEntry: (String) -> Unit,
    onRequestClear: () -> Unit,
    onCyclePlayMode: () -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val sheetShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.45f else 0.16f)
    val innerColor = Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.56f)
    val queue = playbackState.queue
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .heightIn(max = maxSheetHeight)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { sheetShape },
                effects = {
                    vibrancy()
                    blur(14.dp.toPx())
                    lens(16.dp.toPx(), 32.dp.toPx(), depthEffect = true)
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 24.dp, color = shadowColor) },
                innerShadow = { InnerShadow(radius = 6.dp, color = innerColor) },
                onDrawSurface = { drawRect(palette.sheetGlassTint) },
            )
            .clip(sheetShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .padding(horizontal = LuxDimens.pageGutter, vertical = 12.dp),
    ) {
        Box(
            modifier =
            Modifier
                .align(Alignment.CenterHorizontally)
                .width(36.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(palette.hairline),
        )
        Spacer(modifier = Modifier.height(12.dp))
        PlayQueueHeader(
            count = queue.size,
            playMode = playbackState.playMode,
            canClear = isTempQueue && queue.isNotEmpty(),
            onCyclePlayMode = onCyclePlayMode,
            onRequestClear = onRequestClear,
            onDismiss = onDismiss,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Hairline()
        PlayQueueBody(
            queue = queue,
            currentIndex = playbackState.currentIndex,
            isPlaying = playbackState.isPlaying,
            isTempQueue = isTempQueue,
            listState = listState,
            onSelectIndex = onSelectIndex,
            onAddToPlaylist = onAddToPlaylist,
            onRemoveEntry = onRemoveEntry,
        )
    }
}

@Composable
private fun PlayQueueBody(
    queue: List<QueueEntry>,
    currentIndex: Int,
    isPlaying: Boolean,
    isTempQueue: Boolean,
    listState: LazyListState,
    onSelectIndex: (Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onRemoveEntry: (String) -> Unit,
) {
    if (queue.isEmpty()) {
        PlayQueueEmptyState()
        return
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 4.dp),
    ) {
        itemsIndexed(items = queue, key = { _, entry -> entry.entryId }) { index, entry ->
            PlayQueueItemRow(
                index = index,
                entry = entry,
                isCurrent = index == currentIndex,
                isPlaying = isPlaying,
                isTempQueue = isTempQueue,
                showDivider = index < queue.lastIndex,
                onSelect = { onSelectIndex(index) },
                onAddToPlaylist = { onAddToPlaylist(entry.track) },
                onRemove = { onRemoveEntry(entry.entryId) },
            )
        }
    }
}

@Composable
private fun PlayQueueHeader(
    count: Int,
    playMode: PlayMode,
    canClear: Boolean,
    onCyclePlayMode: () -> Unit,
    onRequestClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(text = "当前播放", style = LuxType.section, color = palette.display)
                Text(text = "($count)", style = LuxType.meta, color = palette.muted)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier =
                Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onCyclePlayMode)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = LuxIcons.loop(playMode),
                    contentDescription = null,
                    tint = palette.muted,
                    modifier = Modifier.size(16.dp),
                )
                Text(text = playModeLabel(playMode), style = LuxType.meta, color = palette.muted)
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (canClear) {
                PlayQueueHeaderAction("清空", palette.danger, onRequestClear)
            }
            PlayQueueHeaderAction("关闭", palette.ink, onDismiss)
        }
    }
}

@Composable
private fun PlayQueueHeaderAction(
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier =
        Modifier
            .heightIn(min = LuxDimens.playerButtonTap)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = LuxType.meta.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}

@Composable
private fun PlayQueueItemRow(
    index: Int,
    entry: QueueEntry,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isTempQueue: Boolean,
    showDivider: Boolean,
    onSelect: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRemove: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val track = entry.track
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .clickable(onClick = onSelect)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isCurrent) {
                AnimatedEqualizerBars(isPlaying = isPlaying, barColor = palette.accent)
            } else {
                Text(
                    text = String.format(Locale.US, "%02d", index + 1),
                    style = LuxType.timecode,
                    color = palette.faint,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = LuxType.rowTitle.copy(
                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                    ),
                    color = if (isCurrent) palette.accentInk else palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SourceTag(source = track.source)
                    Text(
                        text = track.artist,
                        style = LuxType.meta,
                        color = palette.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (isTempQueue) {
                PlayQueueRowTrailing(onAddToPlaylist = onAddToPlaylist, onRemove = onRemove)
            }
        }
        if (showDivider) Hairline()
    }
}

@Composable
private fun AnimatedEqualizerBars(
    isPlaying: Boolean,
    barColor: Color,
) {
    val ratios =
        if (isPlaying) {
            val transition = rememberInfiniteTransition(label = "queueEqualizer")
            val bar1 by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
                label = "eq1",
            )
            val bar2 by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(420, 120, easing = LinearEasing), RepeatMode.Reverse),
                label = "eq2",
            )
            val bar3 by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(380, 220, easing = LinearEasing), RepeatMode.Reverse),
                label = "eq3",
            )
            listOf(bar1, bar2, bar3)
        } else {
            listOf(0.55f, 0.85f, 0.45f)
        }
    Row(
        modifier = Modifier.width(16.dp).height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Bottom,
    ) {
        ratios.forEach { ratio ->
            Box(
                modifier =
                Modifier
                    .width(2.5.dp)
                    .height(14.dp * ratio)
                    .clip(CircleShape)
                    .background(barColor),
            )
        }
    }
}

@Composable
private fun PlayQueueRowTrailing(
    onAddToPlaylist: () -> Unit,
    onRemove: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier =
            Modifier
                .size(LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onAddToPlaylist),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LuxIcons.PlaylistAdd,
                contentDescription = "添加到歌单",
                tint = palette.muted,
                modifier = Modifier.size(19.dp),
            )
        }
        Box(
            modifier =
            Modifier
                .size(LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LuxIcons.Close,
                contentDescription = "从队列移除",
                tint = palette.muted,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@Composable
private fun PlayQueueEmptyState() {
    val palette = LocalLuxPalette.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(text = "QUEUE · EMPTY", style = LuxType.eyebrow, color = palette.eyebrow)
        Text(text = "当前播放队列为空", style = LuxType.section, color = palette.display)
        Text(text = "从曲库或歌单选择一首歌曲开始播放", style = LuxType.meta, color = palette.muted)
    }
}
