package cn.lux.music.android.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.R
import cn.lux.music.android.domain.model.PlaybackUiState
import cn.lux.music.android.ui.player.PlayerCoverArt
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

@Composable
internal fun GlassDock(
    backdrop: Backdrop,
    playbackState: PlaybackUiState,
    tabs: List<Int>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeDrawing = WindowInsets.safeDrawing
    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LiquidMiniPlayer(
            backdrop = backdrop,
            playbackState = playbackState,
            onOpenPlayer = onOpenPlayer,
            onTogglePlayPause = onTogglePlayPause,
            onOpenQueue = onOpenQueue,
        )
        LiquidBottomTabs(
            backdrop = backdrop,
            tabs = tabs,
            selectedTab = selectedTab,
            onSelectTab = onSelectTab,
        )
    }
}

@Composable
private fun LiquidMiniPlayer(
    backdrop: Backdrop,
    playbackState: PlaybackUiState,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenQueue: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.42f else 0.14f)
    val innerColor = Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.48f)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "miniPlayerGlassScale",
    )
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(14.dp.toPx(), 28.dp.toPx(), depthEffect = true)
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 20.dp, color = shadowColor) },
                innerShadow = { InnerShadow(radius = 6.dp, color = innerColor) },
                layerBlock = {
                    scaleX = pressScale
                    scaleY = pressScale
                },
                onDrawSurface = { drawRect(palette.glassTint) },
            )
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onOpenPlayer)
            .padding(start = 5.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MiniPlayerRowContent(
            playbackState = playbackState,
            onTogglePlayPause = onTogglePlayPause,
            onOpenQueue = onOpenQueue,
        )
    }
}

@Composable
private fun MiniPlayerRowContent(
    playbackState: PlaybackUiState,
    onTogglePlayPause: () -> Unit,
    onOpenQueue: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val track = playbackState.currentTrack
    val progress =
        if (playbackState.durationMs > 0L) {
            (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    val emptyTitle = stringResource(R.string.nothing_playing)
    val emptyHint = stringResource(R.string.player_ready_hint)
    val displayLine =
        buildAnnotatedString {
            withStyle(SpanStyle(color = palette.ink, fontWeight = FontWeight.SemiBold)) {
                append(track?.title ?: emptyTitle)
            }
            withStyle(SpanStyle(color = palette.muted)) { append(" - ${track?.artist ?: emptyHint}") }
        }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RotatingMiniCover(coverUri = track?.coverUri, trackKey = track?.id, isPlaying = playbackState.isPlaying)
        Text(
            text = displayLine,
            fontSize = 12.5.sp,
            lineHeight = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        CircularProgressPlayButton(
            isPlaying = playbackState.isPlaying,
            progress = progress,
            onClick = onTogglePlayPause,
        )
        Box(
            modifier =
            Modifier
                .size(LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onOpenQueue),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LuxIcons.Queue,
                contentDescription = "播放队列",
                tint = palette.ink,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun RotatingMiniCover(
    coverUri: String?,
    trackKey: String?,
    isPlaying: Boolean,
) {
    val rotation = remember(trackKey) { Animatable(0f) }
    LaunchedEffect(isPlaying, trackKey) {
        if (isPlaying) {
            val start = rotation.value % 360f
            rotation.snapTo(start)
            rotation.animateTo(
                targetValue = start + 360f,
                animationSpec = infiniteRepeatable(tween(durationMillis = 22_000, easing = LinearEasing)),
            )
        }
    }
    Box(
        modifier =
        Modifier
            .size(38.dp)
            .graphicsLayer { rotationZ = rotation.value }
            .clip(CircleShape)
            .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
    ) {
        PlayerCoverArt(
            coverUri = coverUri,
            cornerRadius = 19.dp,
            modifier = Modifier.fillMaxSize(),
            placeholderIconSize = 18.dp,
        )
    }
}

@Composable
private fun CircularProgressPlayButton(
    isPlaying: Boolean,
    progress: Float,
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
        Canvas(modifier = Modifier.size(32.dp)) {
            drawCircle(color = palette.hairline, style = Stroke(width = 2.dp.toPx()))
            if (progress > 0f) {
                drawArc(
                    color = palette.accent,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
        Icon(
            imageVector = if (isPlaying) LuxIcons.Pause else LuxIcons.Play,
            contentDescription = if (isPlaying) "暂停" else "播放",
            tint = palette.ink,
            modifier = Modifier.size(12.dp),
        )
    }
}

@Composable
private fun LiquidBottomTabs(
    backdrop: Backdrop,
    tabs: List<Int>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    val palette = LocalLuxPalette.current
    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.42f else 0.14f)
    val innerColor = Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.48f)
    BoxWithConstraints(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(54.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(18.dp.toPx(), 36.dp.toPx(), depthEffect = true)
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 20.dp, color = shadowColor) },
                innerShadow = { InnerShadow(radius = 6.dp, color = innerColor) },
                onDrawSurface = { drawRect(palette.glassTint) },
            )
            .padding(4.dp),
    ) {
        val tabWidth = maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedTab,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
            label = "glassTabIndicator",
        )
        Box(
            modifier =
            Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(palette.glassIndicator),
        )
        Row(modifier = Modifier.fillMaxSize().selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEachIndexed { index, labelRes ->
                BottomTabItem(
                    index = index,
                    label = stringResource(labelRes),
                    selected = selectedTab == index,
                    onClick = { onSelectTab(index) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomTabItem(
    index: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxPalette.current
    val icon =
        when (index) {
            0 -> LuxIcons.home(selected)
            1 -> LuxIcons.hall(selected)
            2 -> LuxIcons.radar(selected)
            else -> LuxIcons.me(selected)
        }
    val tint = if (selected) palette.accentInk else palette.muted
    Column(
        modifier =
        modifier
            .fillMaxHeight()
            .clip(CircleShape)
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
        )
    }
}
