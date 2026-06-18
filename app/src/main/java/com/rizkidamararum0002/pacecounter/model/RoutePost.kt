package com.rizkidamararum0002.pacecounter.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "route_posts")
data class RoutePost(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ownerEmail: String,
    val note: String,
    val distanceKm: Double = 0.0,
    val startPoint: String = "",
    val city: String = "",
    val imageUri: String,
    val createdAt: Long = System.currentTimeMillis()
)
