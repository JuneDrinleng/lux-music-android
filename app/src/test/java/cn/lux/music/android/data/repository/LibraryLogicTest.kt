package cn.lux.music.android.data.repository

import cn.lux.music.android.data.db.PlayHistoryEntity
import cn.lux.music.android.data.db.PlaylistDao
import cn.lux.music.android.data.db.PlaylistEntity
import cn.lux.music.android.data.db.PlaylistRow
import cn.lux.music.android.data.db.PlaylistTrackCrossRef
import cn.lux.music.android.data.db.TrackEntity
import cn.lux.music.android.data.db.TrackMetadataDao
import cn.lux.music.android.data.db.TrackWithHistoryRow
import cn.lux.music.android.domain.model.PlaylistOrigin
import cn.lux.music.android.domain.model.SystemPlaylistId
import cn.lux.music.android.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryLogicTest {
    @Test
    fun seedsDefaultsExcludesTempTogglesLikesAndProtectsSystemPlaylists() = runBlocking {
        val trackDao = FakeTrackMetadataDao()
        val playlistDao = FakePlaylistDao(trackDao)
        val repository = LibraryRepository(playlistDao, trackDao)

        playlistDao.upsertPlaylists(
            listOf(
                PlaylistEntity(
                    id = SystemPlaylistId.TEMP,
                    name = "Temp",
                    origin = PlaylistOrigin.SYSTEM.name,
                    coverUri = null,
                    sortOrder = 99,
                    updatedAtMs = 1L,
                ),
            ),
        )
        repository.ensureDefaultPlaylists(loveName = "我喜欢", defaultName = "默认列表")
        repository.ensureDefaultPlaylists(loveName = "Ignored", defaultName = "Ignored")

        val initialPlaylists = repository.observePlaylists().first()
        assertEquals(listOf(SystemPlaylistId.LOVE, SystemPlaylistId.DEFAULT), initialPlaylists.map { it.id })
        assertEquals(listOf("我喜欢", "默认列表"), initialPlaylists.map { it.name })
        assertFalse(initialPlaylists.any { it.id == SystemPlaylistId.TEMP })

        val track = Track(id = "local:1", title = "Dawn", artist = "Lux", album = "A", durationMs = 10_000L)
        assertTrue(repository.toggleLike(track))
        assertEquals(listOf("local:1"), repository.observePlaylistTracks(SystemPlaylistId.LOVE).first().map { it.id })
        assertEquals(setOf(SystemPlaylistId.LOVE), repository.observeTrackPlaylistIds(track.id).first())
        assertFalse(repository.toggleLike(track))
        assertTrue(repository.observePlaylistTracks(SystemPlaylistId.LOVE).first().isEmpty())
        assertTrue(repository.observeTrackPlaylistIds(track.id).first().isEmpty())

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.createPlaylist("   ") }
        }
        val custom = repository.createPlaylist("  Roadtrip  ")
        assertEquals("Roadtrip", custom.name)
        repository.renamePlaylist(custom.id, "  Night Drive  ")
        assertEquals(
            "Night Drive",
            repository.observePlaylists().first().first { it.id == custom.id }.name,
        )

        listOf(SystemPlaylistId.LOVE, SystemPlaylistId.DEFAULT, SystemPlaylistId.TEMP).forEach { protectedId ->
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { repository.deletePlaylist(protectedId) }
            }
        }
        repository.deletePlaylist(custom.id)
        assertFalse(repository.observePlaylists().first().any { it.id == custom.id })
    }

    @Test
    fun playlistTrackUpdatesDeduplicateReorderAndRemove() = runBlocking {
        val trackDao = FakeTrackMetadataDao()
        val playlistDao = FakePlaylistDao(trackDao)
        val repository = LibraryRepository(playlistDao, trackDao)
        val playlist = repository.createPlaylist("Mix")
        val t1 = Track(id = "t1", title = "One", artist = "A", album = "Al", durationMs = 1_000L)
        val t2 = Track(id = "t2", title = "Two", artist = "A", album = "Al", durationMs = 2_000L)
        val t3 = Track(id = "t3", title = "Three", artist = "A", album = "Al", durationMs = 3_000L)

        val firstAdded = repository.updatePlaylistTracks(playlist.id, add = listOf(t1, t2, t1))
        assertEquals(2, firstAdded)
        assertEquals(listOf("t1", "t2"), repository.observePlaylistTracks(playlist.id).first().map { it.id })

        val secondAdded = repository.updatePlaylistTracks(playlist.id, add = listOf(t2, t3))
        assertEquals(1, secondAdded)
        assertEquals(listOf("t1", "t2", "t3"), repository.observePlaylistTracks(playlist.id).first().map { it.id })

        repository.updatePlaylistTracks(playlist.id, reorderIds = listOf("t3", "t1", "t2"))
        assertEquals(listOf("t3", "t1", "t2"), repository.observePlaylistTracks(playlist.id).first().map { it.id })

        repository.updatePlaylistTracks(playlist.id, removeTrackId = "t1")
        assertEquals(listOf("t3", "t2"), repository.observePlaylistTracks(playlist.id).first().map { it.id })
        assertEquals(2, repository.observePlaylists().first().first { it.id == playlist.id }.trackCount)
    }

    @Test
    fun observeTrackPlaylistIdsIncludesMembershipAndExcludesTemp() = runBlocking {
        val trackDao = FakeTrackMetadataDao()
        val playlistDao = FakePlaylistDao(trackDao)
        val repository = LibraryRepository(playlistDao, trackDao)
        repository.ensureDefaultPlaylists(loveName = "我喜欢", defaultName = "默认列表")
        playlistDao.upsertPlaylists(
            listOf(
                PlaylistEntity(
                    id = SystemPlaylistId.TEMP,
                    name = "Temp",
                    origin = PlaylistOrigin.SYSTEM.name,
                    coverUri = null,
                    sortOrder = 99,
                    updatedAtMs = 1L,
                ),
            ),
        )
        val custom = repository.createPlaylist("Chill")
        val target = Track(id = "local:9", title = "Wave", artist = "A", album = "B", durationMs = 5_000L)
        val other = Track(id = "local:10", title = "Sand", artist = "A", album = "B", durationMs = 6_000L)

        repository.toggleLike(target)
        repository.updatePlaylistTracks(custom.id, add = listOf(target, other))
        repository.updatePlaylistTracks(SystemPlaylistId.TEMP, add = listOf(target))

        assertEquals(
            setOf(SystemPlaylistId.LOVE, custom.id),
            repository.observeTrackPlaylistIds(target.id).first(),
        )
        assertEquals(setOf(custom.id), repository.observeTrackPlaylistIds(other.id).first())
        assertTrue(repository.observeTrackPlaylistIds("missing").first().isEmpty())
    }
}

private class FakeTrackMetadataDao : TrackMetadataDao {
    val tracksById = LinkedHashMap<String, TrackEntity>()
    private val historyById = LinkedHashMap<String, PlayHistoryEntity>()
    private val rows = MutableStateFlow<List<TrackWithHistoryRow>>(emptyList())

    override suspend fun upsertTracks(tracks: List<TrackEntity>) {
        tracks.forEach { tracksById[it.id] = it }
        rows.value =
            tracksById.values
                .sortedWith(compareByDescending<TrackEntity> { it.dateAddedSec }.thenBy { it.title })
                .map { TrackWithHistoryRow(track = it, lastPlayedAtMs = historyById[it.id]?.playedAtMs) }
    }

    override fun observeTracksWithHistory(): Flow<List<TrackWithHistoryRow>> = rows

    override suspend fun upsertPlayHistory(entry: PlayHistoryEntity) {
        historyById[entry.trackId] = entry
        rows.value =
            tracksById.values
                .sortedWith(compareByDescending<TrackEntity> { it.dateAddedSec }.thenBy { it.title })
                .map { TrackWithHistoryRow(track = it, lastPlayedAtMs = historyById[it.id]?.playedAtMs) }
    }
}

private class FakePlaylistDao(
    private val trackDao: FakeTrackMetadataDao,
) : PlaylistDao {
    private val playlists = LinkedHashMap<String, PlaylistEntity>()
    private val crossRefs = LinkedHashMap<Pair<String, String>, PlaylistTrackCrossRef>()
    private val tick = MutableStateFlow(0)

    override fun observePlaylistRows(profileId: String): Flow<List<PlaylistRow>> = tick.map {
        playlists.values
            .filter { it.profileId == profileId }
            .sortedWith(compareBy<PlaylistEntity> { it.sortOrder }.thenByDescending { it.updatedAtMs })
            .flatMap { playlist ->
                val refs =
                    crossRefs.values
                        .filter { it.playlistId == playlist.id }
                        .sortedBy { it.position }
                if (refs.isEmpty()) {
                    listOf(PlaylistRow(playlist = playlist, track = null))
                } else {
                    refs.map { ref ->
                        PlaylistRow(playlist = playlist, track = trackDao.tracksById[ref.trackId])
                    }
                }
            }
    }

    override suspend fun upsertPlaylists(playlists: List<PlaylistEntity>) {
        playlists.forEach { this.playlists[it.id] = it }
        tick.value += 1
    }

    override suspend fun deletePlaylist(playlistId: String) {
        playlists.remove(playlistId)
        crossRefs.keys.removeAll { it.first == playlistId }
        tick.value += 1
    }

    override suspend fun upsertCrossRefs(refs: List<PlaylistTrackCrossRef>) {
        refs.forEach { crossRefs[it.playlistId to it.trackId] = it }
        tick.value += 1
    }

    override suspend fun deleteCrossRef(
        playlistId: String,
        trackId: String,
    ) {
        crossRefs.remove(playlistId to trackId)
        tick.value += 1
    }
}
