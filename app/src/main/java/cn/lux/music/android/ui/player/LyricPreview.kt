package cn.lux.music.android.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.domain.model.LyricDocument
import cn.lux.music.android.domain.model.LyricLine
import cn.lux.music.android.ui.theme.LocalLuxPalette

private val OutCubicEasing = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

@Immutable
internal data class LyricTierSpec(
    val neighborHeightDp: Float,
    val currentHeightDp: Float,
    val neighborFontSp: Float,
    val currentFontSp: Float,
    val extraHeightDp: Float,
) {
    val linesViewportHeightDp: Float
        get() = neighborHeightDp + currentHeightDp + neighborHeightDp + extraHeightDp
}

internal object LyricPreviewMetrics {
    const val SLOT_HEIGHT_DP = 160f
    const val LINES_HEIGHT_DP = 108f
    const val CONTROLS_GAP_DP = 8f
    const val CONTROLS_HEIGHT_DP = 44f
    const val EXTRA_LINE_HEIGHT_DP = 18f
    const val EXTRA_FONT_SP = 13f
    const val RESIZE_DURATION_MS = 200
    const val LINE_TRANSITION_DURATION_MS = 280

    fun tierMetrics(extraCount: Float): LyricTierSpec {
        val clamped = extraCount.coerceIn(0f, 2f)
        val neighborHeight =
            if (clamped <= 1f) lerp(32f, 27f, clamped) else lerp(27f, 22f, clamped - 1f)
        val neighborFont =
            if (clamped <= 1f) lerp(17f, 16f, clamped) else lerp(16f, 14f, clamped - 1f)
        val extraHeight = clamped * EXTRA_LINE_HEIGHT_DP
        val currentHeight = LINES_HEIGHT_DP - neighborHeight * 2f - extraHeight
        val currentFont =
            if (clamped <= 1f) lerp(24f, 22f, clamped) else lerp(22f, 19f, clamped - 1f)
        return LyricTierSpec(
            neighborHeightDp = neighborHeight,
            currentHeightDp = currentHeight,
            neighborFontSp = neighborFont,
            currentFontSp = currentFont,
            extraHeightDp = extraHeight,
        )
    }

    fun lineTransitionStep(
        neighborHeight: Float,
        currentHeight: Float,
    ): Float = (neighborHeight + currentHeight) / 2f

    private fun lerp(
        start: Float,
        stop: Float,
        fraction: Float,
    ): Float = start + (stop - start) * fraction
}

@Composable
internal fun LyricPreview(
    lyrics: LyricDocument,
    activeIndex: Int,
    showTranslation: Boolean,
    showRoma: Boolean,
    onToggleTranslation: () -> Unit,
    onToggleRoma: () -> Unit,
    onOpenLyrics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (lyrics.lines.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth().height(LyricPreviewMetrics.SLOT_HEIGHT_DP.dp))
        return
    }
    val currentLine = lyrics.lines.getOrNull(activeIndex)
    val activeTranslation = showTranslation && !currentLine?.translation.isNullOrBlank()
    val activeRoma = showRoma && !currentLine?.roma.isNullOrBlank()
    val targetExtraCount = (if (activeTranslation) 1f else 0f) + (if (activeRoma) 1f else 0f)
    val animatedExtraCount by animateFloatAsState(
        targetValue = targetExtraCount,
        animationSpec = tween(LyricPreviewMetrics.RESIZE_DURATION_MS, easing = OutCubicEasing),
        label = "lyricTierResize",
    )
    val tier = LyricPreviewMetrics.tierMetrics(animatedExtraCount)
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .height(LyricPreviewMetrics.SLOT_HEIGHT_DP.dp)
            .clip(cardShape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(width = 0.5.dp, color = Color.White.copy(alpha = 0.16f), shape = cardShape)
            .padding(horizontal = 14.dp),
    ) {
        LyricPreviewViewport(
            lines = lyrics.lines,
            activeIndex = activeIndex,
            tier = tier,
            showTranslation = showTranslation,
            showRoma = showRoma,
            onOpenLyrics = onOpenLyrics,
        )
        Spacer(modifier = Modifier.height(LyricPreviewMetrics.CONTROLS_GAP_DP.dp))
        LyricControlPills(
            hasTranslation = lyrics.hasTranslation,
            hasRoma = lyrics.hasRoma,
            showTranslation = showTranslation,
            showRoma = showRoma,
            onToggleTranslation = onToggleTranslation,
            onToggleRoma = onToggleRoma,
        )
    }
}

@Composable
private fun LyricPreviewViewport(
    lines: List<LyricLine>,
    activeIndex: Int,
    tier: LyricTierSpec,
    showTranslation: Boolean,
    showRoma: Boolean,
    onOpenLyrics: () -> Unit,
) {
    var prevLines by remember { mutableStateOf<List<LyricLine>?>(null) }
    var prevIndex by remember { mutableIntStateOf(-1) }
    var outgoingIndex by remember { mutableIntStateOf(-1) }
    val transition = remember { Animatable(1f) }

    LaunchedEffect(lines, activeIndex) {
        val shouldAnimate =
            prevLines === lines &&
                activeIndex == prevIndex + 1 &&
                prevIndex in lines.indices &&
                activeIndex in lines.indices
        if (shouldAnimate) {
            outgoingIndex = prevIndex
            transition.snapTo(0f)
            transition.animateTo(
                targetValue = 1f,
                animationSpec = tween(LyricPreviewMetrics.LINE_TRANSITION_DURATION_MS, easing = OutCubicEasing),
            )
            outgoingIndex = -1
        } else {
            outgoingIndex = -1
            transition.snapTo(1f)
        }
        prevLines = lines
        prevIndex = activeIndex
    }

    val progress = transition.value
    val stepDp = LyricPreviewMetrics.lineTransitionStep(tier.neighborHeightDp, tier.currentHeightDp)

    Box(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(LyricPreviewMetrics.LINES_HEIGHT_DP.dp)
            .clipToBounds()
            .clickable(onClick = onOpenLyrics),
    ) {
        if (outgoingIndex in lines.indices && progress < 1f) {
            LyricFrameContent(
                lines,
                outgoingIndex,
                tier,
                showTranslation,
                showRoma,
                Modifier.graphicsLayer {
                    translationY = -stepDp.dp.toPx() * progress
                    alpha = 1f - progress
                },
            )
        }
        LyricFrameContent(
            lines,
            activeIndex,
            tier,
            showTranslation,
            showRoma,
            Modifier.graphicsLayer {
                if (outgoingIndex in lines.indices && progress < 1f) {
                    translationY = (stepDp + tier.extraHeightDp).dp.toPx() * (1f - progress)
                    alpha = progress
                }
            },
        )
    }
}

@Composable
private fun LyricFrameContent(
    lines: List<LyricLine>,
    centerIndex: Int,
    tier: LyricTierSpec,
    showTranslation: Boolean,
    showRoma: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxPalette.current
    val currentLine = lines.getOrNull(centerIndex)
    val translation = if (showTranslation) currentLine?.translation?.takeIf { it.isNotBlank() } else null
    val roma = if (showRoma) currentLine?.roma?.takeIf { it.isNotBlank() } else null

    Column(
        modifier = modifier.fillMaxWidth().height(LyricPreviewMetrics.LINES_HEIGHT_DP.dp),
        verticalArrangement = Arrangement.Bottom,
    ) {
        LyricSingleLine(
            text = lines.getOrNull(centerIndex - 1)?.text.orEmpty(),
            heightDp = tier.neighborHeightDp,
            fontSp = tier.neighborFontSp,
            color = Color.White.copy(alpha = 0.45f),
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(tier.currentHeightDp.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier =
                Modifier
                    .width(3.dp)
                    .fillMaxHeight(0.62f)
                    .clip(CircleShape)
                    .background(if (currentLine != null) palette.accent else Color.White.copy(alpha = 0.25f)),
            )
            Text(
                text = currentLine?.text.orEmpty(),
                fontSize = tier.currentFontSp.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (translation != null) {
            LyricSingleLine(
                text = translation,
                heightDp = LyricPreviewMetrics.EXTRA_LINE_HEIGHT_DP,
                fontSp = LyricPreviewMetrics.EXTRA_FONT_SP,
                color = Color.White.copy(alpha = 0.72f),
            )
        }
        if (roma != null) {
            LyricSingleLine(
                text = roma,
                heightDp = LyricPreviewMetrics.EXTRA_LINE_HEIGHT_DP,
                fontSp = LyricPreviewMetrics.EXTRA_FONT_SP,
                color = Color.White.copy(alpha = 0.55f),
            )
        }
        LyricSingleLine(
            text = lines.getOrNull(centerIndex + 1)?.text.orEmpty(),
            heightDp = tier.neighborHeightDp,
            fontSp = tier.neighborFontSp,
            color = Color.White.copy(alpha = 0.45f),
        )
    }
}

@Composable
private fun LyricSingleLine(
    text: String,
    heightDp: Float,
    fontSp: Float,
    color: Color,
) {
    Box(
        modifier = Modifier.fillMaxWidth().height(heightDp.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            fontSize = fontSp.sp,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LyricControlPills(
    hasTranslation: Boolean,
    hasRoma: Boolean,
    showTranslation: Boolean,
    showRoma: Boolean,
    onToggleTranslation: () -> Unit,
    onToggleRoma: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(LyricPreviewMetrics.CONTROLS_HEIGHT_DP.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LyricOptionPill(
            label = "译",
            selected = showTranslation && hasTranslation,
            enabled = hasTranslation,
            onClick = onToggleTranslation,
        )
        LyricOptionPill(
            label = "音",
            selected = showRoma && hasRoma,
            enabled = hasRoma,
            onClick = onToggleRoma,
        )
    }
}

@Composable
private fun LyricOptionPill(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val backgroundColor =
        when {
            !enabled -> Color.White.copy(alpha = 0.06f)
            selected -> palette.accent
            else -> Color.White.copy(alpha = 0.16f)
        }
    val textColor =
        when {
            !enabled -> Color.White.copy(alpha = 0.30f)
            selected -> palette.onAccent
            else -> Color.White
        }
    Box(
        modifier =
        Modifier
            .widthIn(min = 48.dp)
            .height(LyricPreviewMetrics.CONTROLS_HEIGHT_DP.dp)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
            Modifier
                .height(26.dp)
                .widthIn(min = 38.dp)
                .clip(CircleShape)
                .background(backgroundColor)
                .border(
                    width = 0.5.dp,
                    color = if (selected) Color.Transparent else Color.White.copy(alpha = 0.22f),
                    shape = CircleShape,
                )
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
            )
        }
    }
}
