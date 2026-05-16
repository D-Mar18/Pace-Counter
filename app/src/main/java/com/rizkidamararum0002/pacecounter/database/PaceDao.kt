package com.rizkidamararum0002.pacecounter.database

import androidx.room.*
import com.rizkidamararum0002.pacecounter.model.PaceHistory
import com.rizkidamararum0002.pacecounter.model.RunningGoal
import kotlinx.coroutines.flow.Flow

@Dao
interface PaceDao {

    @Query("SELECT * FROM pace_history WHERE isDeleted = 0 ORDER BY id DESC")
    fun getAllActiveHistory(): Flow<List<PaceHistory>>

    @Query("SELECT * FROM pace_history WHERE isDeleted = 1 ORDER BY id DESC")
    fun getRecycleBinHistory(): Flow<List<PaceHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: PaceHistory)

    @Update
    suspend fun updateHistory(history: PaceHistory)

    @Delete
    suspend fun deleteHistoryPermanen(history: PaceHistory)

    @Query("SELECT * FROM running_goals ORDER BY id DESC")
    fun getAllGoals(): Flow<List<RunningGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: RunningGoal)

    @Update
    suspend fun updateGoal(goal: RunningGoal)
}