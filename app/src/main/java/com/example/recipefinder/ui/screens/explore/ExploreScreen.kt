package com.example.recipefinder.ui.screens.explore

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.recipefinder.ui.components.BottomNavigationBar
import com.example.recipefinder.ui.components.CategoryChip
import com.example.recipefinder.ui.components.LoadingIndicator
import com.example.recipefinder.ui.components.MealCardWide

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    onMealClick: (String) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToFavorite: () -> Unit,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explore Recipes") }
            )
        },
        bottomBar = {
            BottomNavigationBar(
                currentRoute = "explore",
                onNavigateToHome = onNavigateToHome,
                onNavigateToExplore = {},
                onNavigateToFavorite = onNavigateToFavorite
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoryChip(
                        label = "All",
                        selected = state.selectedCategory == null,
                        onClick = { viewModel.selectCategory(null) }
                    )
                }

                items(state.categories) { category ->
                    CategoryChip(
                        label = category.safeCategoryName,  // Use safe accessor
                        selected = state.selectedCategory == category.safeCategoryName,
                        onClick = { viewModel.selectCategory(category.safeCategoryName) }
                    )
                }
            }

            if (state.isLoading) {
                LoadingIndicator()
            } else if (state.error != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.error ?: "Unknown error",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.filteredMeals) { meal ->
                        MealCardWide(
                            mealId = meal.idMeal ?: "",
                            mealName = meal.strMeal ?:"",
                            mealThumb = meal.strMealThumb,
                            category = meal.strCategory,
                            area = meal.strArea,
                            onClick = onMealClick
                        )
                    }
                }
            }
        }
    }
}