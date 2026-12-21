package cn.lux.music.android.domain.model

import androidx.compose.runtime.Immutable

enum class TrackSource(val shortLabel: String) {
    LOCAL(""),
    TX("TX"),
    WY("WY"),
    KG("KG"),
    KW("KW"),
    MG("MG"),
    CUSTOM("CUSTOM"),
}

@Immutable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val source: TrackSource = TrackSource.LOCAL,
    val mediaUri: String? = null,
    val coverUri: String? = null,
    val filePath: String? = null,
    val sizeBytes: Long = 0L,
    val dateAddedSec: Long = 0L,
    val lyricUri: String? = null,
)
