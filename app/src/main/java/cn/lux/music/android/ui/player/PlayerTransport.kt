package cn.lux.music.android.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.lux.music.android.domain.model.PlayMode
import cn.lux.music.android.ui.components.LuxIcons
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

internal fun playModeLabel(mode: PlayMode): String = when (mode) {
    PlayMode.LIST_LOOP -> "列表循环"
    PlayMode.RANDOM -> "随机播放"
    PlayMode.LIST_ORDER -> "顺序播放"
    PlayMode.SINGLE_LOOP -> "单曲循环"
    PlayMode.SINGLE_STOP -> "单曲停止"
}

@Composable
internal fun PlayerTransport(
    backdrop: Backdrop,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    playMode: PlayMode,
    onSeek: (Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCyclePlayMode: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
    sourceLabel: String = "",
    onUtilityFeedback: (String) -> Unit = {},
) {
    var scrubbingPositionMs by remember { mutableStateOf<Long?>(null) }
    val displayPositionMs = scrubbingPositionMs ?: positionMs

    Column(modifier = modifier.fillMaxWidth()) {
        SeekBar(
            positionMs = positionMs,
            durationMs = durationMs,
            onSeek = onSeek,
            onScrubPositionChange = { scrubbingPositionMs = it },
        )
        TimecodeRow(
            positionMs = displayPositionMs,
            durationMs = durationMs,
            sourceLabel = sourceLabel,
        )
        Spacer(modifier = Modifier.height(10.dp))
        TransportControlsRow(
            backdrop = backdrop,
            isPlaying = isPlaying,
            playMode = playMode,
            onTogglePlayPause = onTogglePlayPause,
            onPrevious = onPrevious,
            onNext = onNext,
            onCyclePlayMode = onCyclePlayMode,
            onOpenQueue = onOpenQueue,
        )
        Spacer(modifier = Modifier.height(4.dp))
        TransportUtilityBar(onUtilityFeedback = onUtilityFeedback)
    }
}

@Composable
private fun TimecodeRow(
    positionMs: Long,
    durationMs: Long,
    sourceLabel: String,
) {
    val labelColor = Color.White.copy(alpha = 0.62f)
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatTimecode(positionMs),
            style = LuxType.timecode,
            color = labelColor,
        )
        if (sourceLabel.isNotBlank()) {
            Text(
                text = sourceLabel,
                style = LuxType.timecode,
                color = labelColor,
            )
        }
        Text(
            text = formatTimecode(durationMs),
            style = LuxType.timecode,
            color = labelColor,
        )
    }
}

@Composable
private fun TransportControlsRow(
    backdrop: Backdrop,
    isPlaying: Boolean,
    playMode: PlayMode,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCyclePlayMode: () -> Unit,
    onOpenQueue: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TransportIconButton(
            icon = LuxIcons.loop(playMode),
            contentDescription = playModeLabel(playMode),
            tint = Color.White.copy(alpha = 0.85f),
            onClick = onCyclePlayMode,
            iconSize = 22.dp,
        )
        TransportIconButton(
            icon = LuxIcons.Prev,
            contentDescription = "上一首",
            tint = Color.White,
            onClick = onPrevious,
            iconSize = 26.dp,
        )
        PlayPauseHeroButton(
            backdrop = backdrop,
            isPlaying = isPlaying,
            onClick = onTogglePlayPause,
        )
        TransportIconButton(
            icon = LuxIcons.Next,
            contentDescription = "下一首",
            tint = Color.White,
            onClick = onNext,
            iconSize = 26.dp,
        )
        TransportIconButton(
            icon = LuxIcons.Queue,
            contentDescription = "播放队列",
            tint = Color.White.copy(alpha = 0.9f),
            onClick = onOpenQueue,
            iconSize = 22.dp,
        )
    }
}

@Composable
private fun PlayPauseHeroButton(
    backdrop: Backdrop,
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "playPauseScale",
    )
    Box(
        modifier =
        Modifier
            .size(62.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(14.dp.toPx(), 26.dp.toPx(), depthEffect = true)
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 18.dp, color = Color.Black.copy(alpha = 0.42f)) },
                innerShadow = { InnerShadow(radius = 4.dp, color = Color.White.copy(alpha = 0.45f)) },
                layerBlock = {
                    scaleX = scale
                    scaleY = scale
                },
                onDrawSurface = { drawRect(Color.White.copy(alpha = 0.95f)) },
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isPlaying) LuxIcons.Pause else LuxIcons.Play,
            contentDescription = if (isPlaying) "暂停" else "播放",
            tint = Color(0xFF111111),
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun TransportUtilityBar(onUtilityFeedback: (String) -> Unit) {
    val items =
        listOf(
            Triple(LuxIcons.Download, "离线缓存", "离线缓存将在后续版本接入"),
            Triple(LuxIcons.Equalizer, "音效", "音效均衡器将在后续版本接入"),
            Triple(LuxIcons.Clock, "定时", "定时停止将在后续版本接入"),
            Triple(LuxIcons.Wave, "白噪音", "白噪音混音将在后续版本接入"),
        )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { (icon, label, message) ->
            TransportIconButton(
                icon = icon,
                contentDescription = label,
                tint = Color.White.copy(alpha = 0.76f),
                onClick = { onUtilityFeedback(message) },
                iconSize = 20.dp,
            )
        }
    }
}

@Composable
private fun TransportIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    iconSize: Dp = 22.dp,
) {
    Box(
        modifier =
        Modifier
            .size(LuxDimens.playerButtonTap)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}
