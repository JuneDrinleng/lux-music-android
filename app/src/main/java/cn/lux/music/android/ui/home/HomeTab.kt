package cn.lux.music.android.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cn.lux.music.android.R
import cn.lux.music.android.ui.components.Hairline
import cn.lux.music.android.ui.components.MagTopBar
import cn.lux.music.android.ui.components.SectionHeader
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType

private data class HomeCardPreview(
    val index: String,
    val title: String,
    val subtitle: String,
    val start: Color,
    val end: Color,
)

@Composable
internal fun HomeTab(onOpenSettings: () -> Unit) {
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
        MagTopBar(
            eyebrow = stringResource(R.string.eyebrow_home),
            trailing = {
                Box(
                    modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.accentSoft)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "L",
                        style = LuxType.rowTitle.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.accentInk,
                    )
                }
            },
        )
        Spacer(modifier = Modifier.height(LuxDimens.h1AfterTop))
        Text(text = stringResource(R.string.home_greeting), style = LuxType.h1, color = palette.display)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = stringResource(R.string.home_subtitle), style = LuxType.body, color = palette.muted)
        SectionHeader(
            title = stringResource(R.string.home_section_discover),
            meta = "DISCOVER",
            topGap = LuxDimens.ruleGap,
        )
        HomeDiscoverCards()
        SectionHeader(title = stringResource(R.string.home_section_recent), meta = "RECENT")
        HomeRecentList()
    }
}

@Composable
private fun HomeDiscoverCards() {
    val palette = LocalLuxPalette.current
    val previews =
        listOf(
            HomeCardPreview("01", "热歌榜", "在线音源接入后自动更新", palette.accent, Color(0xFF7FA600)),
            HomeCardPreview("02", "本地精选", "等待连接设备曲库", Color(0xFF4A90D9), Color(0xFF1F4E8C)),
            HomeCardPreview("03", "新歌速递", "支持自定义音源解析", Color(0xFFE06D94), Color(0xFF8B2E52)),
            HomeCardPreview("04", "编辑推荐", "玻璃折射色彩预览", Color(0xFF7E6BC4), Color(0xFF3E2D80)),
        )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        previews.forEach { card ->
            Row(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(card.start, card.end)))
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(text = card.index, style = LuxType.h2, color = Color.White.copy(alpha = 0.92f))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = card.title, style = LuxType.rowTitle, color = Color.White)
                    Text(text = card.subtitle, style = LuxType.meta, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
    }
}

@Composable
private fun HomeRecentList() {
    val palette = LocalLuxPalette.current
    repeat(4) { index ->
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(text = "0${index + 1}", style = LuxType.sectionMeta, color = palette.eyebrow)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_empty_track, index + 1),
                        style = LuxType.rowTitle,
                        color = palette.list,
                    )
                    Text(text = stringResource(R.string.library_empty), style = LuxType.meta, color = palette.muted)
                }
            }
            if (index < 3) Hairline()
        }
    }
}
