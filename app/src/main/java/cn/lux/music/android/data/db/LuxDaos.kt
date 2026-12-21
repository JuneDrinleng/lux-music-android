package cn.lux.music.android.data.db

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class PlaylistRow(
    @Embedded val playlist: PlaylistEntity,
    @Embedded(prefix = "track_") val track: TrackEntity?,
)

data class TrackWithHistoryRow(
    @Embedded val track: TrackEntity,
    val lastPlayedAtMs: Long?,
)

@Dao
interface PlaylistDao {
    @Query(
        """
        SELECT p.*,
               t.id AS track_id,
               t.title AS track_title,
               t.artist AS track_artist,
               t.album AS track_album,
               t.durationMs AS track_durationMs,
               t.source AS track_source,
               t.mediaUri AS track_mediaUri,
               t.coverUri AS track_coverUri,
               t.filePath AS track_filePath,
               t.sizeBytes AS track_sizeBytes,
               t.dateAddedSec AS track_dateAddedSec,
               t.lyricUri AS track_lyricUri
        FROM playlists p
        LEFT JOIN playlist_tracks pt ON pt.playlistId = p.id
        LEFT JOIN tracks t ON t.id = pt.trackId
        WHERE p.profileId = :profileId AND p.id != 'temp'
        ORDER BY p.sortOrder ASC, p.updatedAtMs DESC, pt.position ASC
        """,
    )
    fun observePlaylistRows(profileId: String): Flow<List<PlaylistRow>>

    @Upsert
    suspend fun upsertPlaylists(playlists: List<PlaylistEntity>)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: String)

    @Upsert
    suspend fun upsertCrossRefs(refs: List<PlaylistTrackCrossRef>)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun deleteCrossRef(
        playlistId: String,
        trackId: String,
    )
}

@Dao
interface TrackMetadataDao {
    @Upsert
    suspend fun upsertTracks(tracks: List<TrackEntity>)

    @Query(
        """
        SELECT t.*, h.playedAtMs AS lastPlayedAtMs
        FROM tracks t
        LEFT JOIN play_history h ON h.trackId = t.id
        ORDER BY t.dateAddedSec DESC, t.title ASC
        """,
    )
    fun observeTracksWithHistory(): Flow<List<TrackWithHistoryRow>>

    @Upsert
    suspend fun upsertPlayHistory(entry: PlayHistoryEntity)
}

@Dao
interface PlaybackSnapshotDao {
    @Query("SELECT * FROM playback_snapshot WHERE profileId = :profileId")
    suspend fun getSnapshot(profileId: String): PlaybackSnapshotEntity?

    @Upsert
    suspend fun upsertSnapshot(snapshot: PlaybackSnapshotEntity)
}
