package com.rizkidamararum0002.pacecounter.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.rizkidamararum0002.pacecounter.model.PaceHistory
import com.rizkidamararum0002.pacecounter.model.RunningGoal

@Database(
    entities = [PaceHistory::class, RunningGoal::class],
    version = 1,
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
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}