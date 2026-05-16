package com.rizkidamararum0002.pacecounter.model


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "running_goals")
data class RunningGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val namaTarget: String,
    val targetJarak: Double,
    val isCompleted: Boolean = false
)