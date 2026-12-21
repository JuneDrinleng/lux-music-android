package cn.lux.music.android.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class LyricLine(
    val timeMs: Long,
    val text: String,
    val translation: String? = null,
    val roma: String? = null,
)

@Immutable
data class LyricDocument(
    val lines: List<LyricLine>,
    val offsetMs: Long = 0L,
    val hasTranslation: Boolean = lines.any { !it.translation.isNullOrBlank() },
    val hasRoma: Boolean = lines.any { !it.roma.isNullOrBlank() },
)
