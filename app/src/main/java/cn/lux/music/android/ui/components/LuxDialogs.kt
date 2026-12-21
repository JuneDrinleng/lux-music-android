package cn.lux.music.android.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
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
internal fun LuxConfirmDialog(
    backdrop: Backdrop,
    title: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    cancelLabel: String = "取消",
    eyebrow: String? = null,
    isDanger: Boolean = false,
) {
    LuxDialogFrame(
        backdrop = backdrop,
        title = title,
        message = message,
        eyebrow = eyebrow,
        confirmLabel = confirmLabel,
        cancelLabel = cancelLabel,
        confirmEnabled = true,
        isDanger = isDanger,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        modifier = modifier,
    )
}

@Composable
internal fun LuxPromptDialog(
    backdrop: Backdrop,
    title: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    initialValue: String = "",
    placeholder: String = "",
    message: String? = null,
    confirmLabel: String = "确定",
    cancelLabel: String = "取消",
    eyebrow: String? = null,
    errorMessage: String? = null,
) {
    var text by rememberSaveable(initialValue) { mutableStateOf(initialValue) }
    val trimmed = text.trim()
    val submit = {
        if (trimmed.isNotEmpty()) {
            onConfirm(trimmed)
        }
    }
    LuxDialogFrame(
        backdrop = backdrop,
        title = title,
        message = message,
        eyebrow = eyebrow,
        confirmLabel = confirmLabel,
        cancelLabel = cancelLabel,
        confirmEnabled = trimmed.isNotEmpty(),
        isDanger = false,
        onConfirm = submit,
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        LuxPromptInput(
            value = text,
            onValueChange = { text = it },
            placeholder = placeholder,
            errorMessage = errorMessage,
            onSubmit = submit,
        )
    }
}

@Composable
private fun LuxDialogFrame(
    backdrop: Backdrop,
    title: String,
    message: String?,
    eyebrow: String?,
    confirmLabel: String,
    cancelLabel: String,
    confirmEnabled: Boolean,
    isDanger: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val palette = LocalLuxPalette.current
    BackHandler(onBack = onDismiss)
    Box(
        modifier =
        modifier
            .fillMaxSize()
            .background(palette.scrim)
            .imePadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(horizontal = LuxDimens.pageGutter),
        contentAlignment = Alignment.Center,
    ) {
        LuxDialogCard(
            backdrop = backdrop,
            title = title,
            message = message,
            eyebrow = eyebrow,
            confirmLabel = confirmLabel,
            cancelLabel = cancelLabel,
            confirmEnabled = confirmEnabled,
            isDanger = isDanger,
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            content = content,
        )
    }
}

@Composable
private fun LuxDialogCard(
    backdrop: Backdrop,
    title: String,
    message: String?,
    eyebrow: String?,
    confirmLabel: String,
    cancelLabel: String,
    confirmEnabled: Boolean,
    isDanger: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalLuxPalette.current
    val shape = RoundedCornerShape(14.dp)
    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.45f else 0.16f)
    val innerColor = Color.White.copy(alpha = if (palette.isDark) 0.20f else 0.46f)
    Column(
        modifier =
        Modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth()
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(
                        refractionHeight = 14.dp.toPx(),
                        refractionAmount = 28.dp.toPx(),
                        depthEffect = true,
                    )
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 22.dp, color = shadowColor) },
                innerShadow = { InnerShadow(radius = 6.dp, color = innerColor) },
                onDrawSurface = { drawRect(palette.sheetGlassTint) },
            )
            .clip(shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(palette.ink))
        Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp)) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow.uppercase(),
                    style = LuxType.eyebrow,
                    color = if (isDanger) palette.danger else palette.eyebrow,
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(text = title, style = LuxType.section, color = palette.display)
            if (!message.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = message, style = LuxType.body, color = palette.muted)
            }
            content()
            Spacer(modifier = Modifier.height(18.dp))
            LuxDialogButtons(
                cancelLabel = cancelLabel,
                confirmLabel = confirmLabel,
                confirmEnabled = confirmEnabled,
                isDanger = isDanger,
                onDismiss = onDismiss,
                onConfirm = onConfirm,
            )
        }
    }
}

@Composable
private fun LuxDialogButtons(
    cancelLabel: String,
    confirmLabel: String,
    confirmEnabled: Boolean,
    isDanger: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val confirmBackground =
        when {
            !confirmEnabled -> palette.hairline
            isDanger -> palette.danger
            else -> palette.ink
        }
    val confirmText =
        when {
            !confirmEnabled -> palette.muted
            isDanger -> Color.White
            else -> palette.onInk
        }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
            Modifier
                .weight(1f)
                .heightIn(min = LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .border(width = 1.5.dp, color = palette.ink, shape = CircleShape)
                .clickable(role = Role.Button, onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = cancelLabel,
                style = LuxType.body.copy(fontWeight = FontWeight.Bold),
                color = palette.ink,
            )
        }
        Box(
            modifier =
            Modifier
                .weight(1f)
                .heightIn(min = LuxDimens.playerButtonTap)
                .clip(CircleShape)
                .background(confirmBackground)
                .clickable(enabled = confirmEnabled, role = Role.Button, onClick = onConfirm),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = confirmLabel,
                style = LuxType.body.copy(fontWeight = FontWeight.Bold),
                color = confirmText,
            )
        }
    }
}

@Composable
private fun LuxPromptInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    errorMessage: String?,
    onSubmit: () -> Unit,
) {
    val palette = LocalLuxPalette.current
    val hasError = !errorMessage.isNullOrBlank()
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = LuxDimens.playerButtonTap),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(text = placeholder, style = LuxType.rowTitle, color = palette.quiet)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = LuxType.rowTitle.copy(color = palette.ink),
                cursorBrush = SolidColor(palette.ink),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Box(
            modifier =
            Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(if (hasError) palette.danger else palette.ink),
        )
        if (hasError) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = errorMessage, style = LuxType.meta, color = palette.danger)
        }
    }
}
