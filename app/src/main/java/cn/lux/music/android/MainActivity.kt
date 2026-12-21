package cn.lux.music.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.lux.music.android.playback.LibraryViewModel
import cn.lux.music.android.playback.PlaybackViewModel
import cn.lux.music.android.ui.theme.LocalLuxPalette
import cn.lux.music.android.ui.theme.LuxThemeId
import cn.lux.music.android.ui.theme.luxPalette
import cn.lux.music.android.update.UpdatePrompt
import cn.lux.music.android.update.UpdateRepository
import cn.lux.music.android.update.UpdateViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val container: AppContainer by lazy { (application as LuxApplication).container }

    private val playbackViewModel: PlaybackViewModel by viewModels {
        PlaybackViewModel.Factory(container.playbackController)
    }

    private val libraryViewModel: LibraryViewModel by viewModels {
        LibraryViewModel.Factory(
            repository = container.libraryRepository,
            snapshotStore = container.snapshotStore,
            scanner = container.mediaStoreScanner,
            playbackController = container.playbackController,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        libraryViewModel.ensureDefaultPlaylists(
            loveName = getString(R.string.playlist_liked),
            defaultName = getString(R.string.playlist_default),
        )
        lifecycleScope.launch {
            container.playbackController.restoreLastSessionIfIdle()
        }
        setContent {
            var themeId by rememberSaveable { mutableStateOf(LuxThemeId.Lime) }
            val palette = luxPalette(themeId)
            val colorScheme =
                if (palette.isDark) {
                    darkColorScheme(primary = palette.accent, surface = palette.paper)
                } else {
                    lightColorScheme(primary = palette.accent, surface = palette.paper)
                }
            CompositionLocalProvider(LocalLuxPalette provides palette) {
                MaterialTheme(colorScheme = colorScheme) {
                    val updater = viewModel { UpdateViewModel(UpdateRepository(application)) }
                    val updateState by updater.state.collectAsStateWithLifecycle()
                    LuxApp(
                        selectedTheme = themeId,
                        onSelectTheme = { themeId = it },
                        updateState = updateState,
                        onUpdateAction = updater::onAction,
                        playbackViewModel = playbackViewModel,
                        libraryViewModel = libraryViewModel,
                    )
                    UpdatePrompt(state = updateState, onAction = updater::onAction)
                }
            }
        }
    }
}
