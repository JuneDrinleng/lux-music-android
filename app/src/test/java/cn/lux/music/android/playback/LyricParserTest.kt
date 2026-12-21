package cn.lux.music.android.playback

import cn.lux.music.android.domain.model.LyricLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricParserTest {
    @Test
    fun parsesMultiTimestampFormatsAndSortsChronologically() {
        val raw =
            """
            [ti:Sample Track]
            [ar:Lux Artist]
            [al:Test Album]
            [01:04.50][00:12.00]Repeated chorus
            [00:05.25]First line
            [00:18.345]Millisecond line
            [00:20:40]Colon format
            [00:25]Whole second line
            [00:30.00]
            """.trimIndent()

        val doc = LyricParser.parse(raw)

        assertEquals(0L, doc.offsetMs)
        assertEquals(
            listOf(
                LyricLine(timeMs = 5_250L, text = "First line"),
                LyricLine(timeMs = 12_000L, text = "Repeated chorus"),
                LyricLine(timeMs = 18_345L, text = "Millisecond line"),
                LyricLine(timeMs = 20_400L, text = "Colon format"),
                LyricLine(timeMs = 25_000L, text = "Whole second line"),
                LyricLine(timeMs = 64_500L, text = "Repeated chorus"),
            ),
            doc.lines,
        )
        assertFalse(doc.hasTranslation)
        assertFalse(doc.hasRoma)
    }

    @Test
    fun parsesSignedAndCaseInsensitiveOffsetTag() {
        val positiveDoc = LyricParser.parse("[offset:+250]\n[00:10.00]Line A")
        val negativeDoc = LyricParser.parse("[OFFSET:-150]\n[00:10.00]Line B")

        assertEquals(250L, positiveDoc.offsetMs)
        assertEquals(-150L, negativeDoc.offsetMs)
    }

    @Test
    fun alignsTranslationAndRomaWithinFiftyMillisTolerance() {
        val mainLrc =
            """
            [00:10.00]Line exact
            [00:20.00]Line plus fifty
            [00:30.00]Line minus fifty
            [00:40.00]Line outside tolerance
            [00:50.00]Line closest wins
            """.trimIndent()
        val transLrc =
            """
            [00:10.00]Trans exact
            [00:20.05]Trans plus fifty
            [00:29.95]Trans minus fifty
            [00:40.051]Trans too far
            [00:50.04]Trans farther
            [00:50.01]Trans closer
            """.trimIndent()
        val romaLrc =
            """
            [00:10.00]Roma exact
            [00:30.05]Roma plus fifty
            [00:39.949]Roma too far
            """.trimIndent()

        val doc = LyricParser.parse(mainLrc, translationLrc = transLrc, romaLrc = romaLrc)

        assertTrue(doc.hasTranslation)
        assertTrue(doc.hasRoma)
        assertEquals("Trans exact", doc.lines[0].translation)
        assertEquals("Roma exact", doc.lines[0].roma)
        assertEquals("Trans plus fifty", doc.lines[1].translation)
        assertNull(doc.lines[1].roma)
        assertEquals("Trans minus fifty", doc.lines[2].translation)
        assertEquals("Roma plus fifty", doc.lines[2].roma)
        assertNull(doc.lines[3].translation)
        assertNull(doc.lines[3].roma)
        assertEquals("Trans closer", doc.lines[4].translation)
    }

    @Test
    fun skipsEmptyAndMetadataOnlyInputs() {
        val doc =
            LyricParser.parse(
                lrcText = "\n[ti:Only Meta]\n[ar:Someone]\n[00:10.00]   \n[by:Author]\n",
            )

        assertTrue(doc.lines.isEmpty())
        assertEquals(-1, LyricParser.findActiveLineIndex(doc.lines, positionMs = 5_000L))
    }

    @Test
    fun findActiveLineIndexRespectsBinarySearchBoundariesAndOffset() {
        val lines =
            listOf(
                LyricLine(timeMs = 5_000L, text = "One"),
                LyricLine(timeMs = 10_000L, text = "Two"),
                LyricLine(timeMs = 10_000L, text = "Two duplicate"),
                LyricLine(timeMs = 20_000L, text = "Three"),
            )

        assertEquals(-1, LyricParser.findActiveLineIndex(lines, positionMs = 0L))
        assertEquals(-1, LyricParser.findActiveLineIndex(lines, positionMs = 4_999L))
        assertEquals(0, LyricParser.findActiveLineIndex(lines, positionMs = 5_000L))
        assertEquals(0, LyricParser.findActiveLineIndex(lines, positionMs = 9_999L))
        assertEquals(2, LyricParser.findActiveLineIndex(lines, positionMs = 10_000L))
        assertEquals(2, LyricParser.findActiveLineIndex(lines, positionMs = 19_999L))
        assertEquals(3, LyricParser.findActiveLineIndex(lines, positionMs = 20_000L))
        assertEquals(3, LyricParser.findActiveLineIndex(lines, positionMs = 99_000L))
        assertEquals(2, LyricParser.findActiveLineIndex(lines, positionMs = 9_750L, offsetMs = 250L))
        assertEquals(0, LyricParser.findActiveLineIndex(lines, positionMs = 9_749L, offsetMs = 250L))
    }

    @Test
    fun clampsExtremeOffsetTagsWithoutLongOverflow() {
        val maxOverflowDoc = LyricParser.parse("[offset:9223372036854775807]\n[00:10.00]Line")
        val minOverflowDoc = LyricParser.parse("[offset:-9223372036854775807]\n[00:10.00]Line")
        val beyondIntDoc = LyricParser.parse("[offset:99999999999999999999999]\n[00:10.00]Line")

        assertEquals(600_000L, maxOverflowDoc.offsetMs)
        assertEquals(-600_000L, minOverflowDoc.offsetMs)
        assertEquals(0L, beyondIntDoc.offsetMs)
        assertEquals(
            0,
            LyricParser.findActiveLineIndex(maxOverflowDoc.lines, positionMs = 1_000L, maxOverflowDoc.offsetMs),
        )
    }

    @Test
    fun alignsTranslationAndRomaUsingTheirOwnOffsetAndDuplicateTimestamps() {
        val mainLrc =
            """
            [offset:200]
            [00:10.00]Main A
            [00:10.00]Main A Dup
            [00:20.00]Main B
            """.trimIndent()
        val transLrc =
            """
            [offset:1200]
            [00:11.00]Trans A
            [00:21.00]Trans B
            """.trimIndent()
        val romaLrc =
            """
            [offset:-800]
            [00:09.00]Roma A
            [00:19.00]Roma B
            """.trimIndent()

        val doc = LyricParser.parse(mainLrc, translationLrc = transLrc, romaLrc = romaLrc)

        assertEquals(200L, doc.offsetMs)
        assertEquals(3, doc.lines.size)
        assertEquals("Trans A", doc.lines[0].translation)
        assertEquals("Trans A", doc.lines[1].translation)
        assertEquals("Roma A", doc.lines[0].roma)
        assertEquals("Roma A", doc.lines[1].roma)
        assertEquals("Trans B", doc.lines[2].translation)
        assertEquals("Roma B", doc.lines[2].roma)
        assertEquals(1, LyricParser.findActiveLineIndex(doc.lines, positionMs = 9_800L, offsetMs = doc.offsetMs))
    }
}
