package cn.lux.music.android.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.R
import cn.lux.music.android.ui.components.Hairline
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxThemeId
import cn.lux.music.android.ui.theme.LuxType
import cn.lux.music.android.ui.theme.luxPalette
import cn.lux.music.android.update.UpdateAction
import cn.lux.music.android.update.UpdateSection
import cn.lux.music.android.update.UpdateState
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

@Composable
internal fun SettingsScreen(
    selectedTheme: LuxThemeId,
    onSelectTheme: (LuxThemeId) -> Unit,
    updateState: UpdateState,
    onUpdateAction: (UpdateAction) -> Unit,
    onShowNotice: (String) -> Unit,
    onBack: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val batch3Notice = stringResource(R.string.batch3_notice)
    val batch4Notice = stringResource(R.string.batch4_notice)
    val topInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    val settingsBackdrop =
        rememberLayerBackdrop {
            drawRect(palette.paper)
            drawContent()
        }

    BackHandler(onBack = onBack)
    Box(
        modifier =
        Modifier
            .fillMaxSize()
            .background(palette.paper)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .layerBackdrop(settingsBackdrop)
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(topInsets)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsTopBar(backdrop = settingsBackdrop, onBack = onBack)
            SettingsThemeCard(selectedTheme = selectedTheme, onSelectTheme = onSelectTheme)
            Column(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.paperRaised)
                    .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp),
            ) {
                SettingsRowItem(
                    title = stringResource(R.string.settings_source_title),
                    subtitle = stringResource(R.string.settings_source_subtitle),
                    onClick = { onShowNotice(batch3Notice) },
                )
                Hairline()
                SettingsRowItem(
                    title = stringResource(R.string.settings_sync_title),
                    subtitle = stringResource(R.string.settings_sync_subtitle),
                    onClick = { onShowNotice(batch4Notice) },
                )
            }
            SettingsUpdatesCard(updateState = updateState, onUpdateAction = onUpdateAction)
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsTopBar(
    backdrop: Backdrop,
    onBack: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.38f else 0.12f)
    val innerColor = Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.48f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
            Modifier
                .size(LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                Modifier
                    .size(38.dp)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { CircleShape },
                        effects = {
                            vibrancy()
                            blur(8.dp.toPx())
                            lens(12.dp.toPx(), 24.dp.toPx(), depthEffect = true)
                        },
                        highlight = { Highlight.Default },
                        shadow = { Shadow(radius = 12.dp, color = shadowColor) },
                        innerShadow = { InnerShadow(radius = 4.dp, color = innerColor) },
                        onDrawSurface = { drawRect(palette.glassTint) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LuxIcons.ChevronRight,
                    contentDescription = "返回",
                    tint = palette.ink,
                    modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = 180f },
                )
            }
        }
        Text(
            text = stringResource(R.string.settings_title),
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.ink,
        )
    }
}

@Composable
private fun SettingsThemeCard(
    selectedTheme: LuxThemeId,
    onSelectTheme: (LuxThemeId) -> Unit,
) {
    val palette = LocalLuxPalette.current
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paperRaised)
            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_section_appearance),
            style = LuxType.meta,
            color = palette.muted,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
        )
        LuxThemeId.entries.forEachIndexed { index, id ->
            val selected = selectedTheme == id
            val themeAccent = luxPalette(id).accent
            Row(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.RadioButton) { onSelectTheme(id) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                    Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(themeAccent)
                        .border(1.dp, Color.Black.copy(alpha = 0.12f), CircleShape),
                )
                Text(
                    text = id.label,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) palette.ink else palette.option,
                    modifier = Modifier.weight(1f),
                )
                if (selected) {
                    Icon(
                        imageVector = LuxIcons.Check,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            if (index < LuxThemeId.entries.lastIndex) Hairline()
        }
    }
}

@Composable
private fun SettingsRowItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = palette.ink)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = LuxType.meta, color = palette.muted)
        }
        Icon(
            imageVector = LuxIcons.ChevronRight,
            contentDescription = null,
            tint = palette.quiet,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun SettingsUpdatesCard(
    updateState: UpdateState,
    onUpdateAction: (UpdateAction) -> Unit,
) {
    val palette = LocalLuxPalette.current
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paperRaised)
            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = stringResource(R.string.settings_section_about), style = LuxType.meta, color = palette.muted)
        Text(text = stringResource(R.string.app_name), style = LuxType.rowTitle, color = palette.ink)
        UpdateSection(state = updateState, showControls = true, onAction = onUpdateAction)
    }
}
