package com.example.spaceexplorer.ui.model

data class Planet(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val diameterKm: Double,
    val distanceFromSunMillionKm: Double,
    val rotationPeriodDays: Double,
    val revolutionPeriodDays: Double,
    val moons: Int,
    val funFact: String
)
