package cn.lux.music.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType

@Composable
internal fun MagTopBar(
    eyebrow: String,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = LuxDimens.topBarMarginTop),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = eyebrow.uppercase(), style = LuxType.eyebrow, color = palette.eyebrow)
        trailing?.invoke()
    }
}

@Composable
internal fun Hairline() {
    val palette = LocalLuxPalette.current
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.hairline))
}

@Composable
internal fun SectionHeader(
    title: String,
    meta: String,
    topGap: Dp = LuxDimens.ruleGapCompact,
) {
    val palette = LocalLuxPalette.current
    Spacer(modifier = Modifier.height(topGap))
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.ink))
    Spacer(modifier = Modifier.height(LuxDimens.ruleToSection))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(text = title, style = LuxType.section, color = palette.ink)
        Text(text = meta.uppercase(), style = LuxType.sectionMeta, color = palette.eyebrow)
    }
    Spacer(modifier = Modifier.height(LuxDimens.sectionToList))
}

@Composable
internal fun SettingRow(
    glyph: String,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .heightIn(min = LuxDimens.settingRowMinHeight)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
            Modifier
                .size(LuxDimens.iconBlock)
                .clip(RoundedCornerShape(8.dp))
                .background(iconTint),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = glyph, style = LuxType.rowTitle, color = palette.ink)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = LuxType.rowTitle,
                color = palette.list,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = LuxType.meta,
                color = palette.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(text = "›", style = LuxType.section, color = palette.quiet)
    }
}

@Composable
internal fun OptionRow(
    title: String,
    selected: Boolean,
    swatch: Color,
    onClick: () -> Unit,
    showDivider: Boolean = true,
) {
    val palette = LocalLuxPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = LuxDimens.optionRowMinHeight)
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier =
                Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(swatch),
            )
            Text(
                text = title,
                style = LuxType.rowTitle.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                ),
                color = if (selected) palette.ink else palette.option,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier =
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (selected) palette.accent else Color.Transparent),
            )
        }
        if (showDivider) Hairline()
    }
}
