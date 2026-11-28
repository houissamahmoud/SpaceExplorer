package com.example.spaceexplorer.ui

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object AsteroidList : Screen("asteroid_list")
    data object AsteroidDetail : Screen("asteroid_detail")
    data object SpaceWeather : Screen("space_weather")
    data object Planets : Screen("planets")
}
