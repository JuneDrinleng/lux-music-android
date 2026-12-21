package cn.lux.music.android.domain.model

import androidx.compose.runtime.Immutable

object SystemPlaylistId {
    const val LOVE = "love"
    const val DEFAULT = "default"
    const val TEMP = "temp"
}

enum class PlaylistOrigin {
    SYSTEM,
    USER_LOCAL,
    ONLINE_IMPORTED,
    LX_SYNCED,
}

@Immutable
data class Playlist(
    val id: String,
    val name: String,
    val origin: PlaylistOrigin,
    val trackCount: Int,
    val coverUri: String?,
    val sortOrder: Int,
    val updatedAtMs: Long,
    val profileId: String = "local",
)
