package com.example.terpmap.model

import java.time.LocalDate

data class Coordinates(val latitude: Double, val longitude: Double)

enum class PostCategory(val label: String) {
    TRAFFIC("Traffic"),
    HAZARD("Hazard"),
    CLOSURE("Closure"),
    ACTIVITY("Activity"),
}

enum class PostPriority { LOW, NORMAL, HIGH }

enum class MapStyle { STANDARD, SATELLITE }

data class PostDraft(
    val title: String,
    val body: String,
    val category: PostCategory,
    val coordinates: Coordinates,
    val eventDate: LocalDate,
    val priority: PostPriority,
)

data class Post(val id: String, val content: PostDraft)
