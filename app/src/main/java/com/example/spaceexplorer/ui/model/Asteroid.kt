package com.example.spaceexplorer.ui.model

data class Asteroid(
    val id: String,
    val name: String,
    val closeApproachDate: String,
    val relativeVelocityKmH: Double,
    val missDistanceKm: Double,
    val estimatedDiameterMinKm: Double,
    val estimatedDiameterMaxKm: Double,
    val isPotentiallyHazardous: Boolean
)
