package com.rizkidamararum0002.pacecounter.database

import androidx.room.*
import com.rizkidamararum0002.pacecounter.model.PaceHistory
import com.rizkidamararum0002.pacecounter.model.RoutePost
import com.rizkidamararum0002.pacecounter.model.RunningGoal
import com.rizkidamararum0002.pacecounter.model.RunningRoute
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

    @Query("SELECT * FROM route_posts WHERE ownerEmail = :ownerEmail ORDER BY id DESC")
    fun getRoutePosts(ownerEmail: String): Flow<List<RoutePost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutePost(post: RoutePost)

    @Update
    suspend fun updateRoutePost(post: RoutePost)

    @Delete
    suspend fun deleteRoutePost(post: RoutePost)

    @Query("SELECT * FROM running_routes ORDER BY id ASC")
    suspend fun getCachedRunningRoutes(): List<RunningRoute>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRunningRoutes(routes: List<RunningRoute>)

    @Query("DELETE FROM running_routes")
    suspend fun clearRunningRoutes()
}
