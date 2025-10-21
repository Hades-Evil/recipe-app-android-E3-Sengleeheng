package com.example.recipefinder.ui.screens

import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.compose.ui.Modifier
import androidx.navigation.compose.composable
import com.example.recipefinder.ui.screens.home.HomeScreen
import com.example.recipefinder.ui.screens.explore.ExploreScreen
import com.example.recipefinder.ui.screens.favorites.FavoriteScreen




@Composable
fun MainScreen(navController: NavHostController? = null) {
    val controller = navController ?: rememberNavController()
    val items = listOf("home", "explore", "favorites")


    Scaffold(bottomBar = {
        NavigationBar {
            val navBackStackEntry = controller.currentBackStackEntryAsState()
            val current = navBackStackEntry.value?.destination?.route
            NavigationBarItem(selected = current == "home", onClick = { controller.navigate("home") }, icon = {}, label = { Text("Home") })
            NavigationBarItem(selected = current == "explore", onClick = { controller.navigate("explore") }, icon = {}, label = { Text("Explore") })
            NavigationBarItem(selected = current == "favorites", onClick = { controller.navigate("favorites") }, icon = {}, label = { Text("Favorites") })
        }
    }) { innerpadding: PaddingValues ->
        NavHost(navController = controller, startDestination = "home", modifier = Modifier.padding(innerpadding)) {
            composable("home") {
                HomeScreen(
                    onMealClick = { id -> controller.navigate("detail/$id") },
                    onAreaClick = { area -> controller.navigate("mealsByArea/$area") },
                    onCategoryClick = { category -> controller.navigate("mealsByCategory/$category") },
                    onNavigateToExplore = { controller.navigate("explore") },
                    onNavigateToFavorite = { controller.navigate("favorites") }
                )
            }
            composable("explore") {
                ExploreScreen(
                    onMealClick = { id -> controller.navigate("detail/$id") },
                    onNavigateToHome = { controller.navigate("home") },
                    onNavigateToFavorite = { controller.navigate("favorites") }
                )
            }

            composable("favorites") {
                FavoriteScreen(
                    onMealClick = { id: String -> controller.navigate("detail/$id") },
                    onNavigateToHome = { controller.navigate("home") },
                    onNavigateToExplore = { controller.navigate("explore") }
                )
            }
        }
    }
}
