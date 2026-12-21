package cn.lux.music.android.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.domain.model.TrackSource
import cn.lux.music.android.ui.player.PlayerCoverArt
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens

@Composable
internal fun TrackRow(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    onMoreClick: (() -> Unit)? = null,
) {
    val palette = LocalLuxPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(modifier = Modifier.size(48.dp)) {
                PlayerCoverArt(
                    coverUri = track.coverUri,
                    cornerRadius = 8.dp,
                    modifier = Modifier.fillMaxSize(),
                    placeholderIconSize = 20.dp,
                )
                if (isCurrent) TrackEqualizerOverlay(isPlaying = isPlaying, barColor = palette.accent)
            }
            TrackRowMeta(track = track, isCurrent = isCurrent, modifier = Modifier.weight(1f))
            Box(modifier = Modifier.size(LuxDimens.playerButtonTap), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isCurrent && isPlaying) LuxIcons.Pause else LuxIcons.Play,
                    contentDescription = if (isCurrent && isPlaying) "暂停" else "播放",
                    tint = if (isCurrent) palette.accentInk else palette.muted,
                    modifier = Modifier.size(14.dp),
                )
            }
            if (onMoreClick != null) {
                Box(
                    modifier =
                    Modifier
                        .size(LuxDimens.playerButtonTap)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onMoreClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LuxIcons.MoreVert,
                        contentDescription = "更多操作",
                        tint = palette.muted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        if (showDivider) Hairline()
    }
}

@Composable
private fun TrackRowMeta(
    track: Track,
    isCurrent: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxPalette.current
    val subtitle = if (track.album.isNotBlank()) "${track.artist} · ${track.album}" else track.artist
    Column(modifier = modifier) {
        Text(
            text = track.title,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
            color = if (isCurrent) palette.accentInk else palette.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (track.source != TrackSource.LOCAL) SourceTag(source = track.source) else LocalMicroBadge()
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                color = palette.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LocalMicroBadge() {
    val palette = LocalLuxPalette.current
    Box(
        modifier =
        Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(palette.accentSoft.copy(alpha = 0.45f))
            .border(0.8.dp, palette.accentInk.copy(alpha = 0.65f), RoundedCornerShape(3.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp),
    ) {
        Text(
            text = "本地",
            fontSize = 8.5.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Bold,
            color = palette.accentInk,
        )
    }
}

@Composable
private fun TrackEqualizerOverlay(
    isPlaying: Boolean,
    barColor: Color,
) {
    val ratios =
        if (isPlaying) {
            val transition = rememberInfiniteTransition(label = "trackRowEq")
            val bar1 by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
                label = "rowEq1",
            )
            val bar2 by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(420, 120, easing = LinearEasing), RepeatMode.Reverse),
                label = "rowEq2",
            )
            val bar3 by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(380, 220, easing = LinearEasing), RepeatMode.Reverse),
                label = "rowEq3",
            )
            listOf(bar1, bar2, bar3)
        } else {
            listOf(0.55f, 0.85f, 0.45f)
        }
    Box(
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha = 0.36f)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            modifier = Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            ratios.forEach { ratio ->
                Box(modifier = Modifier.width(2.5.dp).height(14.dp * ratio).clip(CircleShape).background(barColor))
            }
        }
    }
}
