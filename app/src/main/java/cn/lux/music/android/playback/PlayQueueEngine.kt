package cn.lux.music.android.playback

import cn.lux.music.android.domain.model.PlayMode
import cn.lux.music.android.domain.model.QueueEntry
import cn.lux.music.android.domain.model.Track
import java.util.UUID
import kotlin.random.Random

class PlayQueueEngine {
    fun enqueue(
        queue: List<QueueEntry>,
        track: Track,
        entryId: String = UUID.randomUUID().toString(),
    ): List<QueueEntry> = queue + QueueEntry(entryId = entryId, track = track)

    fun enqueueNext(
        queue: List<QueueEntry>,
        currentIndex: Int,
        track: Track,
        entryId: String = UUID.randomUUID().toString(),
    ): List<QueueEntry> {
        val entry = QueueEntry(entryId = entryId, track = track)
        val insertIndex =
            if (queue.isEmpty() || currentIndex !in queue.indices) {
                queue.size
            } else {
                currentIndex + 1
            }
        return queue.toMutableList().apply { add(insertIndex, entry) }
    }

    fun replaceQueue(
        tracks: List<Track>,
        startIndex: Int = 0,
    ): Pair<List<QueueEntry>, Int> {
        val entries = tracks.map { QueueEntry(entryId = UUID.randomUUID().toString(), track = it) }
        val resolvedIndex = if (entries.isEmpty()) -1 else startIndex.coerceIn(0, entries.lastIndex)
        return entries to resolvedIndex
    }

    fun removeAt(
        queue: List<QueueEntry>,
        currentIndex: Int,
        removeIndex: Int,
    ): Pair<List<QueueEntry>, Int> {
        if (removeIndex !in queue.indices) return queue to currentIndex
        val updated = queue.toMutableList().apply { removeAt(removeIndex) }
        val newIndex =
            when {
                updated.isEmpty() -> -1
                removeIndex < currentIndex -> currentIndex - 1
                removeIndex == currentIndex -> currentIndex.coerceAtMost(updated.lastIndex)
                else -> currentIndex
            }
        return updated to newIndex
    }

    fun move(
        queue: List<QueueEntry>,
        currentIndex: Int,
        fromIndex: Int,
        toIndex: Int,
    ): Pair<List<QueueEntry>, Int> {
        if (fromIndex !in queue.indices || toIndex !in queue.indices || fromIndex == toIndex) {
            return queue to currentIndex
        }
        val updated = queue.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        val newIndex =
            when {
                currentIndex == fromIndex -> toIndex
                fromIndex < currentIndex && currentIndex <= toIndex -> currentIndex - 1
                toIndex <= currentIndex && currentIndex < fromIndex -> currentIndex + 1
                else -> currentIndex
            }
        return updated to newIndex
    }

    fun nextIndex(
        queueSize: Int,
        currentIndex: Int,
        mode: PlayMode,
        shuffleOrder: List<Int> = emptyList(),
        manualSkip: Boolean = false,
    ): Int? {
        val effectiveMode =
            if (manualSkip && mode in setOf(PlayMode.LIST_ORDER, PlayMode.SINGLE_LOOP, PlayMode.SINGLE_STOP)) {
                PlayMode.LIST_LOOP
            } else {
                mode
            }
        return when {
            queueSize <= 0 -> null
            currentIndex !in 0 until queueSize -> 0
            effectiveMode == PlayMode.LIST_LOOP -> (currentIndex + 1) % queueSize
            effectiveMode == PlayMode.LIST_ORDER -> (currentIndex + 1).takeIf { it < queueSize }
            effectiveMode == PlayMode.SINGLE_LOOP -> currentIndex
            effectiveMode == PlayMode.SINGLE_STOP -> null
            else -> {
                val pos = if (shuffleOrder.size == queueSize) shuffleOrder.indexOf(currentIndex) else -1
                if (pos >= 0) shuffleOrder[(pos + 1) % queueSize] else (currentIndex + 1) % queueSize
            }
        }
    }

    fun prevIndex(
        queueSize: Int,
        currentIndex: Int,
        mode: PlayMode,
        shuffleOrder: List<Int> = emptyList(),
    ): Int? = when {
        queueSize <= 0 -> null
        currentIndex !in 0 until queueSize -> 0
        mode == PlayMode.RANDOM && shuffleOrder.size == queueSize -> {
            val pos = shuffleOrder.indexOf(currentIndex)
            if (pos >= 0) {
                shuffleOrder[(pos - 1 + queueSize) % queueSize]
            } else {
                (currentIndex - 1 + queueSize) % queueSize
            }
        }
        else -> (currentIndex - 1 + queueSize) % queueSize
    }

    fun buildShuffleOrder(
        size: Int,
        anchorIndex: Int,
        random: Random = Random.Default,
    ): List<Int> {
        if (size <= 0) return emptyList()
        return if (anchorIndex in 0 until size) {
            listOf(anchorIndex) + (0 until size).filter { it != anchorIndex }.shuffled(random)
        } else {
            (0 until size).shuffled(random)
        }
    }
}
