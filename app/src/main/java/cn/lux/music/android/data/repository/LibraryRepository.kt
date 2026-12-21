package cn.lux.music.android.data.repository

import cn.lux.music.android.data.db.PlaylistDao
import cn.lux.music.android.data.db.PlaylistEntity
import cn.lux.music.android.data.db.PlaylistRow
import cn.lux.music.android.data.db.PlaylistTrackCrossRef
import cn.lux.music.android.data.db.TrackMetadataDao
import cn.lux.music.android.data.db.toDomain
import cn.lux.music.android.data.db.toEntity
import cn.lux.music.android.domain.model.Playlist
import cn.lux.music.android.domain.model.PlaylistOrigin
import cn.lux.music.android.domain.model.SystemPlaylistId
import cn.lux.music.android.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private const val DEFAULT_PROFILE_ID = "local"

class LibraryRepository(
    private val playlistDao: PlaylistDao,
    private val trackDao: TrackMetadataDao,
) {
    fun observePlaylists(profileId: String = DEFAULT_PROFILE_ID): Flow<List<Playlist>> {
        val rowsFlow = playlistDao.observePlaylistRows(profileId)
        return rowsFlow.map { rows ->
            val grouped = LinkedHashMap<String, MutableList<PlaylistRow>>()
            for (row in rows) {
                if (row.playlist.id != SystemPlaylistId.TEMP) {
                    grouped.getOrPut(row.playlist.id) { mutableListOf() }.add(row)
                }
            }
            grouped.values.map { group ->
                val entity = group.first().playlist
                val tracks = group.mapNotNull { it.track }
                entity.toDomain(
                    trackCount = tracks.size,
                    resolvedCoverUri = tracks.firstOrNull()?.coverUri,
                )
            }
        }
    }

    fun observePlaylistTracks(playlistId: String): Flow<List<Track>> {
        val rowsFlow = playlistDao.observePlaylistRows(DEFAULT_PROFILE_ID)
        return rowsFlow.map { rows ->
            rows.filter { it.playlist.id == playlistId }
                .mapNotNull { it.track?.toDomain() }
        }
    }

    fun observeTrackPlaylistIds(trackId: String): Flow<Set<String>> {
        val rowsFlow = playlistDao.observePlaylistRows(DEFAULT_PROFILE_ID)
        return rowsFlow.map { rows ->
            rows.filter { row ->
                row.playlist.id != SystemPlaylistId.TEMP && row.track?.id == trackId
            }.mapTo(HashSet()) { it.playlist.id }
        }
    }

    fun observeRecentTracks(limit: Int = 20): Flow<List<Track>> = trackDao.observeTracksWithHistory().map { rows ->
        rows.filter { it.lastPlayedAtMs != null }
            .sortedByDescending { it.lastPlayedAtMs }
            .take(limit)
            .map { it.track.toDomain() }
    }

    suspend fun ensureDefaultPlaylists(
        loveName: String,
        defaultName: String,
    ) {
        val existingIds =
            playlistDao.observePlaylistRows(DEFAULT_PROFILE_ID)
                .first()
                .mapTo(HashSet()) { it.playlist.id }
        val now = System.currentTimeMillis()
        val missing = buildList {
            if (SystemPlaylistId.LOVE !in existingIds) {
                add(
                    PlaylistEntity(
                        id = SystemPlaylistId.LOVE,
                        name = loveName,
                        origin = PlaylistOrigin.SYSTEM.name,
                        coverUri = null,
                        sortOrder = 0,
                        updatedAtMs = now,
                        profileId = DEFAULT_PROFILE_ID,
                    ),
                )
            }
            if (SystemPlaylistId.DEFAULT !in existingIds) {
                add(
                    PlaylistEntity(
                        id = SystemPlaylistId.DEFAULT,
                        name = defaultName,
                        origin = PlaylistOrigin.SYSTEM.name,
                        coverUri = null,
                        sortOrder = 1,
                        updatedAtMs = now,
                        profileId = DEFAULT_PROFILE_ID,
                    ),
                )
            }
        }
        if (missing.isNotEmpty()) {
            playlistDao.upsertPlaylists(missing)
        }
    }

    suspend fun toggleLike(track: Track): Boolean {
        val loveRows =
            playlistDao.observePlaylistRows(DEFAULT_PROFILE_ID)
                .first()
                .filter { it.playlist.id == SystemPlaylistId.LOVE }
        val alreadyLiked = loveRows.any { it.track?.id == track.id }
        if (alreadyLiked) {
            playlistDao.deleteCrossRef(SystemPlaylistId.LOVE, track.id)
        } else {
            val knownLyric =
                trackDao.observeTracksWithHistory()
                    .first()
                    .firstOrNull { it.track.id == track.id }
                    ?.track
                    ?.lyricUri
            trackDao.upsertTracks(listOf(track.toEntity(preservedLyricUri = knownLyric)))
            val position = loveRows.count { it.track != null }
            playlistDao.upsertCrossRefs(
                listOf(
                    PlaylistTrackCrossRef(
                        playlistId = SystemPlaylistId.LOVE,
                        trackId = track.id,
                        position = position,
                        addedAtMs = System.currentTimeMillis(),
                    ),
                ),
            )
        }
        return !alreadyLiked
    }

    suspend fun createPlaylist(name: String): Playlist {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Playlist name must not be blank" }
        val maxSort =
            playlistDao.observePlaylistRows(DEFAULT_PROFILE_ID)
                .first()
                .maxOfOrNull { it.playlist.sortOrder } ?: 1
        val now = System.currentTimeMillis()
        val entity =
            PlaylistEntity(
                id = "pl_${UUID.randomUUID()}",
                name = trimmed,
                origin = PlaylistOrigin.USER_LOCAL.name,
                coverUri = null,
                sortOrder = (maxSort + 1).coerceAtLeast(2),
                updatedAtMs = now,
                profileId = DEFAULT_PROFILE_ID,
            )
        playlistDao.upsertPlaylists(listOf(entity))
        return entity.toDomain(trackCount = 0, resolvedCoverUri = null)
    }

    suspend fun renamePlaylist(
        playlistId: String,
        newName: String,
    ) {
        val trimmed = newName.trim()
        require(trimmed.isNotEmpty()) { "Playlist name must not be blank" }
        val existing =
            playlistDao.observePlaylistRows(DEFAULT_PROFILE_ID)
                .first()
                .firstOrNull { it.playlist.id == playlistId }
                ?.playlist
        if (existing != null) {
            playlistDao.upsertPlaylists(
                listOf(existing.copy(name = trimmed, updatedAtMs = System.currentTimeMillis())),
            )
        }
    }

    suspend fun deletePlaylist(playlistId: String) {
        require(
            playlistId != SystemPlaylistId.LOVE &&
                playlistId != SystemPlaylistId.DEFAULT &&
                playlistId != SystemPlaylistId.TEMP,
        ) { "Cannot delete system playlist: $playlistId" }
        playlistDao.deletePlaylist(playlistId)
    }

    suspend fun updatePlaylistTracks(
        playlistId: String,
        add: List<Track> = emptyList(),
        removeTrackId: String? = null,
        reorderIds: List<String>? = null,
    ): Int {
        val existingTracks =
            playlistDao.observePlaylistRows(DEFAULT_PROFILE_ID)
                .first()
                .filter { it.playlist.id == playlistId }
                .mapNotNull { it.track }
        val existingIds = existingTracks.mapTo(HashSet()) { it.id }
        val now = System.currentTimeMillis()
        var addedCount = 0
        if (add.isNotEmpty()) {
            val uniqueNew = add.filter { it.id !in existingIds }.distinctBy { it.id }
            if (uniqueNew.isNotEmpty()) {
                val knownLyrics =
                    trackDao.observeTracksWithHistory()
                        .first()
                        .mapNotNull { row -> row.track.lyricUri?.let { row.track.id to it } }
                        .toMap()
                trackDao.upsertTracks(uniqueNew.map { it.toEntity(knownLyrics[it.id]) })
                val refs =
                    uniqueNew.mapIndexed { index, track ->
                        PlaylistTrackCrossRef(
                            playlistId = playlistId,
                            trackId = track.id,
                            position = existingTracks.size + index,
                            addedAtMs = now,
                        )
                    }
                playlistDao.upsertCrossRefs(refs)
                addedCount = uniqueNew.size
            }
        }
        if (removeTrackId != null) {
            playlistDao.deleteCrossRef(playlistId, removeTrackId)
        }
        if (reorderIds != null) {
            val finalOrder = (reorderIds.filter { it in existingIds } + existingTracks.map { it.id }).distinct()
            val refs =
                finalOrder.mapIndexed { index, trackId ->
                    PlaylistTrackCrossRef(
                        playlistId = playlistId,
                        trackId = trackId,
                        position = index,
                        addedAtMs = now,
                    )
                }
            if (refs.isNotEmpty()) {
                playlistDao.upsertCrossRefs(refs)
            }
        }
        return addedCount
    }
}
