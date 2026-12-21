package cn.lux.music.android.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TrackEntity::class,
        PlaylistEntity::class,
        PlaylistTrackCrossRef::class,
        PlayHistoryEntity::class,
        PlaybackSnapshotEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class LuxDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao

    abstract fun trackMetadataDao(): TrackMetadataDao

    abstract fun playbackSnapshotDao(): PlaybackSnapshotDao

    companion object {
        @Volatile
        private var instance: LuxDatabase? = null

        fun getInstance(context: Context): LuxDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                LuxDatabase::class.java,
                "lux_music.db",
            ).build().also { instance = it }
        }
    }
}
