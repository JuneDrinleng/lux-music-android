package cn.lux.music.android.data.repository

import cn.lux.music.android.data.db.PlayHistoryEntity
import cn.lux.music.android.data.db.PlaybackSnapshotDao
import cn.lux.music.android.data.db.PlaybackSnapshotEntity
import cn.lux.music.android.data.db.TrackEntity
import cn.lux.music.android.data.db.TrackMetadataDao
import cn.lux.music.android.data.db.TrackWithHistoryRow
import cn.lux.music.android.domain.model.PlayMode
import cn.lux.music.android.domain.model.PlaybackRestoreSnapshot
import cn.lux.music.android.domain.model.QueueEntry
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.domain.model.TrackSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackSnapshotStoreTest {
    @Test
    fun saveLocalTracksPreservesExistingLyricUriAcrossRescans() = runBlocking {
        val trackDao = InMemoryTrackMetadataDao()
        val store = PlaybackSnapshotStore(InMemoryPlaybackSnapshotDao(), trackDao)
        val initial =
            Track(
                id = "local:1",
                title = "Old Title",
                artist = "Lux",
                album = "Album",
                durationMs = 180_000L,
                source = TrackSource.LOCAL,
                lyricUri = "file:///lyrics/local_1.lrc",
            )
        val online =
            Track(
                id = "wy:2",
                title = "Online",
                artist = "Net",
                album = "Web",
                durationMs = 200_000L,
                source = TrackSource.WY,
            )

        store.saveLocalTracks(emptyList())
        store.saveLocalTracks(listOf(initial, online))
        store.saveLocalTracks(
            listOf(
                initial.copy(title = "Rescanned Title", durationMs = 181_000L, lyricUri = null),
            ),
        )

        val localTracks = store.observeLocalTracks().first()
        assertEquals(1, localTracks.size)
        assertEquals("Rescanned Title", localTracks.first().title)
        assertEquals(181_000L, localTracks.first().durationMs)
        assertEquals("file:///lyrics/local_1.lrc", localTracks.first().lyricUri)
    }

    @Test
    fun recordPlayHistoryAndUpdateTrackLyricUriMaintainLyricsAndHistory() = runBlocking {
        val trackDao = InMemoryTrackMetadataDao()
        val store = PlaybackSnapshotStore(InMemoryPlaybackSnapshotDao(), trackDao)
        val track =
            Track(
                id = "local:7",
                title = "Midnight",
                artist = "Lux",
                album = "Night",
                durationMs = 210_000L,
                lyricUri = "file:///lyrics/initial.lrc",
            )

        store.saveLocalTracks(listOf(track))
        store.recordPlayHistory(track.copy(lyricUri = null))

        val afterHistory = trackDao.observeTracksWithHistory().first().single()
        assertEquals("file:///lyrics/initial.lrc", afterHistory.track.lyricUri)
        assertEquals("local:7", trackDao.historyById["local:7"]?.trackId)

        store.updateTrackLyricUri("local:7", "file:///lyrics/updated.lrc")
        store.updateTrackLyricUri("missing:99", "file:///lyrics/ignored.lrc")

        assertEquals("file:///lyrics/updated.lrc", store.observeLocalTracks().first().single().lyricUri)
        assertNull(trackDao.tracksById["missing:99"])
    }

    @Test
    fun saveAndLoadPlaybackSnapshotRoundTripsAndHandlesEmptyState() = runBlocking {
        val store = PlaybackSnapshotStore(InMemoryPlaybackSnapshotDao(), InMemoryTrackMetadataDao())
        assertNull(store.loadPlaybackSnapshot())

        val track =
            Track(
                id = "local:3",
                title = "Glass",
                artist = "Artist",
                album = "Album",
                durationMs = 150_000L,
                lyricUri = "file:///lyrics/local_3.lrc",
            )
        val snapshot =
            PlaybackRestoreSnapshot(
                entries = listOf(QueueEntry("e-1", track)),
                currentIndex = 0,
                positionMs = 42_000L,
                playMode = PlayMode.RANDOM,
                sourceListId = "love",
                sourceListName = "我喜欢",
                updatedAtMs = 999_000L,
            )

        store.savePlaybackSnapshot(snapshot)
        assertEquals(snapshot, store.loadPlaybackSnapshot())
    }
}

private class InMemoryPlaybackSnapshotDao : PlaybackSnapshotDao {
    private val store = LinkedHashMap<String, PlaybackSnapshotEntity>()

    override suspend fun getSnapshot(profileId: String): PlaybackSnapshotEntity? = store[profileId]

    override suspend fun upsertSnapshot(snapshot: PlaybackSnapshotEntity) {
        store[snapshot.profileId] = snapshot
    }
}

private class InMemoryTrackMetadataDao : TrackMetadataDao {
    val tracksById = LinkedHashMap<String, TrackEntity>()
    val historyById = LinkedHashMap<String, PlayHistoryEntity>()
    private val rows = MutableStateFlow<List<TrackWithHistoryRow>>(emptyList())

    override suspend fun upsertTracks(tracks: List<TrackEntity>) {
        tracks.forEach { tracksById[it.id] = it }
        emitRows()
    }

    override fun observeTracksWithHistory(): Flow<List<TrackWithHistoryRow>> = rows

    override suspend fun upsertPlayHistory(entry: PlayHistoryEntity) {
        historyById[entry.trackId] = entry
        emitRows()
    }

    private fun emitRows() {
        rows.value =
            tracksById.values
                .sortedWith(compareByDescending<TrackEntity> { it.dateAddedSec }.thenBy { it.title })
                .map { TrackWithHistoryRow(track = it, lastPlayedAtMs = historyById[it.id]?.playedAtMs) }
    }
}
