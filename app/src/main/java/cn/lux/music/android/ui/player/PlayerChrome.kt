package cn.lux.music.android.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import cn.lux.music.android.ui.theme.LuxType
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

private val playerPageLabels = listOf("歌曲", "歌词")

@Composable
internal fun PlayerChrome(
    backdrop: Backdrop,
    selectedPage: Int,
    hasTrack: Boolean,
    onSelectPage: (Int) -> Unit,
    onBack: () -> Unit,
    onImportLrc: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassCircleActionButton(
            backdrop = backdrop,
            icon = LuxIcons.ChevronDown,
            contentDescription = "收起播放器",
            onClick = onBack,
        )
        PlayerTabSwitcher(
            selectedPage = selectedPage,
            onSelectPage = onSelectPage,
        )
        PlayerMoreMenuButton(
            backdrop = backdrop,
            hasTrack = hasTrack,
            onImportLrc = onImportLrc,
            onAddToPlaylist = onAddToPlaylist,
            onOpenSettings = onOpenSettings,
        )
    }
}

@Composable
private fun GlassCircleActionButton(
    backdrop: Backdrop,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "playerChromeButtonScale",
    )
    Box(
        modifier =
        Modifier
            .size(LuxDimens.playerButtonTap)
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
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
                        blur(10.dp.toPx())
                        lens(12.dp.toPx(), 24.dp.toPx(), depthEffect = true)
                    },
                    highlight = { Highlight.Default },
                    shadow = { Shadow(radius = 14.dp, color = Color.Black.copy(alpha = 0.35f)) },
                    innerShadow = { InnerShadow(radius = 4.dp, color = Color.White.copy(alpha = 0.22f)) },
                    layerBlock = {
                        scaleX = scale
                        scaleY = scale
                    },
                    onDrawSurface = { drawRect(Color.White.copy(alpha = 0.12f)) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

@Composable
private fun PlayerTabSwitcher(
    selectedPage: Int,
    onSelectPage: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        playerPageLabels.forEachIndexed { index, label ->
            val selected = selectedPage == index
            Box(
                modifier =
                Modifier
                    .heightIn(min = LuxDimens.playerButtonTap)
                    .clip(CircleShape)
                    .selectable(
                        selected = selected,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelectPage(index) },
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.55f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PlayerMoreMenuButton(
    backdrop: Backdrop,
    hasTrack: Boolean,
    onImportLrc: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    var menuExpanded by remember { mutableStateOf(false) }
    Box {
        GlassCircleActionButton(
            backdrop = backdrop,
            icon = LuxIcons.MoreVert,
            contentDescription = "更多操作",
            onClick = { menuExpanded = true },
        )
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = palette.paperRaised,
        ) {
            DropdownMenuItem(
                text = { Text("导入歌词 (.lrc)", style = LuxType.body, color = palette.ink) },
                enabled = hasTrack,
                onClick = {
                    menuExpanded = false
                    onImportLrc()
                },
            )
            DropdownMenuItem(
                text = { Text("添加到歌单", style = LuxType.body, color = palette.ink) },
                enabled = hasTrack,
                onClick = {
                    menuExpanded = false
                    onAddToPlaylist()
                },
            )
            DropdownMenuItem(
                text = { Text("设置", style = LuxType.body, color = palette.ink) },
                onClick = {
                    menuExpanded = false
                    onOpenSettings()
                },
            )
        }
    }
}
