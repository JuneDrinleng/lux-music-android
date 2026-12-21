package cn.lux.music.android.data.repository

import cn.lux.music.android.data.db.PlayHistoryEntity
import cn.lux.music.android.data.db.PlaybackSnapshotDao
import cn.lux.music.android.data.db.PlaybackSnapshotEntity
import cn.lux.music.android.data.db.TrackMetadataDao
import cn.lux.music.android.data.db.toDomain
import cn.lux.music.android.data.db.toEntity
import cn.lux.music.android.domain.model.PlayMode
import cn.lux.music.android.domain.model.PlaybackRestoreSnapshot
import cn.lux.music.android.domain.model.QueueEntry
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.domain.model.TrackSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

private const val LOCAL_PROFILE_ID = "local"

class PlaybackSnapshotStore(
    private val snapshotDao: PlaybackSnapshotDao,
    private val trackDao: TrackMetadataDao,
) {
    suspend fun savePlaybackSnapshot(snapshot: PlaybackRestoreSnapshot) {
        snapshotDao.upsertSnapshot(
            PlaybackSnapshotEntity(
                profileId = LOCAL_PROFILE_ID,
                payloadJson = PlaybackSnapshotCodec.encode(snapshot),
                updatedAtMs = snapshot.updatedAtMs,
            ),
        )
    }

    suspend fun loadPlaybackSnapshot(): PlaybackRestoreSnapshot? {
        val entity = snapshotDao.getSnapshot(LOCAL_PROFILE_ID)
        return entity?.let { PlaybackSnapshotCodec.decode(it.payloadJson) }
    }

    suspend fun recordPlayHistory(track: Track) {
        val rows = trackDao.observeTracksWithHistory().first()
        val existing = rows.firstOrNull { it.track.id == track.id }
        trackDao.upsertTracks(listOf(track.toEntity(preservedLyricUri = existing?.track?.lyricUri)))
        trackDao.upsertPlayHistory(
            PlayHistoryEntity(
                trackId = track.id,
                playedAtMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun saveLocalTracks(tracks: List<Track>) {
        if (tracks.isEmpty()) return
        val existingLyrics =
            trackDao.observeTracksWithHistory()
                .first()
                .mapNotNull { row -> row.track.lyricUri?.let { row.track.id to it } }
                .toMap()
        trackDao.upsertTracks(tracks.map { it.toEntity(preservedLyricUri = existingLyrics[it.id]) })
    }

    suspend fun updateTrackLyricUri(
        trackId: String,
        lyricUri: String?,
    ) {
        val existing =
            trackDao.observeTracksWithHistory()
                .first()
                .firstOrNull { it.track.id == trackId }
                ?.track
        if (existing != null) {
            trackDao.upsertTracks(listOf(existing.copy(lyricUri = lyricUri)))
        }
    }

    fun observeLocalTracks(): Flow<List<Track>> = trackDao.observeTracksWithHistory().map { rows ->
        rows.filter { it.track.source == TrackSource.LOCAL.name }
            .map { it.track.toDomain() }
    }
}

object PlaybackSnapshotCodec {
    fun encode(snapshot: PlaybackRestoreSnapshot): String {
        val entriesJson = JSONArray()
        for (entry in snapshot.entries) {
            entriesJson.put(
                JSONObject().apply {
                    put("entryId", entry.entryId)
                    put("track", encodeTrack(entry.track))
                },
            )
        }
        return JSONObject().apply {
            put("entries", entriesJson)
            put("currentIndex", snapshot.currentIndex)
            put("positionMs", snapshot.positionMs)
            put("playMode", snapshot.playMode.name)
            put("sourceListId", snapshot.sourceListId)
            put("sourceListName", snapshot.sourceListName)
            put("updatedAtMs", snapshot.updatedAtMs)
        }.toString()
    }

    fun decode(json: String): PlaybackRestoreSnapshot? = try {
        val root = JSONObject(json)
        val entriesArray = root.getJSONArray("entries")
        val entries =
            List(entriesArray.length()) { index ->
                val item = entriesArray.getJSONObject(index)
                QueueEntry(
                    entryId = item.getString("entryId"),
                    track = decodeTrack(item.getJSONObject("track")),
                )
            }
        val rawIndex = root.getInt("currentIndex")
        val safeIndex = if (entries.isEmpty()) -1 else rawIndex.coerceIn(0, entries.lastIndex)
        PlaybackRestoreSnapshot(
            entries = entries,
            currentIndex = safeIndex,
            positionMs = root.optLong("positionMs", 0L).coerceAtLeast(0L),
            playMode = PlayMode.valueOf(root.getString("playMode")),
            sourceListId = root.takeIf { !it.isNull("sourceListId") }?.optString("sourceListId"),
            sourceListName = root.takeIf { !it.isNull("sourceListName") }?.optString("sourceListName"),
            updatedAtMs = root.optLong("updatedAtMs", 0L),
        )
    } catch (_: JSONException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun encodeTrack(track: Track): JSONObject = JSONObject().apply {
        put("id", track.id)
        put("title", track.title)
        put("artist", track.artist)
        put("album", track.album)
        put("durationMs", track.durationMs)
        put("source", track.source.name)
        put("mediaUri", track.mediaUri)
        put("coverUri", track.coverUri)
        put("filePath", track.filePath)
        put("sizeBytes", track.sizeBytes)
        put("dateAddedSec", track.dateAddedSec)
        put("lyricUri", track.lyricUri)
    }

    private fun decodeTrack(obj: JSONObject): Track = Track(
        id = obj.getString("id"),
        title = obj.getString("title"),
        artist = obj.optString("artist", ""),
        album = obj.optString("album", ""),
        durationMs = obj.getLong("durationMs"),
        source = TrackSource.valueOf(obj.optString("source", TrackSource.LOCAL.name)),
        mediaUri = obj.takeIf { !it.isNull("mediaUri") }?.optString("mediaUri"),
        coverUri = obj.takeIf { !it.isNull("coverUri") }?.optString("coverUri"),
        filePath = obj.takeIf { !it.isNull("filePath") }?.optString("filePath"),
        sizeBytes = obj.optLong("sizeBytes", 0L),
        dateAddedSec = obj.optLong("dateAddedSec", 0L),
        lyricUri = obj.takeIf { !it.isNull("lyricUri") }?.optString("lyricUri"),
    )
}
