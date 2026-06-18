package com.rizkidamararum0002.pacecounter.database

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rizkidamararum0002.pacecounter.model.PaceHistory
import com.rizkidamararum0002.pacecounter.model.RoutePost
import com.rizkidamararum0002.pacecounter.model.RunningGoal

@Database(
    entities = [PaceHistory::class, RunningGoal::class, RoutePost::class],
    version = 3,
    exportSchema = false
)
abstract class PaceDb : RoomDatabase() {
    abstract val dao: PaceDao

    companion object {
        @Volatile
        private var INSTANCE: PaceDb? = null

        fun getInstance(context: Context): PaceDb {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PaceDb::class.java,
                    "pace_counter_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addMigrations(MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS route_posts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        ownerEmail TEXT NOT NULL,
                        note TEXT NOT NULL,
                        distanceKm REAL NOT NULL DEFAULT 0.0,
                        startPoint TEXT NOT NULL DEFAULT '',
                        city TEXT NOT NULL DEFAULT '',
                        imageUri TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE route_posts ADD COLUMN distanceKm REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE route_posts ADD COLUMN startPoint TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE route_posts ADD COLUMN city TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}
