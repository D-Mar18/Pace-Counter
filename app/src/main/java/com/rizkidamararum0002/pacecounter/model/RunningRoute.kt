package com.rizkidamararum0002.pacecounter.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "running_routes")
data class RunningRoute(
    @PrimaryKey
    val id: Long,
    val routeName: String,
    val distanceKm: Double,
    val city: String,
    val startPoint: String,
    val imageUrl: String
)
