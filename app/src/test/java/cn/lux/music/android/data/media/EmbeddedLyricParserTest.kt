package cn.lux.music.android.data.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

class EmbeddedLyricParserTest {
    @Test
    fun parseId3LyricsRejectsMalformedNegativeAndOverflowExtendedHeaderSizes() {
        val negativeExtBytes = byteArrayOf(0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xF0.toByte(), 0, 0, 0, 0)
        assertNull(parseId3Lyrics(negativeExtBytes, majorVersion = 3, hasExtendedHeader = true))

        val overflowExtBytes = byteArrayOf(0x00, 0x00, 0x00, 0x20, 0x01, 0x02)
        assertNull(parseId3Lyrics(overflowExtBytes, majorVersion = 3, hasExtendedHeader = true))
        assertNull(parseId3Lyrics(byteArrayOf(0x01, 0x02), majorVersion = 4, hasExtendedHeader = true))
    }

    @Test
    fun parseId3LyricsDecodesUtf16LeUsltDescriptorAndLyricWithoutMisalignment() {
        val lyricText = "[00:01.00]玻璃之歌"
        val lyricBytes = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + lyricText.toByteArray(Charsets.UTF_16LE)
        val usltPayload =
            byteArrayOf(
                0x01,
                'e'.code.toByte(),
                'n'.code.toByte(),
                'g'.code.toByte(),
                'a'.code.toByte(),
                0x00,
                0x00,
                0x00,
            ) + lyricBytes
        val frameHeader =
            byteArrayOf(
                'U'.code.toByte(),
                'S'.code.toByte(),
                'L'.code.toByte(),
                'T'.code.toByte(),
                ((usltPayload.size shr 24) and 0xFF).toByte(),
                ((usltPayload.size shr 16) and 0xFF).toByte(),
                ((usltPayload.size shr 8) and 0xFF).toByte(),
                (usltPayload.size and 0xFF).toByte(),
                0x00,
                0x00,
            )
        val tagBytes = frameHeader + usltPayload
        val id3Header =
            byteArrayOf(
                'I'.code.toByte(),
                'D'.code.toByte(),
                '3'.code.toByte(),
                0x03,
                0x00,
                0x00,
                0x00,
                0x00,
                ((tagBytes.size shr 7) and 0x7F).toByte(),
                (tagBytes.size and 0x7F).toByte(),
            )

        assertEquals(lyricText, parseId3Lyrics(tagBytes, majorVersion = 3, hasExtendedHeader = false))
        assertEquals(lyricText, extractEmbeddedLyricsFromStream(ByteArrayInputStream(id3Header + tagBytes)))
    }

    @Test
    fun parseFlacStreamReturnsNullSafelyOnTruncatedEofStream() {
        val truncatedPadding = byteArrayOf(0x81.toByte(), 0x00, 0x03, 0xE8.toByte(), 0x01, 0x02, 0x03, 0x04)
        assertNull(parseFlacStream(ByteArrayInputStream(truncatedPadding)))

        val flacMagicPlusTruncated = "fLaC".toByteArray(Charsets.ISO_8859_1) + truncatedPadding
        assertNull(extractEmbeddedLyricsFromStream(ByteArrayInputStream(flacMagicPlusTruncated)))
    }

    @Test
    fun parseFlacStreamHandlesZeroLengthVorbisCommentAndExtractsValidLyrics() {
        val zeroLenBlock =
            ByteBuffer.allocate(16)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putInt(0)
                .putInt(Int.MAX_VALUE)
                .putInt(0)
                .putInt(0)
                .array()
        val zeroLenHeader = flacBlockHeader(isLast = true, blockType = 4, size = zeroLenBlock.size)
        assertNull(parseFlacStream(ByteArrayInputStream(zeroLenHeader + zeroLenBlock)))

        val comment = "LYRICS=[00:05.00]Flac Line".toByteArray(Charsets.UTF_8)
        val validBlock =
            ByteBuffer.allocate(12 + comment.size)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putInt(0)
                .putInt(1)
                .putInt(comment.size)
                .put(comment)
                .array()
        val validHeader = flacBlockHeader(isLast = true, blockType = 4, size = validBlock.size)
        val streamBytes = "fLaC".toByteArray(Charsets.ISO_8859_1) + validHeader + validBlock
        assertEquals("[00:05.00]Flac Line", extractEmbeddedLyricsFromStream(ByteArrayInputStream(streamBytes)))
    }

    private fun flacBlockHeader(
        isLast: Boolean,
        blockType: Int,
        size: Int,
    ): ByteArray = byteArrayOf(
        ((if (isLast) 0x80 else 0) or (blockType and 0x7F)).toByte(),
        ((size shr 16) and 0xFF).toByte(),
        ((size shr 8) and 0xFF).toByte(),
        (size and 0xFF).toByte(),
    )
}
