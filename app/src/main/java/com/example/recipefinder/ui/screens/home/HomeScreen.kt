package com.example.recipefinder.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.recipefinder.ui.components.BottomNavigationBar
import com.example.recipefinder.ui.components.LoadingIndicator
import com.example.recipefinder.ui.components.MealCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onMealClick: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onAreaClick: (String) -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToFavorite: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recipe Finder") },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        bottomBar = {
            BottomNavigationBar(
                currentRoute = "home",
                onNavigateToHome = {},
                onNavigateToExplore = onNavigateToExplore,
                onNavigateToFavorite = onNavigateToFavorite
            )
        }
    ) { paddingValues ->
        if (state.isLoading && state.meals.isEmpty()) {
            LoadingIndicator()
        } else if (state.error != null && state.meals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.error ?: "Unknown error",
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                state.randomMeal?.let { meal ->
                    item {
                        RandomMealSection(
                            meal = meal,
                            onClick = { meal.idMeal?.let { onMealClick(it) } }
                        )
                    }
                }

                item {
                    SectionHeader(title = "Popular Meals")
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Update the MealCard usage:
                        items(state.meals) { meal ->
                            MealCard(
                                mealId = meal.safeMealId,        // Use safe accessor
                                mealName = meal.safeMealName,    // Use safe accessor
                                mealThumb = meal.safeMealThumb,  // Use safe accessor
                                category = meal.safeCategory,    // Use safe accessor
                                area = meal.safeArea,            // Use safe accessor
                                onClick = onMealClick
                            )
                        }
                    }
                }

                item {
                    SectionHeader(title = "Categories")
                }

                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.height(400.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // In the categories section:
                        items(state.categories.take(6)) { category ->
                            CategoryCard(
                                name = category.safeCategoryName,  // Use safe accessor
                                imageUrl = category.safeCategoryThumb,  // Use safe accessor
                                onClick = { onCategoryClick(category.safeCategoryName) }
                            )
                        }

                        items(state.areas.take(9)) { area ->
                            AreaCard(
                                name = area.safeAreaName,  // Use safe accessor
                                onClick = { onAreaClick(area.safeAreaName) }
                            )
                        }
                    }
                }

                item {
                    SectionHeader(title = "Cuisines")
                }

                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(200.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.areas.take(9)) { area ->
                            AreaCard(
                                name = area.strArea,
                                onClick = { area.strArea?.let { onAreaClick(it) } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RandomMealSection(
    meal: com.example.recipefinder.data.model.Meal,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box {
            AsyncImage(
                model = meal.strMealThumb ?: "",
                contentDescription = meal.strMeal ?: "Random meal",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Text(
                        text = "Random Suggestion",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = meal.strMeal ?: "Unknown Meal",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun CategoryCard(
    name: String?,  // Accept nullable
    imageUrl: String?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box {
            AsyncImage(
                model = imageUrl ?: "",
                contentDescription = name ?: "Category",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Text(
                    text = name ?: "Unknown Category",  // Handle null
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
fun AreaCard(
    name: String?,  // Accept nullable
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name ?: "Unknown Area",  // Handle null
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
