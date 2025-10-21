package com.example.recipefinder.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Explore : Screen("explore")
    object Favorite : Screen("favorite")
    object MealDetail : Screen("meal_detail/{mealId}") {
        fun createRoute(mealId: String) = "meal_detail/$mealId"
    }
    object MealList : Screen("meal_list/{type}/{value}") {
        fun createRoute(type: String, value: String) = "meal_list/$type/$value"
    }
}