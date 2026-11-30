package com.example.spaceexplorer

import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.data.remote.NasaApiService
import com.example.spaceexplorer.data.remote.dto.*
import com.example.spaceexplorer.data.repository.NasaRepositoryImpl
import com.example.spaceexplorer.domain.use_cases.GetApodUseCase
import com.example.spaceexplorer.domain.use_cases.GetAsteroidDetailUseCase
import com.example.spaceexplorer.domain.use_cases.GetAsteroidsUseCase
import com.example.spaceexplorer.domain.use_cases.GetSpaceWeatherUseCase
import com.example.spaceexplorer.ui.model.SpaceEventType
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class NasaRepositoryAndUseCasesTest {

    private fun httpException(code: Int): HttpException {
        val body = """{"error":"err"}""".toResponseBody("application/json".toMediaType())
        return HttpException(Response.error<Any>(code, body))
    }

    private open class FakeNasaApiService : NasaApiService {
        var apodHandler: suspend () -> ApodDto = {
            ApodDto(
                date = "2026-04-01",
                explanation = "Nebula explanation",
                hdurl = "http://apod.nasa.gov/hd.jpg",
                mediaType = "image",
                serviceVersion = "v1",
                title = "Eagle Nebula",
                url = "http://apod.nasa.gov/img.jpg",
                copyright = "NASA"
            )
        }
        var randomApodHandler: suspend (Int) -> List<ApodDto> = { emptyList() }
        var feedHandler: suspend (String?, String?) -> NeoWsFeedDto = { _, _ ->
            NeoWsFeedDto(
                elementCount = 2,
                nearEarthObjects = mapOf(
                    "2026-11-30" to listOf(
                        NeoWsItemDto(
                            id = "100",
                            name = "(2026 AB)",
                            estimatedDiameter = EstimatedDiameterDto(DiameterMinMaxDto(0.1, 0.2)),
                            isPotentiallyHazardousAsteroid = true,
                            closeApproachData = listOf(
                                CloseApproachDataDto(
                                    closeApproachDate = "2026-11-30",
                                    relativeVelocity = RelativeVelocityDto("50000.0", "13.8"),
                                    missDistance = MissDistanceDto("1200000.0", "3.1")
                                )
                            )
                        )
                    ),
                    "2026-11-29" to listOf(
                        NeoWsItemDto(
                            id = "101",
                            name = "(2026 AA)",
                            estimatedDiameter = EstimatedDiameterDto(DiameterMinMaxDto(0.05, 0.08)),
                            isPotentiallyHazardousAsteroid = false,
                            closeApproachData = listOf(
                                CloseApproachDataDto(
                                    closeApproachDate = "2026-11-29",
                                    relativeVelocity = RelativeVelocityDto("30000.0", "8.3"),
                                    missDistance = MissDistanceDto("4500000.0", "11.7")
                                )
                            )
                        )
                    )
                )
            )
        }
        var detailHandler: suspend (String) -> NeoWsItemDto = { id ->
            NeoWsItemDto(id = id, name = "Detail $id", isPotentiallyHazardousAsteroid = false)
        }
        var flaresHandler: suspend () -> List<SolarFlareDto> = { emptyList() }
        var cmesHandler: suspend () -> List<CmeDto> = { emptyList() }
        var stormsHandler: suspend () -> List<GeomagneticStormDto> = { emptyList() }

        override suspend fun getApod(apiKey: String) = apodHandler()
        override suspend fun getRandomApod(apiKey: String, count: Int) = randomApodHandler(count)
        override suspend fun getAsteroidsFeed(startDate: String?, endDate: String?, apiKey: String) =
            feedHandler(startDate, endDate)
        override suspend fun getAsteroidDetails(asteroidId: String, apiKey: String) =
            detailHandler(asteroidId)
        override suspend fun getSolarFlares(startDate: String?, endDate: String?, apiKey: String) =
            flaresHandler()
        override suspend fun getCmes(startDate: String?, endDate: String?, apiKey: String) =
            cmesHandler()
        override suspend fun getGeomagneticStorms(startDate: String?, endDate: String?, apiKey: String) =
            stormsHandler()
    }

    @Test
    fun `getApod emits Loading then Success and upgrades http url to https`() = runBlocking {
        val repo = NasaRepositoryImpl(FakeNasaApiService())
        val useCase = GetApodUseCase(repo)

        val emissions = useCase().toList()
        assertEquals(2, emissions.size)
        assertTrue(emissions[0] is Resource.Loading)
        assertTrue(emissions[1] is Resource.Success)
        val apod = emissions[1].data!!
        assertEquals("Eagle Nebula", apod.title)
        assertEquals("https://apod.nasa.gov/img.jpg", apod.url)
        assertEquals("https://apod.nasa.gov/hd.jpg", apod.hdUrl)
    }

    @Test
    fun `getApod falls back to random APOD when primary endpoint returns 500`() = runBlocking {
        val api = FakeNasaApiService().apply {
            apodHandler = { throw httpException(500) }
            randomApodHandler = {
                listOf(
                    ApodDto(title = "Logo", mediaType = "image", url = "https://science.nasa.gov/nasa-logo@2x.png"),
                    ApodDto(title = "Carina Nebula", date = "2023-07-12", explanation = "Stars", mediaType = "image", url = "https://apod.nasa.gov/carina.jpg")
                )
            }
        }
        val useCase = GetApodUseCase(NasaRepositoryImpl(api))

        val emissions = useCase().toList()
        assertTrue(emissions[1] is Resource.Success)
        assertEquals("Carina Nebula", emissions[1].data?.title)
    }

    @Test
    fun `getApod emits clear Error message on HTTP 429`() = runBlocking {
        val api = FakeNasaApiService().apply {
            apodHandler = { throw httpException(429) }
        }
        val useCase = GetApodUseCase(NasaRepositoryImpl(api))

        val emissions = useCase().toList()
        assertTrue(emissions[0] is Resource.Loading)
        assertTrue(emissions[1] is Resource.Error)
        assertTrue(emissions[1].message!!.contains("429"))
    }

    @Test
    fun `getAsteroids maps and sorts asteroids by closeApproachDate`() = runBlocking {
        val useCase = GetAsteroidsUseCase(NasaRepositoryImpl(FakeNasaApiService()))
        val emissions = useCase().toList()

        assertTrue(emissions[0] is Resource.Loading)
        assertTrue(emissions[1] is Resource.Success)
        val list = emissions[1].data!!
        assertEquals(2, list.size)
        assertEquals("2026-11-29", list[0].closeApproachDate)
        assertEquals("2026-11-30", list[1].closeApproachDate)
        assertTrue(list[1].isPotentiallyHazardous)
        assertEquals(50000.0, list[1].relativeVelocityKmH, 0.01)
    }

    @Test
    fun `getAsteroidDetail emits Error on IOException`() = runBlocking {
        val api = FakeNasaApiService().apply {
            detailHandler = { throw IOException("No network") }
        }
        val useCase = GetAsteroidDetailUseCase(NasaRepositoryImpl(api))
        val emissions = useCase("99942").toList()

        assertTrue(emissions[0] is Resource.Loading)
        assertTrue(emissions[1] is Resource.Error)
        assertTrue(emissions[1].message!!.contains("connexion internet"))
    }

    @Test
    fun `getSpaceWeather tolerates FLR 404 while returning GST and CME events`() = runBlocking {
        val api = FakeNasaApiService().apply {
            flaresHandler = { throw httpException(404) }
            cmesHandler = {
                listOf(
                    CmeDto(
                        activityId = "cme-1",
                        startTime = "2026-11-20T10:00Z",
                        note = "Fast CME",
                        cmeAnalyses = listOf(CmeAnalysisDto(speed = 920.0))
                    )
                )
            }
            stormsHandler = {
                listOf(
                    GeomagneticStormDto(
                        gstId = "gst-1",
                        startTime = "2026-11-22T01:00Z",
                        allKpIndex = listOf(KpIndexDto(kpIndex = 7.0))
                    )
                )
            }
        }
        val useCase = GetSpaceWeatherUseCase(NasaRepositoryImpl(api))
        val emissions = useCase().toList()

        assertTrue(emissions[1] is Resource.Success)
        val events = emissions[1].data!!
        assertEquals(2, events.size)
        assertEquals(SpaceEventType.GEOMAGNETIC_STORM, events[0].type)
        assertEquals("2026-11-22", events[0].date)
        assertEquals(SpaceEventType.CME, events[1].type)
        assertEquals("Vitesse: 920 km/s", events[1].intensity)
    }

    @Test
    fun `getSpaceWeather emits Error when offline (IOException)`() = runBlocking {
        val api = FakeNasaApiService().apply {
            flaresHandler = { throw IOException("Offline") }
            cmesHandler = { throw IOException("Offline") }
            stormsHandler = { throw IOException("Offline") }
        }
        val useCase = GetSpaceWeatherUseCase(NasaRepositoryImpl(api))
        val emissions = useCase().toList()

        assertTrue(emissions[0] is Resource.Loading)
        assertTrue(emissions[1] is Resource.Error)
    }
}
