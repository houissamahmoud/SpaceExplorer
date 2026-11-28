package com.example.spaceexplorer.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.spaceexplorer.ui.screens.*

@Composable
fun SpaceNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToAsteroids = { navController.navigate(Screen.AsteroidList.route) },
                onNavigateToWeather   = { navController.navigate(Screen.SpaceWeather.route) },
                onNavigateToPlanets   = { navController.navigate(Screen.Planets.route) }
            )
        }

        composable(Screen.AsteroidList.route) {
            AsteroidListScreen(
                onAsteroidClick = { id ->
                    navController.navigate(Screen.AsteroidDetail.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.AsteroidDetail.route,
            arguments = listOf(navArgument("asteroidId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("asteroidId") ?: return@composable
            AsteroidDetailScreen(
                asteroidId = id,
                onBack     = { navController.popBackStack() }
            )
        }

        composable(Screen.SpaceWeather.route) {
            SpaceWeatherScreen()
        }

        composable(Screen.Planets.route) {
            PlanetsScreen(
                onPlanetClick = { id ->
                    navController.navigate(Screen.PlanetDetail.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.PlanetDetail.route,
            arguments = listOf(navArgument("planetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("planetId") ?: return@composable
            PlanetDetailScreen(
                planetId = id,
                onBack   = { navController.popBackStack() }
            )
        }
    }
}
