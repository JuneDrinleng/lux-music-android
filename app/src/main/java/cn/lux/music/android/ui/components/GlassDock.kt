package cn.lux.music.android.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cn.lux.music.android.R
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxType
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

@Composable
internal fun GlassDock(
    backdrop: Backdrop,
    tabs: List<Int>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeDrawing = WindowInsets.safeDrawing
    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (selectedTab != 2) {
            LiquidMiniPlayer(backdrop = backdrop)
        }
        LiquidBottomTabs(
            backdrop = backdrop,
            tabs = tabs,
            selectedTab = selectedTab,
            onSelectTab = onSelectTab,
        )
    }
}

@Composable
private fun LiquidMiniPlayer(backdrop: Backdrop) {
    val palette = LocalLuxPalette.current
    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.42f else 0.14f)
    val innerColor = Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.48f)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 1.035f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "miniPlayerGlassScale",
    )
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(refractionHeight = 16.dp.toPx(), refractionAmount = 32.dp.toPx(), depthEffect = true)
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 20.dp, color = shadowColor) },
                innerShadow = { InnerShadow(radius = 6.dp, color = innerColor) },
                layerBlock = {
                    scaleX = pressScale
                    scaleY = pressScale
                },
                onDrawSurface = { drawRect(palette.glassTint) },
            )
            .clickable(interactionSource = interaction, indication = null, onClick = {})
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(palette.accent, palette.accentSoft))),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "♪", style = LuxType.section, color = palette.onAccent)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.nothing_playing),
                style = LuxType.rowTitle,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.player_ready_hint),
                style = LuxType.meta,
                color = palette.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).background(palette.ink),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "▶", color = palette.onInk, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LiquidBottomTabs(
    backdrop: Backdrop,
    tabs: List<Int>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    val palette = LocalLuxPalette.current
    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.42f else 0.14f)
    val innerColor = Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.48f)
    BoxWithConstraints(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(62.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(refractionHeight = 18.dp.toPx(), refractionAmount = 36.dp.toPx(), depthEffect = true)
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 20.dp, color = shadowColor) },
                innerShadow = { InnerShadow(radius = 6.dp, color = innerColor) },
                onDrawSurface = { drawRect(palette.glassTint) },
            )
            .padding(4.dp),
    ) {
        val tabWidth = maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedTab,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
            label = "glassTabIndicator",
        )
        Box(
            modifier =
            Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(palette.glassIndicator),
        )
        Row(modifier = Modifier.fillMaxSize().selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEachIndexed { index, labelRes ->
                val selected = selectedTab == index
                val interaction = remember { MutableInteractionSource() }
                Box(
                    modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .selectable(
                            selected = selected,
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelectTab(index) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = LuxType.tab.copy(
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        ),
                        color = if (selected) palette.ink else palette.option,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
