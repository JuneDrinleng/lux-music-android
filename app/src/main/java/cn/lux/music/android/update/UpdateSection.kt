package cn.lux.music.android.update

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import cn.lux.music.android.R
import java.io.File

@Composable
internal fun UpdatePrompt(
    state: UpdateState,
    onAction: (UpdateAction) -> Unit,
) {
    if (state is UpdateState.Available && state.prompt) {
        AlertDialog(
            onDismissRequest = { onAction(UpdateAction.Dismiss) },
            title = { Text(stringResource(R.string.update_available, state.update.versionName)) },
            confirmButton = {
                TextButton(onClick = { onAction(UpdateAction.Download) }) {
                    Text(stringResource(R.string.update_download))
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(UpdateAction.Dismiss) }) {
                    Text(stringResource(R.string.update_later))
                }
            },
        )
    }
}

@Composable
internal fun UpdateSection(
    state: UpdateState,
    showControls: Boolean,
    onAction: (UpdateAction) -> Unit,
) {
    when (state) {
        UpdateState.Checking -> if (showControls) Text(stringResource(R.string.update_checking))
        UpdateState.Current -> if (showControls) {
            Text(stringResource(R.string.update_current))
            CheckUpdateButton(onAction)
        }
        is UpdateState.Available -> if (showControls) {
            Button(onClick = { onAction(UpdateAction.Download) }) {
                Text(stringResource(R.string.update_download))
            }
            CheckUpdateButton(onAction)
        }
        is UpdateState.Downloading -> {
            Text(stringResource(R.string.update_downloading))
            if (state.progress == null) {
                LinearProgressIndicator()
            } else {
                LinearProgressIndicator(progress = { state.progress / 100f })
            }
        }
        is UpdateState.Ready -> InstallUpdate(state.apk)
        is UpdateState.Failed -> if (showControls || state.downloading) {
            val message = if (state.downloading) R.string.update_download_failed else R.string.update_check_failed
            Text(stringResource(message))
            CheckUpdateButton(onAction)
        }
    }
}

@Composable
private fun CheckUpdateButton(onAction: (UpdateAction) -> Unit) {
    TextButton(onClick = { onAction(UpdateAction.Check) }) {
        Text(stringResource(R.string.update_check))
    }
}

@Composable
private fun InstallUpdate(apk: File) {
    val context = LocalContext.current
    var installFailed by rememberSaveable(apk.name) { mutableStateOf(false) }
    if (installFailed) Text(stringResource(R.string.update_install_failed))
    Button(onClick = {
        val intent =
            if (context.packageManager.canRequestPackageInstalls()) {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
                Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                val source = Uri.fromParts("package", context.packageName, null)
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, source)
            }
        installFailed =
            try {
                context.startActivity(intent)
                false
            } catch (_: ActivityNotFoundException) {
                true
            }
    }) { Text(stringResource(R.string.update_install)) }
}
