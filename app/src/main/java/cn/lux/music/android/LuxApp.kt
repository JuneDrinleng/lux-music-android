package cn.lux.music.android

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import cn.lux.music.android.ui.components.GlassDock
import cn.lux.music.android.ui.home.HomeTab
import cn.lux.music.android.ui.playlist.PlaylistTab
import cn.lux.music.android.ui.settings.SettingsTab
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxThemeId
import cn.lux.music.android.update.UpdateAction
import cn.lux.music.android.update.UpdateState
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch

private val appTabs = listOf(R.string.tab_home, R.string.tab_playlist, R.string.tab_settings)

@Composable
internal fun LuxApp(
    selectedTheme: LuxThemeId,
    onSelectTheme: (LuxThemeId) -> Unit,
    updateState: UpdateState,
    onUpdateAction: (UpdateAction) -> Unit,
) {
    val palette = LocalLuxPalette.current
    val pagerState = rememberPagerState(pageCount = { appTabs.size })
    val scope = rememberCoroutineScope()
    val backdrop =
        rememberLayerBackdrop {
            drawRect(palette.paper)
            drawContent()
        }
    BackHandler(enabled = pagerState.currentPage != 0) {
        scope.launch { pagerState.animateScrollToPage(0) }
    }

    Box(modifier = Modifier.fillMaxSize().background(palette.paper)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().layerBackdrop(backdrop),
        ) { page ->
            when (page) {
                0 -> HomeTab(onOpenSettings = { scope.launch { pagerState.animateScrollToPage(2) } })
                1 -> PlaylistTab()
                else ->
                    SettingsTab(
                        selectedTheme = selectedTheme,
                        onSelectTheme = onSelectTheme,
                        updateState = updateState,
                        onUpdateAction = onUpdateAction,
                    )
            }
        }
        GlassDock(
            backdrop = backdrop,
            tabs = appTabs,
            selectedTab = pagerState.currentPage,
            onSelectTab = { index -> scope.launch { pagerState.animateScrollToPage(index) } },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
