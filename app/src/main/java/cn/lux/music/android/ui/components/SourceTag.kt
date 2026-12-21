package cn.lux.music.android.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.domain.model.TrackSource
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.sourceTagColor

@Composable
internal fun SourceTag(
    source: TrackSource,
    modifier: Modifier = Modifier,
) {
    if (source == TrackSource.LOCAL) return
    val palette = LocalLuxPalette.current
    val tagColor = sourceTagColor(source = source, isDark = palette.isDark)
    Box(
        modifier =
        modifier
            .border(width = 1.dp, color = tagColor, shape = RoundedCornerShape(3.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp),
    ) {
        Text(
            text = source.shortLabel,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Bold,
            color = tagColor,
        )
    }
}
