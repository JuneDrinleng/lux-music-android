package cn.lux.music.android

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cn.lux.music.android.update.UpdateAction
import cn.lux.music.android.update.UpdateSection
import cn.lux.music.android.update.UpdateState
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens

private val appTabs = listOf(R.string.library, R.string.about)

@Composable
internal fun LuxApp(
    updateState: UpdateState,
    onUpdateAction: (UpdateAction) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val backdrop = rememberLayerBackdrop()
    val panelShape = RoundedCornerShape(24.dp)
    val glassPanel =
        Modifier.fillMaxWidth().drawBackdrop(
            backdrop = backdrop,
            shape = { panelShape },
            effects = {
                blur(6.dp.toPx())
                lens(12.dp.toPx(), 20.dp.toPx())
            },
            onDrawSurface = { drawRect(colors.surface.copy(alpha = 0.76f)) },
        )
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Column(
                modifier =
                Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                    ).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (selectedTab == 0) {
                    Text(
                        text = stringResource(R.string.nothing_playing),
                        modifier = glassPanel.padding(horizontal = 20.dp, vertical = 14.dp),
                    )
                }
                Row(glassPanel.selectableGroup().padding(4.dp)) {
                    appTabs.forEachIndexed { index, tab ->
                        val selected = selectedTab == index
                        Box(
                            modifier =
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(panelShape)
                                .background(if (selected) colors.secondaryContainer else Color.Transparent)
                                .selectable(selected = selected, role = Role.Tab) { selectedTab = index }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(tab),
                                color = if (selected) colors.onSecondaryContainer else colors.onSurface,
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(Brush.verticalGradient(listOf(colors.surface, colors.secondaryContainer)))
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(appTabs[selectedTab]), style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(if (selectedTab == 0) R.string.library_empty else R.string.app_name))
            UpdateSection(state = updateState, showControls = selectedTab == 1, onAction = onUpdateAction)
        }
    }
}
