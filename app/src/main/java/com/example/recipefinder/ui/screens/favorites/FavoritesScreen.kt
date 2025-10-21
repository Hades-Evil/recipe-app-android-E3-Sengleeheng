package com.example.recipefinder.ui.screens.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.recipefinder.ui.components.BottomNavigationBar
import com.example.recipefinder.ui.components.MealCardWide


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    onMealClick: (String) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToExplore: () -> Unit,
    viewModel: FavoriteViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorite Recipes") }
            )
        },
        bottomBar = {
            BottomNavigationBar(
                currentRoute = "favorite",
                onNavigateToHome = onNavigateToHome,
                onNavigateToExplore = onNavigateToExplore,
                onNavigateToFavorite = {}
            )
        }
    ) { paddingValues ->
        if (state.favoriteMeals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No Favorites Yet",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Start adding your favorite recipes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = state.favoriteMeals,
                    key = { it.idMeal }
                ) { meal ->
                    FavoriteMealItem(
                        meal = meal,
                        onMealClick = { onMealClick(meal.idMeal) },
                        onRemoveClick = { viewModel.removeFromFavorites(meal.idMeal) }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoriteMealItem(
    meal: com.example.recipefinder.data.local.MealEntity,
    onMealClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                MealCardWide(
                    mealId = meal.idMeal,
                    mealName = meal.strMeal ?: "Unknown Meal",
                    mealThumb = meal.strMealThumb,
                    category = meal.strCategory,
                    area = meal.strArea,
                    onClick = { onMealClick() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            IconButton(onClick = onRemoveClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove from favorites",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
