package com.example.recipefinder.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recipefinder.ui.screens.detail.MealDetailScreen
import com.example.recipefinder.ui.screens.explore.ExploreScreen
import com.example.recipefinder.ui.screens.home.HomeScreen
import com.example.recipefinder.ui.screens.onboarding.OnboardingScreen
import com.example.recipefinder.utils.Constants
import kotlinx.coroutines.flow.map
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.recipefinder.ui.screens.favorites.FavoriteScreen
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DataStoreEntryPoint {
    fun dataStore(): DataStore<Preferences>
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val dataStore = remember {
        val hiltEntryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            DataStoreEntryPoint::class.java
        )
        hiltEntryPoint.dataStore()
    }

    val onboardingCompleted by dataStore.data
        .map { preferences ->
            preferences[booleanPreferencesKey(Constants.ONBOARDING_COMPLETED_KEY)] ?: false
        }
        .collectAsState(initial = false)

    val startDestination = if (onboardingCompleted) {
        Screen.Home.route
    } else {
        Screen.Onboarding.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onMealClick = { mealId ->
                    navController.navigate(Screen.MealDetail.createRoute(mealId))
                },
                onCategoryClick = { category ->
                    navController.navigate(Screen.MealList.createRoute("category", category))
                },
                onAreaClick = { area ->
                    navController.navigate(Screen.MealList.createRoute("area", area))
                },
                onNavigateToExplore = {
                    navController.navigate(Screen.Explore.route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToFavorite = {
                    navController.navigate(Screen.Favorite.route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(Screen.Explore.route) {
            ExploreScreen(
                onMealClick = { mealId ->
                    navController.navigate(Screen.MealDetail.createRoute(mealId))
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Explore.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToFavorite = {
                    navController.navigate(Screen.Favorite.route) {
                        popUpTo(Screen.Explore.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(Screen.Favorite.route) {
            FavoriteScreen(
                onMealClick = { mealId ->
                    navController.navigate(Screen.MealDetail.createRoute(mealId))
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Favorite.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToExplore = {
                    navController.navigate(Screen.Explore.route) {
                        popUpTo(Screen.Favorite.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(
            route = Screen.MealDetail.route,
            arguments = listOf(navArgument("mealId") { type = NavType.StringType })
        ) {
            MealDetailScreen(
                onBackClick = { navController.navigateUp() }
            )
        }

        composable(
            route = Screen.MealList.route,
            arguments = listOf(
                navArgument("type") { type = NavType.StringType },
                navArgument("value") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: ""
            val value = backStackEntry.arguments?.getString("value") ?: ""

        }
    }
}

