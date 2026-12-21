package cn.lux.music.android.ui.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cn.lux.music.android.R
import cn.lux.music.android.ui.components.MagTopBar
import cn.lux.music.android.ui.components.OptionRow
import cn.lux.music.android.ui.components.SectionHeader
import cn.lux.music.android.ui.components.SettingRow
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxThemeId
import cn.lux.music.android.ui.theme.LuxType
import cn.lux.music.android.ui.theme.luxPalette
import cn.lux.music.android.update.UpdateAction
import cn.lux.music.android.update.UpdateSection
import cn.lux.music.android.update.UpdateState

@Composable
internal fun SettingsTab(
    selectedTheme: LuxThemeId,
    onSelectTheme: (LuxThemeId) -> Unit,
    updateState: UpdateState,
    onUpdateAction: (UpdateAction) -> Unit,
) {
    val palette = LocalLuxPalette.current
    val safeDrawing = WindowInsets.safeDrawing
    Column(
        modifier =
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .padding(horizontal = LuxDimens.pageGutter)
            .padding(bottom = LuxDimens.dockBottomClearance),
    ) {
        MagTopBar(eyebrow = stringResource(R.string.eyebrow_settings))
        Spacer(modifier = Modifier.height(LuxDimens.h1AfterTop))
        Text(text = stringResource(R.string.tab_settings), style = LuxType.h1, color = palette.display)
        Spacer(modifier = Modifier.height(22.dp))
        SettingsProfileHero()
        SectionHeader(title = stringResource(R.string.settings_section_appearance), meta = "APPEARANCE")
        LuxThemeId.entries.forEachIndexed { index, id ->
            OptionRow(
                title = id.label,
                selected = selectedTheme == id,
                swatch = luxPalette(id).accent,
                onClick = { onSelectTheme(id) },
                showDivider = index < LuxThemeId.entries.lastIndex,
            )
        }
        SectionHeader(title = stringResource(R.string.settings_section_playback), meta = "PLAYBACK")
        SettingRow(
            glyph = "♫",
            iconTint = palette.iconGreen,
            title = stringResource(R.string.settings_source_title),
            subtitle = stringResource(R.string.settings_source_subtitle),
            onClick = {},
        )
        SectionHeader(title = stringResource(R.string.settings_section_about), meta = "ABOUT")
        Text(text = stringResource(R.string.app_name), style = LuxType.rowTitle, color = palette.ink)
        Spacer(modifier = Modifier.height(8.dp))
        UpdateSection(state = updateState, showControls = true, onAction = onUpdateAction)
    }
}

@Composable
private fun SettingsProfileHero() {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier =
            Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(palette.accentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "L", style = LuxType.section, color = palette.accentInk)
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_local_user),
                    style = LuxType.section,
                    color = palette.ink,
                )
                Box(
                    modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(palette.hairline)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_sync_idle),
                        style = LuxType.meta.copy(fontWeight = FontWeight.Bold),
                        color = palette.muted,
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.settings_local_signature),
                style = LuxType.meta,
                color = palette.muted,
            )
        }
    }
}
