package cn.lux.music.android.ui.radar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.lux.music.android.R
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxDimens
import kotlin.math.roundToInt

private data class WhiteNoiseChannel(
    val id: String,
    val label: String,
    val defaultActive: Boolean,
    val defaultVolume: Float,
)

private val whiteNoiseChannels =
    listOf(
        WhiteNoiseChannel("rain", "雨声", true, 0.60f),
        WhiteNoiseChannel("waves", "海浪", true, 0.35f),
        WhiteNoiseChannel("fire", "篝火", false, 0.45f),
        WhiteNoiseChannel("cafe", "咖啡馆", false, 0.40f),
        WhiteNoiseChannel("fan", "风扇", false, 0.50f),
    )

@Composable
internal fun RadarTab(onShowNotice: (String) -> Unit) {
    val palette = LocalLuxPalette.current
    val safeDrawing = WindowInsets.safeDrawing
    val batch5Notice = stringResource(R.string.batch5_notice)

    Column(
        modifier =
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .padding(horizontal = 16.dp)
            .padding(bottom = LuxDimens.dockBottomClearance),
    ) {
        Text(
            text = stringResource(R.string.radar_title),
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.ink,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        ListenTogetherHeroCard(onCreateRoom = { onShowNotice(batch5Notice) })
        Spacer(modifier = Modifier.height(14.dp))
        WhiteNoiseMixerCard(onInteractEngine = { onShowNotice(batch5Notice) })
    }
}

@Composable
private fun ListenTogetherHeroCard(onCreateRoom: () -> Unit) {
    val palette = LocalLuxPalette.current
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF132A13), Color(0xFF31572C))))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.radar_listen_together),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.radar_listen_desc),
                fontSize = 11.5.sp,
                color = Color.White.copy(alpha = 0.8f),
            )
        }
        Box(
            modifier =
            Modifier
                .clip(CircleShape)
                .background(palette.accent)
                .clickable(role = Role.Button, onClick = onCreateRoom)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.radar_create_room),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.onAccent,
            )
        }
    }
}

@Composable
private fun WhiteNoiseMixerCard(onInteractEngine: () -> Unit) {
    val palette = LocalLuxPalette.current
    val enabledStates =
        remember {
            mutableStateMapOf<String, Boolean>().apply {
                whiteNoiseChannels.forEach { put(it.id, it.defaultActive) }
            }
        }
    val volumeStates =
        remember {
            mutableStateMapOf<String, Float>().apply {
                whiteNoiseChannels.forEach { put(it.id, it.defaultVolume) }
            }
        }
    val activeCount = enabledStates.values.count { it }

    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paperRaised)
            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.radar_noise_title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.ink,
                )
                Text(
                    text = stringResource(R.string.radar_noise_desc),
                    fontSize = 11.sp,
                    color = palette.muted,
                )
            }
            Text(
                text = stringResource(R.string.radar_noise_active_count, activeCount),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.accentInk,
            )
        }
        whiteNoiseChannels.forEach { channel ->
            val enabled = enabledStates[channel.id] == true
            val volume = volumeStates[channel.id] ?: channel.defaultVolume
            WhiteNoiseChannelRow(
                label = channel.label,
                enabled = enabled,
                volume = volume,
                onToggle = {
                    enabledStates[channel.id] = !enabled
                    onInteractEngine()
                },
                onVolumeChange = { volumeStates[channel.id] = it },
            )
        }
    }
}

@Composable
private fun WhiteNoiseChannelRow(
    label: String,
    enabled: Boolean,
    volume: Float,
    onToggle: () -> Unit,
    onVolumeChange: (Float) -> Unit,
) {
    val palette = LocalLuxPalette.current
    val percent = (volume * 100f).roundToInt()
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) palette.accentSoft.copy(alpha = 0.45f) else palette.paper)
            .border(1.dp, palette.hairline, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                Modifier
                    .clip(CircleShape)
                    .background(if (enabled) palette.accent else palette.paperRaised)
                    .border(1.dp, if (enabled) palette.accent else palette.hairline, CircleShape)
                    .clickable(role = Role.Switch, onClick = onToggle)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) palette.onAccent else palette.muted,
                )
            }
            Text(
                text = if (enabled) "$percent%" else "关闭",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) palette.accentInk else palette.muted,
            )
        }
        if (enabled) {
            Slider(
                value = volume,
                onValueChange = onVolumeChange,
                colors =
                SliderDefaults.colors(
                    thumbColor = palette.accentInk,
                    activeTrackColor = palette.accent,
                    inactiveTrackColor = palette.hairline,
                ),
                modifier = Modifier.fillMaxWidth().height(28.dp),
            )
        }
    }
}
