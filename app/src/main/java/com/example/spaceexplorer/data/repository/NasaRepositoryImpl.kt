package com.example.spaceexplorer.data.repository

import com.example.spaceexplorer.common.Constants
import com.example.spaceexplorer.data.remote.NasaApiService
import com.example.spaceexplorer.data.remote.dto.NeoWsItemDto
import com.example.spaceexplorer.domain.model.Apod
import com.example.spaceexplorer.domain.repository.NasaRepository
import com.example.spaceexplorer.ui.model.Asteroid
import com.example.spaceexplorer.ui.model.SpaceEvent
import com.example.spaceexplorer.ui.model.SpaceEventType
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NasaRepositoryImpl @Inject constructor(
    private val apiService: NasaApiService
) : NasaRepository {

    private val apiKey: String
        get() = Constants.NASA_API_KEY.ifBlank { "DEMO_KEY" }

    override suspend fun getApod(): Apod {
        val dto = try {
            apiService.getApod(apiKey = apiKey)
        } catch (e: retrofit2.HttpException) {
            if (e.code() in listOf(404, 500, 502, 503)) {
                val list = apiService.getRandomApod(apiKey = apiKey, count = 5)
                list.firstOrNull {
                    it.mediaType == "image" && !it.url.isNullOrBlank() && !it.url.contains("nasa-logo")
                } ?: list.firstOrNull() ?: throw e
            } else {
                throw e
            }
        }
        val safeUrl = (dto.url ?: "").replace("http://", "https://")
        return Apod(
            title = dto.title ?: "Image Astronomique du Jour",
            date = dto.date ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
            explanation = dto.explanation ?: "Aucune description disponible pour le moment.",
            url = safeUrl,
            hdUrl = dto.hdurl?.replace("http://", "https://"),
            mediaType = dto.mediaType,
            copyright = dto.copyright
        )
    }

    override suspend fun getAsteroids(startDate: String?, endDate: String?): List<Asteroid> {
        val feedDto = try {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val now = Date()
            val start = startDate ?: dateFormat.format(now)
            val calendar = Calendar.getInstance().apply {
                time = now
                add(Calendar.DAY_OF_YEAR, 7)
            }
            val end = endDate ?: dateFormat.format(calendar.time)
            apiService.getAsteroidsFeed(
                startDate = start,
                endDate = end,
                apiKey = apiKey
            )
        } catch (e: retrofit2.HttpException) {
            // Fallback sans date (utilise la plage par défaut du serveur NASA)
            apiService.getAsteroidsFeed(
                startDate = null,
                endDate = null,
                apiKey = apiKey
            )
        }

        val items = mutableListOf<Asteroid>()
        feedDto.nearEarthObjects?.values?.forEach { list ->
            list.forEach { dto ->
                items.add(mapNeoWsItemToAsteroid(dto))
            }
        }

        // Trier par date d'approche la plus proche
        return items.sortedBy { it.closeApproachDate }
    }

    override suspend fun getAsteroidDetail(asteroidId: String): Asteroid {
        val dto = apiService.getAsteroidDetails(
            asteroidId = asteroidId,
            apiKey = apiKey
        )
        return mapNeoWsItemToAsteroid(dto)
    }

    override suspend fun getSpaceWeatherEvents(): List<SpaceEvent> = coroutineScope {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayCal = Calendar.getInstance()
        val endDate = dateFormat.format(todayCal.time)

        val thirtyCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -30) }
        val thirtyDaysAgo = dateFormat.format(thirtyCal.time)

        val sevenCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }
        val sevenDaysAgo = dateFormat.format(sevenCal.time)

        val flaresDeferred = async {
            try {
                apiService.getSolarFlares(startDate = thirtyDaysAgo, endDate = endDate, apiKey = apiKey)
            } catch (e: retrofit2.HttpException) {
                emptyList()
            }
        }

        val cmesDeferred = async {
            try {
                apiService.getCmes(startDate = thirtyDaysAgo, endDate = endDate, apiKey = apiKey)
            } catch (e: retrofit2.HttpException) {
                try {
                    apiService.getCmes(startDate = sevenDaysAgo, endDate = endDate, apiKey = apiKey)
                } catch (e2: retrofit2.HttpException) {
                    emptyList()
                }
            }
        }

        val stormsDeferred = async {
            try {
                apiService.getGeomagneticStorms(startDate = thirtyDaysAgo, endDate = endDate, apiKey = apiKey)
            } catch (e: retrofit2.HttpException) {
                emptyList()
            }
        }

        val flares = flaresDeferred.await().take(25)
        val cmes = cmesDeferred.await().take(25)
        val storms = stormsDeferred.await().take(25)

        val events = mutableListOf<SpaceEvent>()

        flares.forEach { flare ->
            val dateStr = flare.beginTime?.take(10) ?: flare.peakTime?.take(10) ?: "Date inconnue"
            events.add(
                SpaceEvent(
                    id = flare.flrId ?: UUID.randomUUID().toString(),
                    type = SpaceEventType.SOLAR_FLARE,
                    title = "Solar Flare ${flare.classType ?: ""}".trim(),
                    date = dateStr,
                    intensity = flare.classType ?: "Modérée",
                    description = flare.note?.ifBlank { null }
                        ?: "Éruption solaire détectée dans la région active ${flare.activeRegionNum ?: "inconnue"}."
                )
            )
        }

        cmes.forEach { cme ->
            val dateStr = cme.startTime?.take(10) ?: "Date inconnue"
            val speed = cme.cmeAnalyses?.firstOrNull()?.speed
            val speedStr = if (speed != null) "Vitesse: ${speed.toInt()} km/s" else "Modérée"
            events.add(
                SpaceEvent(
                    id = cme.activityId ?: UUID.randomUUID().toString(),
                    type = SpaceEventType.CME,
                    title = "Coronal Mass Ejection",
                    date = dateStr,
                    intensity = speedStr,
                    description = cme.note?.ifBlank { null }
                        ?: "Éjection de masse coronale observée par les coronographes spatiaux."
                )
            )
        }

        storms.forEach { storm ->
            val dateStr = storm.startTime?.take(10) ?: "Date inconnue"
            val maxKp = storm.allKpIndex?.maxOfOrNull { it.kpIndex ?: 0.0 } ?: 5.0
            val intensityLabel = when {
                maxKp >= 8.0 -> "G4 - Très forte (Kp ${maxKp.toInt()})"
                maxKp >= 7.0 -> "G3 - Forte (Kp ${maxKp.toInt()})"
                maxKp >= 6.0 -> "G2 - Modérée (Kp ${maxKp.toInt()})"
                else -> "G1 - Mineure (Kp ${maxKp.toInt()})"
            }
            events.add(
                SpaceEvent(
                    id = storm.gstId ?: UUID.randomUUID().toString(),
                    type = SpaceEventType.GEOMAGNETIC_STORM,
                    title = "Geomagnetic Storm",
                    date = dateStr,
                    intensity = intensityLabel,
                    description = "Tempête géomagnétique mesurée avec un indice Kp maximal de $maxKp."
                )
            )
        }

        // Tri décroissant par date (les plus récents en premier)
        events.sortedByDescending { it.date }
    }

    private fun mapNeoWsItemToAsteroid(dto: NeoWsItemDto): Asteroid {
        val approach = dto.closeApproachData?.firstOrNull()
        val kmSpeed = approach?.relativeVelocity?.kmPerHour?.toDoubleOrNull() ?: 0.0
        val missKm = approach?.missDistance?.kilometers?.toDoubleOrNull() ?: 0.0
        val minDiameter = dto.estimatedDiameter?.kilometers?.min ?: 0.0
        val maxDiameter = dto.estimatedDiameter?.kilometers?.max ?: 0.0

        return Asteroid(
            id = dto.id ?: UUID.randomUUID().toString(),
            name = dto.name ?: "Astéroïde inconnu",
            closeApproachDate = approach?.closeApproachDate ?: "Date inconnue",
            relativeVelocityKmH = kmSpeed,
            missDistanceKm = missKm,
            estimatedDiameterMinKm = minDiameter,
            estimatedDiameterMaxKm = maxDiameter,
            isPotentiallyHazardous = dto.isPotentiallyHazardousAsteroid ?: false
        )
    }
}
