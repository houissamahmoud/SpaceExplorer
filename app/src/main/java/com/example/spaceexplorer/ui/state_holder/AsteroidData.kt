package com.example.spaceexplorer.ui.state_holder

import com.example.spaceexplorer.ui.model.Asteroid

object AsteroidData {

    val sampleAsteroids = listOf(
        Asteroid(
            id = "1",
            name = "2023 BU",
            closeApproachDate = "2026-11-15",
            relativeVelocityKmH = 42_300.0,
            missDistanceKm = 3_589_000.0,
            estimatedDiameterMinKm = 0.004,
            estimatedDiameterMaxKm = 0.009,
            isPotentiallyHazardous = false
        ),
        Asteroid(
            id = "2",
            name = "99942 Apophis",
            closeApproachDate = "2029-04-13",
            relativeVelocityKmH = 112_800.0,
            missDistanceKm = 38_013.0,
            estimatedDiameterMinKm = 0.31,
            estimatedDiameterMaxKm = 0.44,
            isPotentiallyHazardous = true
        ),
        Asteroid(
            id = "3",
            name = "1994 PC1",
            closeApproachDate = "2026-01-18",
            relativeVelocityKmH = 70_200.0,
            missDistanceKm = 1_993_000.0,
            estimatedDiameterMinKm = 0.95,
            estimatedDiameterMaxKm = 1.10,
            isPotentiallyHazardous = true
        ),
        Asteroid(
            id = "4",
            name = "2015 TB145",
            closeApproachDate = "2026-10-31",
            relativeVelocityKmH = 126_000.0,
            missDistanceKm = 486_000.0,
            estimatedDiameterMinKm = 0.37,
            estimatedDiameterMaxKm = 0.82,
            isPotentiallyHazardous = true
        ),
        Asteroid(
            id = "5",
            name = "2021 AF8",
            closeApproachDate = "2026-05-04",
            relativeVelocityKmH = 54_400.0,
            missDistanceKm = 7_780_000.0,
            estimatedDiameterMinKm = 0.08,
            estimatedDiameterMaxKm = 0.18,
            isPotentiallyHazardous = false
        ),
        Asteroid(
            id = "6",
            name = "2023 DW",
            closeApproachDate = "2026-02-22",
            relativeVelocityKmH = 23_760.0,
            missDistanceKm = 15_200_000.0,
            estimatedDiameterMinKm = 0.04,
            estimatedDiameterMaxKm = 0.09,
            isPotentiallyHazardous = false
        )
    )

    fun findById(id: String) = sampleAsteroids.find { it.id == id }
}
