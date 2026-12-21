package cn.lux.music.android.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import cn.lux.music.android.ui.theme.LocalLuxPalette
import java.util.Locale
import kotlin.math.roundToLong

internal fun clampSeekProgress(progress: Float): Float = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)

internal fun formatTimecode(positionMs: Long): String {
    val totalSeconds = (positionMs.coerceAtLeast(0L) / 1000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

@Composable
internal fun SeekBar(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onScrubPositionChange: (Long?) -> Unit = {},
) {
    val enabled = durationMs > 0L
    val liveProgress =
        if (enabled) clampSeekProgress(positionMs.toFloat() / durationMs.toFloat()) else 0f
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    val displayProgress = if (isDragging) dragProgress else liveProgress

    Box(
        modifier =
        modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(enabled, durationMs) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val fraction = clampSeekProgress(offset.x / size.width.toFloat())
                    onSeek((fraction * durationMs).roundToLong())
                }
            }
            .pointerInput(enabled, durationMs) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        dragProgress = clampSeekProgress(offset.x / size.width.toFloat())
                        onScrubPositionChange((dragProgress * durationMs).roundToLong())
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragProgress = clampSeekProgress(change.position.x / size.width.toFloat())
                        onScrubPositionChange((dragProgress * durationMs).roundToLong())
                    },
                    onDragEnd = {
                        val target = (dragProgress * durationMs).roundToLong()
                        isDragging = false
                        onScrubPositionChange(null)
                        onSeek(target)
                    },
                    onDragCancel = {
                        isDragging = false
                        onScrubPositionChange(null)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        SeekBarTrackCanvas(progress = displayProgress, isDragging = isDragging)
    }
}

@Composable
private fun SeekBarTrackCanvas(
    progress: Float,
    isDragging: Boolean,
) {
    val palette = LocalLuxPalette.current
    Canvas(modifier = Modifier.fillMaxWidth().height(44.dp)) {
        val centerY = size.height / 2f
        val baseThumbRadius = 4.5.dp.toPx()
        val thumbRadius = if (isDragging) 5.5.dp.toPx() else baseThumbRadius
        val trackStroke = 2.5.dp.toPx()
        val usableWidth = (size.width - baseThumbRadius * 2f).coerceAtLeast(1f)
        val startX = baseThumbRadius
        val activeX = startX + usableWidth * progress
        drawLine(
            color = Color.White.copy(alpha = 0.25f),
            start = Offset(startX, centerY),
            end = Offset(startX + usableWidth, centerY),
            strokeWidth = trackStroke,
            cap = StrokeCap.Round,
        )
        if (progress > 0f) {
            drawLine(
                color = Color.White,
                start = Offset(startX, centerY),
                end = Offset(activeX, centerY),
                strokeWidth = trackStroke,
                cap = StrokeCap.Round,
            )
        }
        drawCircle(
            color = Color.White,
            radius = thumbRadius,
            center = Offset(activeX, centerY),
        )
        drawCircle(
            color = palette.accent,
            radius = (thumbRadius * 0.42f).coerceAtLeast(1f),
            center = Offset(activeX, centerY),
        )
    }
}
