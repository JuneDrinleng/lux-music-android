package cn.lux.music.android.ui.playlist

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cn.lux.music.android.R
import cn.lux.music.android.ui.components.Hairline
import cn.lux.music.android.ui.components.MagTopBar
import cn.lux.music.android.ui.components.SectionHeader
import cn.lux.music.android.ui.components.SettingRow
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType

@Composable
internal fun PlaylistTab() {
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
        MagTopBar(eyebrow = stringResource(R.string.eyebrow_playlist))
        Spacer(modifier = Modifier.height(LuxDimens.h1AfterTop))
        Text(text = stringResource(R.string.tab_playlist), style = LuxType.h1, color = palette.display)
        SectionHeader(
            title = stringResource(R.string.playlist_section_quick),
            meta = "COLLECTION",
            topGap = LuxDimens.ruleGap,
        )
        SettingRow(
            glyph = "♥",
            iconTint = palette.iconOrange,
            title = stringResource(R.string.playlist_liked),
            subtitle = stringResource(R.string.playlist_zero_tracks),
            onClick = {},
        )
        Hairline()
        SettingRow(
            glyph = "♫",
            iconTint = palette.iconGreen,
            title = stringResource(R.string.playlist_default),
            subtitle = stringResource(R.string.playlist_zero_tracks),
            onClick = {},
        )
        SectionHeader(title = stringResource(R.string.playlist_section_custom), meta = "PLAYLISTS")
        PlaylistEmptyCard()
    }
}

@Composable
private fun PlaylistEmptyCard() {
    val palette = LocalLuxPalette.current
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paperRaised)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier =
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.placeholder),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "+", style = LuxType.section, color = Color.Gray)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(R.string.playlist_empty_title), style = LuxType.rowTitle, color = palette.ink)
            Text(text = stringResource(R.string.playlist_empty_desc), style = LuxType.meta, color = palette.muted)
        }
    }
}
