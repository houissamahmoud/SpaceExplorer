package com.example.spaceexplorer.ui

sealed class Screen(val route: String) {
    data object Home         : Screen("home")
    data object AsteroidList : Screen("asteroid_list")
    data object AsteroidDetail : Screen("asteroid_detail/{asteroidId}") {
        fun createRoute(id: String) = "asteroid_detail/$id"
    }
    data object SpaceWeather : Screen("space_weather")
    data object Planets      : Screen("planets")
    data object PlanetDetail : Screen("planet_detail/{planetId}") {
        fun createRoute(id: String) = "planet_detail/$id"
    }
    data object Favorites    : Screen("favorites")
}
