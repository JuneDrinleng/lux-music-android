package cn.lux.music.android.playback

import cn.lux.music.android.data.repository.PlaybackSnapshotCodec
import cn.lux.music.android.domain.model.PlayMode
import cn.lux.music.android.domain.model.PlaybackRestoreSnapshot
import cn.lux.music.android.domain.model.QueueEntry
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.domain.model.TrackSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackSnapshotCodecTest {
    @Test
    fun roundTripPreservesDuplicateTracksAndAllMetadataFields() {
        val duplicateTrack =
            Track(
                id = "local:42",
                title = "Midnight Glass",
                artist = "Lux",
                album = "Liquid",
                durationMs = 245_120L,
                source = TrackSource.LOCAL,
                mediaUri = "content://media/external/audio/media/42",
                coverUri = "content://media/external/audio/media/42",
                filePath = "/storage/emulated/0/Music/midnight.flac",
                sizeBytes = 28_400_120L,
                dateAddedSec = 1_730_000_000L,
                lyricUri = "file:///data/user/0/cn.lux.music.android/files/lyrics/local_42.lrc",
            )
        val onlineTrack =
            Track(
                id = "wy:9981",
                title = "Skyline",
                artist = "Echo",
                album = "Horizon",
                durationMs = 198_000L,
                source = TrackSource.WY,
                mediaUri = null,
                coverUri = null,
                filePath = null,
                lyricUri = null,
            )
        val snapshot =
            PlaybackRestoreSnapshot(
                entries =
                listOf(
                    QueueEntry(entryId = "slot-1", track = duplicateTrack),
                    QueueEntry(entryId = "slot-2", track = onlineTrack),
                    QueueEntry(entryId = "slot-3", track = duplicateTrack),
                ),
                currentIndex = 2,
                positionMs = 83_450L,
                playMode = PlayMode.RANDOM,
                sourceListId = "pl_favorites",
                sourceListName = "Night Mix",
                updatedAtMs = 1_735_000_123L,
            )

        val encoded = PlaybackSnapshotCodec.encode(snapshot)
        val decoded = PlaybackSnapshotCodec.decode(encoded)

        assertEquals(snapshot, decoded)
        assertEquals(listOf("slot-1", "slot-2", "slot-3"), decoded?.entries?.map { it.entryId })
        assertEquals(listOf("local:42", "wy:9981", "local:42"), decoded?.entries?.map { it.track.id })
        assertEquals(duplicateTrack.lyricUri, decoded?.entries?.first()?.track?.lyricUri)
    }

    @Test
    fun roundTripPreservesNullableSourceListAndClampsOutOfRangeValues() {
        val track =
            Track(
                id = "local:1",
                title = "Solo",
                artist = "Artist",
                album = "Single",
                durationMs = 120_000L,
            )
        val emptySnapshot =
            PlaybackRestoreSnapshot(
                entries = emptyList(),
                currentIndex = 3,
                positionMs = -500L,
                playMode = PlayMode.SINGLE_LOOP,
                sourceListId = null,
                sourceListName = null,
                updatedAtMs = 100L,
            )
        val decodedEmpty = PlaybackSnapshotCodec.decode(PlaybackSnapshotCodec.encode(emptySnapshot))
        assertNotNull(decodedEmpty)
        assertTrue(decodedEmpty!!.entries.isEmpty())
        assertEquals(-1, decodedEmpty.currentIndex)
        assertEquals(0L, decodedEmpty.positionMs)
        assertNull(decodedEmpty.sourceListId)
        assertNull(decodedEmpty.sourceListName)

        val outOfBounds =
            emptySnapshot.copy(
                entries = listOf(QueueEntry("slot-a", track)),
                currentIndex = 9,
                positionMs = -10L,
            )
        val decodedClamped = PlaybackSnapshotCodec.decode(PlaybackSnapshotCodec.encode(outOfBounds))
        assertEquals(0, decodedClamped?.currentIndex)
        assertEquals(0L, decodedClamped?.positionMs)
    }

    @Test
    fun malformedOrInvalidEnumJsonReturnsNullSafely() {
        assertNull(PlaybackSnapshotCodec.decode(""))
        assertNull(PlaybackSnapshotCodec.decode("{not valid json"))
        assertNull(PlaybackSnapshotCodec.decode("""{"currentIndex":0}"""))
        assertNull(
            PlaybackSnapshotCodec.decode(
                """{"entries":[],"currentIndex":-1,"positionMs":0,"playMode":"UNKNOWN_MODE"}""",
            ),
        )
        assertNull(
            PlaybackSnapshotCodec.decode(
                """
                {
                  "entries":[{"entryId":"e1","track":{"id":"t1","title":"T","durationMs":1,"source":"BAD_SRC"}}],
                  "currentIndex":0,
                  "playMode":"LIST_LOOP"
                }
                """.trimIndent(),
            ),
        )
        assertNull(
            PlaybackSnapshotCodec.decode(
                """
                {
                  "entries":[{"entryId":"e1","track":{"title":"Missing Id and Duration"}}],
                  "currentIndex":0,
                  "playMode":"LIST_LOOP"
                }
                """.trimIndent(),
            ),
        )
    }
}
