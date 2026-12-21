package cn.lux.music.android.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cn.lux.music.android.domain.model.PlaybackRestoreSnapshot
import cn.lux.music.android.domain.model.PlaybackUiState
import cn.lux.music.android.domain.model.Playlist
import cn.lux.music.android.domain.model.PlaylistOrigin
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.domain.model.TrackSource

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val source: String,
    val mediaUri: String?,
    val coverUri: String?,
    val filePath: String?,
    val sizeBytes: Long,
    val dateAddedSec: Long,
    val lyricUri: String?,
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val origin: String,
    val coverUri: String?,
    val sortOrder: Int,
    val updatedAtMs: Long,
    val profileId: String = "local",
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["trackId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["playlistId", "position"]),
        Index(value = ["trackId"]),
    ],
)
data class PlaylistTrackCrossRef(
    val playlistId: String,
    val trackId: String,
    val position: Int,
    val addedAtMs: Long,
)

@Entity(
    tableName = "play_history",
    foreignKeys = [
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["trackId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["playedAtMs"])],
)
data class PlayHistoryEntity(
    @PrimaryKey val trackId: String,
    val playedAtMs: Long,
    val playCount: Int = 1,
)

@Entity(tableName = "playback_snapshot")
data class PlaybackSnapshotEntity(
    @PrimaryKey val profileId: String = "local",
    val payloadJson: String,
    val updatedAtMs: Long,
)

internal fun Track.toEntity(preservedLyricUri: String? = null): TrackEntity = TrackEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    durationMs = durationMs,
    source = source.name,
    mediaUri = mediaUri,
    coverUri = coverUri,
    filePath = filePath,
    sizeBytes = sizeBytes,
    dateAddedSec = dateAddedSec,
    lyricUri = lyricUri ?: preservedLyricUri,
)

internal fun TrackEntity.toDomain(): Track = Track(
    id = id,
    title = title,
    artist = artist,
    album = album,
    durationMs = durationMs,
    source = TrackSource.entries.firstOrNull { it.name == source } ?: TrackSource.LOCAL,
    mediaUri = mediaUri,
    coverUri = coverUri,
    filePath = filePath,
    sizeBytes = sizeBytes,
    dateAddedSec = dateAddedSec,
    lyricUri = lyricUri,
)

internal fun PlaylistEntity.toDomain(
    trackCount: Int,
    resolvedCoverUri: String?,
): Playlist = Playlist(
    id = id,
    name = name,
    origin = PlaylistOrigin.entries.firstOrNull { it.name == origin } ?: PlaylistOrigin.USER_LOCAL,
    trackCount = trackCount,
    coverUri = coverUri ?: resolvedCoverUri,
    sortOrder = sortOrder,
    updatedAtMs = updatedAtMs,
    profileId = profileId,
)

internal fun PlaybackUiState.toRestoreSnapshot(
    updatedAtMs: Long = System.currentTimeMillis(),
): PlaybackRestoreSnapshot = PlaybackRestoreSnapshot(
    entries = queue,
    currentIndex = currentIndex,
    positionMs = positionMs,
    playMode = playMode,
    sourceListId = sourceListId,
    sourceListName = sourceListName,
    updatedAtMs = updatedAtMs,
)
