package cn.lux.music.android

import android.content.Context
import cn.lux.music.android.data.db.LuxDatabase
import cn.lux.music.android.data.media.LocalAudioCoverFetcher
import cn.lux.music.android.data.media.MediaStoreScanner
import cn.lux.music.android.data.repository.LibraryRepository
import cn.lux.music.android.data.repository.PlaybackSnapshotStore
import cn.lux.music.android.playback.PlayQueueEngine
import cn.lux.music.android.playback.PlaybackController
import coil3.ImageLoader

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: LuxDatabase by lazy { LuxDatabase.getInstance(appContext) }

    val libraryRepository: LibraryRepository by lazy {
        LibraryRepository(
            playlistDao = database.playlistDao(),
            trackDao = database.trackMetadataDao(),
        )
    }

    val snapshotStore: PlaybackSnapshotStore by lazy {
        PlaybackSnapshotStore(
            snapshotDao = database.playbackSnapshotDao(),
            trackDao = database.trackMetadataDao(),
        )
    }

    val mediaStoreScanner: MediaStoreScanner by lazy { MediaStoreScanner(appContext) }

    val playQueueEngine: PlayQueueEngine by lazy { PlayQueueEngine() }

    val playbackController: PlaybackController by lazy {
        PlaybackController(
            context = appContext,
            playQueueEngine = playQueueEngine,
            snapshotStore = snapshotStore,
            mediaStoreScanner = mediaStoreScanner,
        )
    }

    val imageLoader: ImageLoader by lazy {
        ImageLoader.Builder(appContext)
            .components {
                add(LocalAudioCoverFetcher.Factory(appContext))
            }
            .build()
    }
}
