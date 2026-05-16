package com.rizkidamararum0002.pacecounter.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pace_history")
data class PaceHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jarak: Double,
    val menit: Int,
    val detik: Int,
    val pace: String,
    val mode: String,
    val tanggal: String,
    val isDeleted: Boolean = false
)