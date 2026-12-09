package cn.lux.music.android.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.File
import java.io.IOException

internal sealed interface UpdateState {
    data object Checking : UpdateState

    data object Current : UpdateState

    data class Available(val update: ReleaseUpdate, val prompt: Boolean = true) : UpdateState

    data class Downloading(val progress: Int? = null) : UpdateState

    data class Ready(val apk: File) : UpdateState

    data class Failed(val downloading: Boolean) : UpdateState
}

internal enum class UpdateAction { Check, Download, Dismiss }

internal class UpdateViewModel(private val repository: UpdateRepository) : ViewModel() {
    private val mutableState = MutableStateFlow<UpdateState>(UpdateState.Checking)
    val state = mutableState.asStateFlow()
    private var task: Job? = null

    init {
        onAction(UpdateAction.Check)
    }

    fun onAction(action: UpdateAction) {
        val available = state.value as? UpdateState.Available
        if (action == UpdateAction.Dismiss) {
            if (available != null) mutableState.value = available.copy(prompt = false)
            return
        }
        if (task?.isActive == true) return
        val update = if (action == UpdateAction.Download) checkNotNull(available).update else null
        val downloading = update != null
        task =
            viewModelScope.launch {
                mutableState.value = if (downloading) UpdateState.Downloading() else UpdateState.Checking
                mutableState.value =
                    try {
                        if (update != null) {
                            UpdateState.Ready(
                                repository.download(update) { progress ->
                                    mutableState.value = UpdateState.Downloading(progress)
                                },
                            )
                        } else {
                            repository.check()?.let { UpdateState.Available(it) } ?: UpdateState.Current
                        }
                    } catch (_: IOException) {
                        UpdateState.Failed(downloading)
                    } catch (_: JSONException) {
                        UpdateState.Failed(downloading)
                    } catch (_: IllegalArgumentException) {
                        UpdateState.Failed(downloading)
                    }
            }
    }
}
