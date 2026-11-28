package com.example.spaceexplorer.domain.repository

import com.example.spaceexplorer.domain.model.Apod
import com.example.spaceexplorer.ui.model.Asteroid
import com.example.spaceexplorer.ui.model.SpaceEvent

interface NasaRepository {
    suspend fun getApod(): Apod
    suspend fun getAsteroids(startDate: String? = null, endDate: String? = null): List<Asteroid>
    suspend fun getAsteroidDetail(asteroidId: String): Asteroid
    suspend fun getSpaceWeatherEvents(): List<SpaceEvent>
}
