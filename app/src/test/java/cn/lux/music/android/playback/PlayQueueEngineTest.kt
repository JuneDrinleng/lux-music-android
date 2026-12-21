package cn.lux.music.android.playback

import cn.lux.music.android.domain.model.PlayMode
import cn.lux.music.android.domain.model.QueueEntry
import cn.lux.music.android.domain.model.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PlayQueueEngineTest {
    private val engine = PlayQueueEngine()
    private val trackA = track("t1", "Song A")
    private val trackB = track("t2", "Song B")
    private val trackC = track("t3", "Song C")

    @Test
    fun allowsDuplicateTracksWithUniqueEntryIdsAndEnqueueNext() {
        val (replaced, startIndex) = engine.replaceQueue(listOf(trackA, trackB, trackA), startIndex = 1)
        assertEquals(1, startIndex)
        assertEquals(3, replaced.size)
        assertEquals(3, replaced.map { it.entryId }.toSet().size)

        val appended = engine.enqueue(replaced, trackA)
        assertEquals(4, appended.size)
        assertEquals(4, appended.map { it.entryId }.toSet().size)
        assertEquals("t1", appended.last().track.id)

        val insertedNext = engine.enqueueNext(replaced, currentIndex = 0, track = trackC)
        assertEquals(listOf("t1", "t3", "t2", "t1"), insertedNext.map { it.track.id })

        val emptyInserted = engine.enqueueNext(emptyList(), currentIndex = -1, track = trackC)
        assertEquals(listOf("t3"), emptyInserted.map { it.track.id })
        assertNotEquals(emptyInserted.first().entryId, insertedNext[1].entryId)
    }

    @Test
    fun removeAtUpdatesCurrentIndexAccurately() {
        val entries =
            listOf(
                QueueEntry("e0", trackA),
                QueueEntry("e1", trackB),
                QueueEntry("e2", trackC),
            )

        val (afterBefore, idxBefore) = engine.removeAt(entries, currentIndex = 2, removeIndex = 0)
        assertEquals(listOf("e1", "e2"), afterBefore.map { it.entryId })
        assertEquals(1, idxBefore)

        val (afterMiddle, idxMiddle) = engine.removeAt(entries, currentIndex = 1, removeIndex = 1)
        assertEquals(listOf("e0", "e2"), afterMiddle.map { it.entryId })
        assertEquals(1, idxMiddle)

        val (afterLast, idxLast) = engine.removeAt(entries, currentIndex = 2, removeIndex = 2)
        assertEquals(listOf("e0", "e1"), afterLast.map { it.entryId })
        assertEquals(1, idxLast)

        val (afterAfter, idxAfter) = engine.removeAt(entries, currentIndex = 0, removeIndex = 2)
        assertEquals(listOf("e0", "e1"), afterAfter.map { it.entryId })
        assertEquals(0, idxAfter)

        val (emptyList, emptyIdx) = engine.removeAt(listOf(entries.first()), currentIndex = 0, removeIndex = 0)
        assertTrue(emptyList.isEmpty())
        assertEquals(-1, emptyIdx)

        val (unchanged, sameIdx) = engine.removeAt(entries, currentIndex = 1, removeIndex = 5)
        assertEquals(entries, unchanged)
        assertEquals(1, sameIdx)
    }

    @Test
    fun movePreservesCurrentTrackIndexAcrossAllDirections() {
        val entries =
            listOf(
                QueueEntry("e0", trackA),
                QueueEntry("e1", trackB),
                QueueEntry("e2", trackC),
            )

        val (movedCurrent, idxCurrent) = engine.move(entries, currentIndex = 0, fromIndex = 0, toIndex = 2)
        assertEquals(listOf("e1", "e2", "e0"), movedCurrent.map { it.entryId })
        assertEquals(2, idxCurrent)

        val (movedForwardAcross, idxForward) = engine.move(entries, currentIndex = 1, fromIndex = 0, toIndex = 2)
        assertEquals(listOf("e1", "e2", "e0"), movedForwardAcross.map { it.entryId })
        assertEquals(0, idxForward)

        val (movedBackwardAcross, idxBackward) = engine.move(entries, currentIndex = 1, fromIndex = 2, toIndex = 0)
        assertEquals(listOf("e2", "e0", "e1"), movedBackwardAcross.map { it.entryId })
        assertEquals(2, idxBackward)

        val (unchanged, sameIdx) = engine.move(entries, currentIndex = 1, fromIndex = 1, toIndex = 1)
        assertEquals(entries, unchanged)
        assertEquals(1, sameIdx)
    }

    @Test
    fun playModeNextCyclesInExactOrder() {
        val sequence =
            listOf(
                PlayMode.LIST_LOOP,
                PlayMode.LIST_LOOP.next(),
                PlayMode.RANDOM.next(),
                PlayMode.LIST_ORDER.next(),
                PlayMode.SINGLE_LOOP.next(),
                PlayMode.SINGLE_STOP.next(),
            )
        assertEquals(
            listOf(
                PlayMode.LIST_LOOP,
                PlayMode.RANDOM,
                PlayMode.LIST_ORDER,
                PlayMode.SINGLE_LOOP,
                PlayMode.SINGLE_STOP,
                PlayMode.LIST_LOOP,
            ),
            sequence,
        )
    }

    @Test
    fun nextAndPrevIndicesRespectAllFivePlayModesAndManualSkip() {
        val shuffle = listOf(2, 0, 1)

        assertEquals(0, engine.nextIndex(3, 2, PlayMode.LIST_LOOP, manualSkip = false))
        assertEquals(2, engine.prevIndex(3, 0, PlayMode.LIST_LOOP))

        assertEquals(1, engine.nextIndex(3, 0, PlayMode.LIST_ORDER, manualSkip = false))
        assertNull(engine.nextIndex(3, 2, PlayMode.LIST_ORDER, manualSkip = false))
        assertEquals(0, engine.nextIndex(3, 2, PlayMode.LIST_ORDER, manualSkip = true))

        assertEquals(1, engine.nextIndex(3, 1, PlayMode.SINGLE_LOOP, manualSkip = false))
        assertEquals(2, engine.nextIndex(3, 1, PlayMode.SINGLE_LOOP, manualSkip = true))

        assertNull(engine.nextIndex(3, 1, PlayMode.SINGLE_STOP, manualSkip = false))
        assertEquals(2, engine.nextIndex(3, 1, PlayMode.SINGLE_STOP, manualSkip = true))

        assertEquals(0, engine.nextIndex(3, 2, PlayMode.RANDOM, shuffleOrder = shuffle, manualSkip = false))
        assertEquals(2, engine.nextIndex(3, 1, PlayMode.RANDOM, shuffleOrder = shuffle, manualSkip = true))
        assertEquals(1, engine.prevIndex(3, 2, PlayMode.RANDOM, shuffleOrder = shuffle))

        assertNull(engine.nextIndex(0, -1, PlayMode.LIST_LOOP))
        assertNull(engine.prevIndex(0, -1, PlayMode.LIST_LOOP))
        assertEquals(0, engine.nextIndex(3, -1, PlayMode.LIST_LOOP))
    }

    @Test
    fun buildShuffleOrderAnchorsCurrentTrackFirstWithoutDuplicates() {
        assertTrue(engine.buildShuffleOrder(0, anchorIndex = 0).isEmpty())

        val anchored = engine.buildShuffleOrder(size = 6, anchorIndex = 4, random = Random(42))
        assertEquals(4, anchored.first())
        assertEquals((0 until 6).toList(), anchored.sorted())

        val unanchored = engine.buildShuffleOrder(size = 5, anchorIndex = -1, random = Random(42))
        assertEquals((0 until 5).toList(), unanchored.sorted())
    }

    @Test
    fun edgeCasesForMoveRemoveRandomFallbackAndSingleTrackModes() {
        val entries = listOf(QueueEntry("e0", trackA), QueueEntry("e1", trackB))

        assertEquals(entries to 0, engine.removeAt(entries, currentIndex = 0, removeIndex = -1))
        assertEquals(entries to 0, engine.move(entries, currentIndex = 0, fromIndex = -1, toIndex = 1))
        assertEquals(entries to 0, engine.move(entries, currentIndex = 0, fromIndex = 0, toIndex = -1))
        assertEquals(entries to 0, engine.move(entries, currentIndex = 0, fromIndex = 2, toIndex = 0))
        assertEquals(entries to 0, engine.move(entries, currentIndex = 0, fromIndex = 0, toIndex = 2))

        assertEquals(1, engine.nextIndex(3, 0, PlayMode.RANDOM, shuffleOrder = emptyList()))
        assertEquals(2, engine.prevIndex(3, 0, PlayMode.RANDOM, shuffleOrder = emptyList()))
        assertEquals(2, engine.nextIndex(3, 1, PlayMode.RANDOM, shuffleOrder = listOf(0, 1)))
        assertEquals(0, engine.prevIndex(3, 1, PlayMode.RANDOM, shuffleOrder = listOf(0, 1)))
        assertEquals(2, engine.nextIndex(3, 1, PlayMode.RANDOM, shuffleOrder = listOf(0, 2, 0)))
        assertEquals(0, engine.prevIndex(3, 1, PlayMode.RANDOM, shuffleOrder = listOf(0, 2, 0)))

        assertNull(engine.nextIndex(1, 0, PlayMode.SINGLE_STOP, manualSkip = false))
        assertEquals(0, engine.nextIndex(1, 0, PlayMode.SINGLE_STOP, manualSkip = true))
        assertEquals(0, engine.nextIndex(1, 0, PlayMode.SINGLE_LOOP, manualSkip = false))
        assertEquals(0, engine.nextIndex(1, 0, PlayMode.SINGLE_LOOP, manualSkip = true))
        assertEquals(0, engine.prevIndex(1, 0, PlayMode.SINGLE_STOP))
    }

    private fun track(
        id: String,
        title: String,
    ): Track = Track(
        id = id,
        title = title,
        artist = "Artist",
        album = "Album",
        durationMs = 180_000L,
    )
}
