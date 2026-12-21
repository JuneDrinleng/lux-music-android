package cn.lux.music.android.playback

import cn.lux.music.android.domain.model.LyricDocument
import cn.lux.music.android.domain.model.LyricLine
import kotlin.math.abs

private const val MAX_ALIGNMENT_DELTA_MS = 50L
private const val MAX_OFFSET_MS = 600_000L
private val timestampRegex = Regex("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?]")
private val offsetRegex = Regex("^\\[offset:\\s*([+-]?\\d+)\\s*]$", RegexOption.IGNORE_CASE)

object LyricParser {
    fun parse(
        lrcText: String,
        translationLrc: String? = null,
        romaLrc: String? = null,
    ): LyricDocument {
        val (offsetMs, mainEntries) = parseEntries(lrcText)
        val (transOffset, transEntries) = translationLrc?.let(::parseEntries) ?: (0L to emptyList())
        val (romaOffset, romaEntries) = romaLrc?.let(::parseEntries) ?: (0L to emptyList())
        val lines =
            mainEntries.map { (timeMs, text) ->
                LyricLine(
                    timeMs = timeMs,
                    text = text,
                    translation = findAlignedExtra(transEntries, timeMs + (transOffset - offsetMs)),
                    roma = findAlignedExtra(romaEntries, timeMs + (romaOffset - offsetMs)),
                )
            }
        return LyricDocument(lines = lines, offsetMs = offsetMs)
    }

    fun findActiveLineIndex(
        lines: List<LyricLine>,
        positionMs: Long,
        offsetMs: Long = 0L,
    ): Int {
        val target = positionMs + offsetMs
        var result = -1
        if (lines.isNotEmpty() && target >= lines.first().timeMs) {
            var low = 0
            var high = lines.lastIndex
            while (low <= high) {
                val mid = (low + high) ushr 1
                if (lines[mid].timeMs <= target) {
                    result = mid
                    low = mid + 1
                } else {
                    high = mid - 1
                }
            }
        }
        return result
    }

    private fun parseEntries(lrcText: String): Pair<Long, List<Pair<Long, String>>> {
        var offsetMs = 0L
        val entries = mutableListOf<Pair<Long, String>>()
        for (trimmed in lrcText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }) {
            val offsetMatch = offsetRegex.matchEntire(trimmed)
            if (offsetMatch != null) {
                val parsed = offsetMatch.groupValues[1].toLongOrNull() ?: offsetMs
                offsetMs = parsed.coerceIn(-MAX_OFFSET_MS, MAX_OFFSET_MS)
                continue
            }
            val text = trimmed.replace(timestampRegex, "").trim()
            val matches = if (text.isNotEmpty()) timestampRegex.findAll(trimmed) else emptySequence()
            for (match in matches) {
                val minutes = match.groupValues[1].toLong()
                val seconds = match.groupValues[2].toLong()
                val sub = match.groupValues[3]
                val millis = if (sub.isEmpty()) 0L else sub.padEnd(3, '0').take(3).toLong()
                entries.add(minutes * 60_000L + seconds * 1_000L + millis to text)
            }
        }
        return offsetMs to entries.sortedBy { it.first }
    }

    private fun findAlignedExtra(
        extras: List<Pair<Long, String>>,
        targetMs: Long,
    ): String? {
        if (extras.isEmpty()) return null
        return extras
            .filter { abs(it.first - targetMs) <= MAX_ALIGNMENT_DELTA_MS }
            .minByOrNull { abs(it.first - targetMs) }
            ?.second
    }
}
