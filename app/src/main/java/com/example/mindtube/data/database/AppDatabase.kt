package com.example.mindtube.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [UserEntity::class, VideoItemEntity::class, SavedVideoEntity::class, WatchHistoryEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun videoItemDao(): VideoItemDao
    abstract fun savedVideoDao(): SavedVideoDao
    abstract fun watchHistoryDao(): WatchHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS watch_history (
                        id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                        userId INTEGER NOT NULL,
                        videoId TEXT NOT NULL,
                        watchedAt INTEGER NOT NULL,
                        FOREIGN KEY(userId) REFERENCES users(id) ON DELETE CASCADE,
                        FOREIGN KEY(videoId) REFERENCES video_items(videoId) ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_watch_history_userId ON watch_history(userId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_watch_history_videoId ON watch_history(videoId)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Create new table without watchedAt column
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS watch_history_new (
                        id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                        userId INTEGER NOT NULL,
                        videoId TEXT NOT NULL,
                        FOREIGN KEY(userId) REFERENCES users(id) ON DELETE CASCADE,
                        FOREIGN KEY(videoId) REFERENCES video_items(videoId) ON DELETE CASCADE
                    )
                """.trimIndent())
                
                // Copy data from old table to new table
                database.execSQL("""
                    INSERT INTO watch_history_new (id, userId, videoId)
                    SELECT id, userId, videoId FROM watch_history
                """.trimIndent())
                
                // Drop old table
                database.execSQL("DROP TABLE watch_history")
                
                // Rename new table to original name
                database.execSQL("ALTER TABLE watch_history_new RENAME TO watch_history")
                
                // Recreate indices
                database.execSQL("CREATE INDEX IF NOT EXISTS index_watch_history_userId ON watch_history(userId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_watch_history_videoId ON watch_history(videoId)")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mindtube_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
