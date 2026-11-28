package com.example.spaceexplorer.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.spaceexplorer.ui.theme.SpaceExplorerTheme
import com.example.spaceexplorer.ui.ui_elements.SpaceBottomNavBar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SpaceExplorerTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Show bottom bar only on top-level screens
                val showBottomBar = currentRoute in listOf(
                    Screen.Home.route,
                    Screen.AsteroidList.route,
                    Screen.SpaceWeather.route,
                    Screen.Planets.route
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                SpaceBottomNavBar(navController = navController)
                            }
                        }
                    ) { _ ->
                        // innerPadding is intentionally ignored; each screen manages its own
                        // bottom spacing with an 80.dp Spacer to avoid being clipped by the nav bar.
                        SpaceNavGraph(navController = navController)
                    }
                }
            }
        }
    }
}
