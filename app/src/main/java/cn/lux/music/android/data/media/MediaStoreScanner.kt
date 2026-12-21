package cn.lux.music.android.data.media

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import cn.lux.music.android.domain.model.Track
import cn.lux.music.android.domain.model.TrackSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val MAX_LYRIC_BYTES = 1024 * 1024
private const val UNKNOWN_MEDIA_TAG = "<unknown>"
private const val DEFAULT_ARTIST_LABEL = "未知歌手"
private val usltFrameIds = setOf("USLT", "ULT")
private val vorbisLyricKeys = setOf("LYRICS", "UNSYNCEDLYRICS")
private val id3Charsets =
    mapOf(
        1 to Charsets.UTF_16,
        2 to Charsets.UTF_16BE,
        3 to Charsets.UTF_8,
    )

class MediaStoreScanner(private val context: Context) {
    suspend fun scanDeviceAudio(): List<Track> = withContext(Dispatchers.IO) {
        val granted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        if (!granted) return@withContext emptyList()
        val projection =
            arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.DATE_ADDED,
            )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 0"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        val tracks = mutableListOf<Track>()
        try {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder,
            )?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataCol = c.getColumnIndex(MediaStore.Audio.Media.DATA)
                val sizeCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val dateCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                while (c.moveToNext()) {
                    val mediaId = c.getLong(idCol)
                    val contentUri =
                        ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, mediaId).toString()
                    val rawArtist = c.getString(artistCol).orEmpty()
                    val rawAlbum = c.getString(albumCol).orEmpty()
                    tracks.add(
                        Track(
                            id = "local:$mediaId",
                            title = c.getString(titleCol).orEmpty().ifBlank { "未知曲目" },
                            artist =
                            rawArtist.takeIf { it.isNotBlank() && it != UNKNOWN_MEDIA_TAG }
                                ?: DEFAULT_ARTIST_LABEL,
                            album = rawAlbum.takeIf { it != UNKNOWN_MEDIA_TAG }.orEmpty(),
                            durationMs = c.getLong(durationCol),
                            source = TrackSource.LOCAL,
                            mediaUri = contentUri,
                            coverUri = contentUri,
                            filePath = dataCol.takeIf { it >= 0 }?.let(c::getString),
                            sizeBytes = c.getLong(sizeCol),
                            dateAddedSec = c.getLong(dateCol),
                        ),
                    )
                }
            }
        } catch (_: SecurityException) {
            return@withContext emptyList()
        } catch (_: IllegalArgumentException) {
            return@withContext emptyList()
        }
        tracks
    }

    suspend fun extractEmbeddedLyrics(mediaUri: String): String? = withContext(Dispatchers.IO) {
        val stream =
            try {
                context.contentResolver.openInputStream(Uri.parse(mediaUri))
            } catch (_: IOException) {
                null
            } catch (_: SecurityException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        try {
            stream?.use(::extractEmbeddedLyricsFromStream)
        } catch (_: IOException) {
            null
        }
    }

    suspend fun importLrcFromUri(
        trackId: String,
        sourceUri: String,
    ): String? = withContext(Dispatchers.IO) {
        try {
            val content =
                context.contentResolver.openInputStream(Uri.parse(sourceUri))?.use { input ->
                    val bytes = input.readNBytes(MAX_LYRIC_BYTES)
                    String(bytes, Charsets.UTF_8).trim()
                }
            if (content.isNullOrBlank()) return@withContext null
            val dir = File(context.filesDir, "lyrics").apply { mkdirs() }
            val safeName = trackId.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val target = File(dir, "$safeName.lrc")
            target.writeText(content, Charsets.UTF_8)
            Uri.fromFile(target).toString()
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    suspend fun readLyricsText(track: Track): String? = withContext(Dispatchers.IO) {
        val imported =
            track.lyricUri?.let { uriStr ->
                try {
                    context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { input ->
                        String(input.readNBytes(MAX_LYRIC_BYTES), Charsets.UTF_8).takeIf { it.isNotBlank() }
                    }
                } catch (_: IOException) {
                    null
                } catch (_: SecurityException) {
                    null
                } catch (_: IllegalArgumentException) {
                    null
                }
            }
        imported ?: track.mediaUri?.let { extractEmbeddedLyrics(it) }
    }
}

internal fun extractEmbeddedLyricsFromStream(stream: InputStream): String? = try {
    val magic = stream.readNBytes(4)
    val header = if (magic.size == 4) String(magic, Charsets.ISO_8859_1) else ""
    val rest = if (header.startsWith("ID3")) stream.readNBytes(6) else ByteArray(0)
    when {
        rest.size == 6 -> {
            val fullHeader = magic + rest
            val tagSize = readTagInt(fullHeader, 6, 4, synchsafe = true).coerceAtMost(MAX_LYRIC_BYTES)
            parseId3Lyrics(
                tagBytes = stream.readNBytes(tagSize),
                majorVersion = fullHeader[3].toInt() and 0xFF,
                hasExtendedHeader = (fullHeader[5].toInt() and 0x40) != 0,
            )
        }
        header == "fLaC" -> parseFlacStream(stream)
        else -> null
    }
} catch (_: IOException) {
    null
}

internal fun parseId3Lyrics(
    tagBytes: ByteArray,
    majorVersion: Int,
    hasExtendedHeader: Boolean,
): String? {
    val isV4 = majorVersion == 4
    var offset = 0
    var validHeader = !hasExtendedHeader || tagBytes.size >= 4
    if (hasExtendedHeader && validHeader) {
        val extSize = readTagInt(tagBytes, 0, 4, synchsafe = isV4)
        if (!isV4) offset = 4
        if (extSize in 0..(tagBytes.size - offset)) {
            offset += extSize
        } else {
            validHeader = false
        }
    }
    val (idLen, headerLen) = if (majorVersion == 2) 3 to 6 else 4 to 10
    var done = !validHeader
    var result: String? = null
    while (!done && offset + headerLen <= tagBytes.size) {
        val frameId = String(tagBytes, offset, idLen, Charsets.ISO_8859_1)
        val frameSize = readTagInt(tagBytes, offset + idLen, idLen, synchsafe = isV4)
        offset += headerLen
        if (frameId.startsWith('\u0000') || frameSize !in 1..(tagBytes.size - offset)) {
            done = true
        } else {
            if (frameId in usltFrameIds) {
                result = decodeUsltFrame(tagBytes, offset, frameSize)
                done = result != null
            }
            offset += frameSize
        }
    }
    return result
}

private fun decodeUsltFrame(
    data: ByteArray,
    offset: Int,
    length: Int,
): String? {
    if (length <= 4) return null
    val encoding = data[offset].toInt() and 0xFF
    val step = if (encoding in 1..2) 2 else 1
    var cursor = offset + 4
    val end = offset + length
    var found = false
    while (!found && cursor + step <= end) {
        val isNull = data[cursor] == 0.toByte() && (step == 1 || data[cursor + 1] == 0.toByte())
        if (isNull) {
            cursor += step
            found = true
        } else {
            cursor += step
        }
    }
    val charset = id3Charsets[encoding] ?: Charsets.ISO_8859_1
    return if (found && cursor < end) String(data, cursor, end - cursor, charset).trim().ifEmpty { null } else null
}

internal fun parseFlacStream(input: InputStream): String? = try {
    var isLast = false
    var result: String? = null
    while (!isLast && result == null) {
        val blockHeader = input.readNBytes(4)
        if (blockHeader.size < 4) break
        val firstByte = blockHeader[0].toInt() and 0xFF
        isLast = (firstByte and 0x80) != 0
        val blockType = firstByte and 0x7F
        val blockSize = readTagInt(blockHeader, 1, 3, synchsafe = false)
        if (blockType == 4 && blockSize in 8..MAX_LYRIC_BYTES) {
            result = extractVorbisLyrics(input.readNBytes(blockSize))
        } else if (blockSize > 0) {
            input.skipNBytes(blockSize.toLong())
        }
    }
    result
} catch (_: IOException) {
    null
}

private fun extractVorbisLyrics(block: ByteArray): String? {
    val vendorLen = if (block.size >= 8) ByteBuffer.wrap(block, 0, 4).order(ByteOrder.LITTLE_ENDIAN).int else -1
    if (vendorLen !in 0..(block.size - 8)) return null
    var cursor = 4 + vendorLen
    val count = ByteBuffer.wrap(block, cursor, 4).order(ByteOrder.LITTLE_ENDIAN).int
    cursor += 4
    var result: String? = null
    var index = 0
    var done = false
    while (index < count && !done && cursor + 4 <= block.size) {
        val len = ByteBuffer.wrap(block, cursor, 4).order(ByteOrder.LITTLE_ENDIAN).int
        cursor += 4
        if (len <= 0 || len > block.size - cursor) {
            done = true
        } else {
            val entry = String(block, cursor, len, Charsets.UTF_8)
            val eqIdx = entry.indexOf('=')
            val key = if (eqIdx > 0) entry.take(eqIdx).uppercase() else ""
            if (key in vorbisLyricKeys) {
                result = entry.substring(eqIdx + 1).trim().ifEmpty { null }
                done = result != null
            }
            cursor += len
            index++
        }
    }
    return result
}

private fun readTagInt(
    bytes: ByteArray,
    offset: Int,
    count: Int,
    synchsafe: Boolean,
): Int {
    val shift = if (synchsafe) 7 else 8
    val mask = if (synchsafe) 0x7F else 0xFF
    var value = 0
    for (i in 0 until count) {
        value = (value shl shift) or (bytes[offset + i].toInt() and mask)
    }
    return value
}
