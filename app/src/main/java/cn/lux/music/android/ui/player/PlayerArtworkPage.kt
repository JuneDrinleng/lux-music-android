package cn.lux.music.android.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.domain.model.PlaybackAction
import cn.lux.music.android.domain.model.PlaybackUiState
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.domain.model.TrackSource
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.components.SourceTag
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kyant.backdrop.Backdrop

@Composable
internal fun PlayerArtworkPage(
    backdrop: Backdrop,
    playbackState: PlaybackUiState,
    isLiked: Boolean,
    showTranslation: Boolean,
    showRoma: Boolean,
    onToggleTranslation: () -> Unit,
    onToggleRoma: () -> Unit,
    onOpenLyrics: () -> Unit,
    onToggleLike: (Track) -> Unit,
    onOpenAddToPlaylist: (Track) -> Unit,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onOpenQueue: () -> Unit,
    onQuickActionFeedback: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val track = playbackState.currentTrack
    val sourceLabel =
        if (track == null) {
            ""
        } else if (track.source == TrackSource.LOCAL) {
            "本地"
        } else {
            track.source.shortLabel
        }
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = LuxDimens.pageGutter),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val coverSize = minOf(maxWidth - 16.dp, maxHeight - 246.dp).coerceIn(160.dp, 310.dp)
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                ArtworkHeroCard(track?.coverUri, playbackState.isPlaying, coverSize, onOpenLyrics)
                Spacer(modifier = Modifier.height(12.dp))
                TrackInfoAndActionsRow(
                    track = track,
                    isLiked = isLiked,
                    onToggleLike = onToggleLike,
                    onOpenComments = { onQuickActionFeedback("评论区将在后续版本接入") },
                    onOpenAddToPlaylist = onOpenAddToPlaylist,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LyricPreview(
                    lyrics = playbackState.lyrics,
                    activeIndex = playbackState.activeLyricIndex,
                    showTranslation = showTranslation,
                    showRoma = showRoma,
                    onToggleTranslation = onToggleTranslation,
                    onToggleRoma = onToggleRoma,
                    onOpenLyrics = onOpenLyrics,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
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
internal fun PlayerCoverArt(
    coverUri: String?,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    placeholderIconSize: Dp = 44.dp,
) {
    val palette = LocalLuxPalette.current
    val context = LocalContext.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier =
        modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(palette.accent, palette.accentSoft))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = LuxIcons.MusicNote,
            contentDescription = null,
            tint = palette.onAccent,
            modifier = Modifier.size(placeholderIconSize),
        )
        if (!coverUri.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(coverUri).crossfade(280).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun ArtworkHeroCard(
    coverUri: String?,
    isPlaying: Boolean,
    size: Dp,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isPlaying) 1.01f else 0.97f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 260f),
        label = "artworkPlayingScale",
    )
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier =
        Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(elevation = 24.dp, shape = shape, clip = false)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        PlayerCoverArt(
            coverUri = coverUri,
            cornerRadius = 18.dp,
            modifier = Modifier.fillMaxSize(),
            placeholderIconSize = 64.dp,
        )
    }
}

@Composable
private fun TrackInfoAndActionsRow(
    track: Track?,
    isLiked: Boolean,
    onToggleLike: (Track) -> Unit,
    onOpenComments: () -> Unit,
    onOpenAddToPlaylist: (Track) -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track?.title ?: "未在播放",
                fontSize = 21.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            TrackArtistSubtitle(track = track)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LabeledActionIcon(
                icon = LuxIcons.heart(isLiked),
                label = if (isLiked) "1" else "喜欢",
                contentDescription = if (isLiked) "取消喜欢" else "喜欢",
                tint = if (isLiked) palette.like else Color.White,
                enabled = track != null,
                onClick = { if (track != null) onToggleLike(track) },
            )
            LabeledActionIcon(
                icon = LuxIcons.Comment,
                label = "评论",
                contentDescription = "评论",
                tint = Color.White,
                enabled = track != null,
                onClick = onOpenComments,
            )
            Box(
                modifier =
                Modifier
                    .size(LuxDimens.playerButtonTap)
                    .clip(CircleShape)
                    .clickable(enabled = track != null, role = Role.Button) {
                        if (track != null) onOpenAddToPlaylist(track)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LuxIcons.PlaylistAdd,
                    contentDescription = "添加到歌单",
                    tint = if (track != null) Color.White else Color.White.copy(alpha = 0.35f),
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}

@Composable
private fun TrackArtistSubtitle(track: Track?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f, fill = false),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = track?.artist ?: "Lux Music · 液态玻璃",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = LuxIcons.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.65f),
                modifier = Modifier.size(14.dp),
            )
        }
        if (track != null) {
            if (track.source != TrackSource.LOCAL) {
                SourceTag(source = track.source)
            } else {
                Box(
                    modifier =
                    Modifier
                        .border(
                            width = 0.8.dp,
                            color = Color.White.copy(alpha = 0.42f),
                            shape = RoundedCornerShape(4.dp),
                        )
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = "本地",
                        fontSize = 9.sp,
                        lineHeight = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.90f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LabeledActionIcon(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val activeTint = if (enabled) tint else Color.White.copy(alpha = 0.35f)
    Column(
        modifier =
        Modifier
            .widthIn(min = LuxDimens.playerButtonTap)
            .heightIn(min = LuxDimens.playerButtonTap)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = activeTint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 9.5.sp,
            lineHeight = 11.sp,
            color = if (enabled) Color.White.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.30f),
            maxLines = 1,
        )
    }
}
