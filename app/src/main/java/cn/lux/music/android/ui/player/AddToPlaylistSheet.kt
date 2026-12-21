package cn.lux.music.android.ui.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.lux.music.android.domain.model.Playlist
import cn.lux.music.android.domain.model.SystemPlaylistId
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.ui.components.Hairline
import cn.lux.music.android.ui.components.LuxIcons
import cn.lux.music.android.ui.components.SourceTag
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

@Composable
internal fun AddToPlaylistSheet(
    backdrop: Backdrop,
    track: Track,
    playlists: List<Playlist>,
    isLiked: Boolean,
    onAddToPlaylist: (playlistId: String, track: Track) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    existingPlaylistIds: Set<String> = emptySet(),
) {
    val palette = LocalLuxPalette.current
    val targetPlaylists =
        remember(playlists) {
            playlists
                .filter { it.id != SystemPlaylistId.TEMP }
                .sortedBy { if (it.id == SystemPlaylistId.LOVE) 0 else 1 }
        }
    var addedSessionIds by remember(track.id) { mutableStateOf(emptySet<String>()) }

    BackHandler(onBack = onDismiss)
    BoxWithConstraints(
        modifier =
        modifier
            .fillMaxSize()
            .background(palette.scrim)
            .imePadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AddToPlaylistSheetCard(
            backdrop = backdrop,
            maxSheetHeight = maxHeight * 0.78f,
            track = track,
            playlists = targetPlaylists,
            isLiked = isLiked,
            existingPlaylistIds = existingPlaylistIds + addedSessionIds,
            onCreatePlaylist = onCreatePlaylist,
            onSelectPlaylist = { playlistId ->
                addedSessionIds = addedSessionIds + playlistId
                onAddToPlaylist(playlistId, track)
            },
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun AddToPlaylistSheetCard(
    backdrop: Backdrop,
    maxSheetHeight: Dp,
    track: Track,
    playlists: List<Playlist>,
    isLiked: Boolean,
    existingPlaylistIds: Set<String>,
    onCreatePlaylist: (String) -> Unit,
    onSelectPlaylist: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val sheetShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.45f else 0.16f)
    val innerColor = Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.56f)
    val cardModifier =
        Modifier
            .fillMaxWidth()
            .heightIn(max = maxSheetHeight)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { sheetShape },
                effects = {
                    vibrancy()
                    blur(14.dp.toPx())
                    lens(16.dp.toPx(), 32.dp.toPx(), depthEffect = true)
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 24.dp, color = shadowColor) },
                innerShadow = { InnerShadow(radius = 6.dp, color = innerColor) },
                onDrawSurface = { drawRect(palette.sheetGlassTint) },
            )
            .clip(sheetShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .padding(horizontal = LuxDimens.pageGutter, vertical = 12.dp)

    Column(modifier = cardModifier) {
        Box(
            modifier =
            Modifier
                .align(Alignment.CenterHorizontally)
                .width(36.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(palette.hairline),
        )
        Spacer(modifier = Modifier.height(14.dp))
        AddToPlaylistHeader(onDismiss = onDismiss)
        Spacer(modifier = Modifier.height(10.dp))
        AddToPlaylistSubjectRow(track = track)
        Spacer(modifier = Modifier.height(12.dp))
        Hairline()
        CreatePlaylistInlineRow(onCreatePlaylist = onCreatePlaylist)
        Hairline()
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            itemsIndexed(items = playlists, key = { _, playlist -> playlist.id }) { index, playlist ->
                val alreadyIn =
                    (playlist.id == SystemPlaylistId.LOVE && isLiked) || playlist.id in existingPlaylistIds
                TargetPlaylistRow(
                    playlist = playlist,
                    alreadyInList = alreadyIn,
                    showDivider = index < playlists.lastIndex,
                    onClick = { if (!alreadyIn) onSelectPlaylist(playlist.id) },
                )
            }
        }
    }
}

@Composable
private fun AddToPlaylistHeader(onDismiss: () -> Unit) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "添加到歌单", style = LuxType.section, color = palette.display)
        Box(
            modifier =
            Modifier
                .heightIn(min = LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onDismiss)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "关闭",
                style = LuxType.meta.copy(fontWeight = FontWeight.Bold),
                color = palette.ink,
            )
        }
    }
}

@Composable
private fun AddToPlaylistSubjectRow(track: Track) {
    val palette = LocalLuxPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerCoverArt(
            coverUri = track.coverUri,
            cornerRadius = 10.dp,
            modifier = Modifier.size(48.dp),
            placeholderIconSize = 20.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = LuxType.rowTitle,
                color = palette.display,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SourceTag(source = track.source)
                val subtitle = if (track.album.isNotBlank()) "${track.artist} · ${track.album}" else track.artist
                Text(
                    text = subtitle,
                    style = LuxType.meta,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CreatePlaylistInlineRow(onCreatePlaylist: (String) -> Unit) {
    val palette = LocalLuxPalette.current
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var draftName by rememberSaveable { mutableStateOf("") }

    if (!isEditing) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .clickable(role = Role.Button) { isEditing = true }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier =
                Modifier
                    .size(LuxDimens.iconBlock)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.5.dp, palette.ink, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LuxIcons.Plus,
                    contentDescription = null,
                    tint = palette.ink,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(text = "新建歌单", style = LuxType.rowTitle, color = palette.ink)
        }
    } else {
        CreatePlaylistEditorRow(
            draftName = draftName,
            onDraftChange = { draftName = it },
            onSubmit = { trimmed ->
                onCreatePlaylist(trimmed)
                draftName = ""
                isEditing = false
            },
            onCancel = {
                draftName = ""
                isEditing = false
            },
        )
    }
}

@Composable
private fun CreatePlaylistEditorRow(
    draftName: String,
    onDraftChange: (String) -> Unit,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val trimmed = draftName.trim()
    val submit = { if (trimmed.isNotEmpty()) onSubmit(trimmed) }
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = LuxDimens.playerButtonTap),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (draftName.isEmpty()) {
                    Text(text = "输入新歌单名称...", style = LuxType.rowTitle, color = palette.quiet)
                }
                BasicTextField(
                    value = draftName,
                    onValueChange = onDraftChange,
                    singleLine = true,
                    textStyle = LuxType.rowTitle.copy(color = palette.ink),
                    cursorBrush = SolidColor(palette.ink),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Box(
                modifier =
                Modifier
                    .heightIn(min = LuxDimens.playerButtonTap)
                    .clip(CircleShape)
                    .clickable(enabled = trimmed.isNotEmpty(), role = Role.Button, onClick = submit)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "创建",
                    style = LuxType.meta.copy(fontWeight = FontWeight.Bold),
                    color = if (trimmed.isNotEmpty()) palette.accentInk else palette.faint,
                )
            }
            Box(
                modifier =
                Modifier
                    .size(LuxDimens.playerButtonTap)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onCancel),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LuxIcons.Close,
                    contentDescription = "取消新建",
                    tint = palette.muted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(palette.ink))
    }
}

@Composable
private fun TargetPlaylistRow(
    playlist: Playlist,
    alreadyInList: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .clickable(enabled = !alreadyInList, role = Role.Button, onClick = onClick)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier =
                Modifier
                    .size(LuxDimens.iconBlock)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.placeholder),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = playlistLeadingIcon(playlist.id),
                    contentDescription = null,
                    tint = if (alreadyInList) palette.faint else palette.ink,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    style = LuxType.rowTitle,
                    color = if (alreadyInList) palette.faint else palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${playlist.trackCount} 首歌曲",
                    style = LuxType.meta,
                    color = if (alreadyInList) palette.faint else palette.muted,
                )
            }
            if (alreadyInList) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = LuxIcons.Check,
                        contentDescription = null,
                        tint = palette.faint,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(text = "已在列表", style = LuxType.meta, color = palette.faint)
                }
            } else {
                Icon(
                    imageVector = LuxIcons.PlusCircle,
                    contentDescription = "添加到 ${playlist.name}",
                    tint = palette.ink,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        if (showDivider) Hairline()
    }
}

private fun playlistLeadingIcon(id: String): ImageVector = when (id) {
    SystemPlaylistId.LOVE -> LuxIcons.heart(filled = false)
    SystemPlaylistId.DEFAULT -> LuxIcons.Queue
    else -> LuxIcons.MusicNote
}
