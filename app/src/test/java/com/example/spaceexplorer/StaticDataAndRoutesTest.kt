package com.example.spaceexplorer

import com.example.spaceexplorer.ui.Screen
import com.example.spaceexplorer.ui.state_holder.AsteroidData
import com.example.spaceexplorer.ui.state_holder.PlanetData
import org.junit.Assert.*
import org.junit.Test

class StaticDataAndRoutesTest {

    @Test
    fun `PlanetData contains all 8 solar system planets`() {
        assertEquals(8, PlanetData.planets.size)
        assertNotNull(PlanetData.findById("mercury"))
        assertNotNull(PlanetData.findById("earth"))
        assertNotNull(PlanetData.findById("neptune"))
        assertNull(PlanetData.findById("pluto"))
    }

    @Test
    fun `AsteroidData lookup returns expected asteroid`() {
        assertTrue(AsteroidData.sampleAsteroids.isNotEmpty())
        val apophis = AsteroidData.findById("2")
        assertNotNull(apophis)
        assertEquals("99942 Apophis", apophis?.name)
        assertTrue(apophis?.isPotentiallyHazardous == true)
    }

    @Test
    fun `Screen routes build valid parameterised paths`() {
        assertEquals("planet_detail/mars", Screen.PlanetDetail.createRoute("mars"))
        assertEquals("asteroid_detail/99942", Screen.AsteroidDetail.createRoute("99942"))
    }
}
