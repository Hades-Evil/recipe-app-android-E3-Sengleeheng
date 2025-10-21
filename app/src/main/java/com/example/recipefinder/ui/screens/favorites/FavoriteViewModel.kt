package com.example.recipefinder.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipefinder.data.local.MealEntity
import com.example.recipefinder.data.repository.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FavoriteState(
    val favoriteMeals: List<MealEntity> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FavoriteState())
    val state: StateFlow<FavoriteState> = _state.asStateFlow()

    init {
        loadFavorites()
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            repository.getFavoriteMeals().collect { favorites ->
                _state.update {
                    it.copy(favoriteMeals = favorites)
                }
            }
        }
    }

    fun removeFromFavorites(mealId: String) {
        viewModelScope.launch {
            repository.removeFromFavorites(mealId)
        }
    }
}