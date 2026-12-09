package cn.lux.music.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.lux.music.android.update.UpdatePrompt
import cn.lux.music.android.update.UpdateRepository
import cn.lux.music.android.update.UpdateViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            MaterialTheme(colorScheme = colors) {
                val updater = viewModel { UpdateViewModel(UpdateRepository(application)) }
                val updateState by updater.state.collectAsStateWithLifecycle()
                LuxApp(updateState = updateState, onUpdateAction = updater::onAction)
                UpdatePrompt(state = updateState, onAction = updater::onAction)
            }
        }
    }
}
