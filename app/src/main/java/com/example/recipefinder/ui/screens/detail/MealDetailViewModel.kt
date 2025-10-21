package com.example.recipefinder.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipefinder.data.model.Meal
import com.example.recipefinder.data.repository.MealRepository
import com.example.recipefinder.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MealDetailState(
    val meal: Meal? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MealDetailViewModel @Inject constructor(
    private val repository: MealRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val mealId: String = savedStateHandle.get<String>("mealId") ?: ""

    private val _state = MutableStateFlow(MealDetailState())
    val state: StateFlow<MealDetailState> = _state.asStateFlow()

    init {
        loadMealDetail()
        checkIfFavorite()
    }

    private fun loadMealDetail() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            repository.getAllMeals().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val meal = result.data?.find { it.idMeal == mealId }
                        _state.update {
                            it.copy(
                                meal = meal,
                                isLoading = false,
                                error = if (meal == null) "Meal not found" else null
                            )
                        }
                    }
                    is Resource.Error -> {
                        _state.update {
                            it.copy(
                                error = result.message,
                                isLoading = false
                            )
                        }
                    }
                    is Resource.Loading -> {
                        _state.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }

    private fun checkIfFavorite() {
        viewModelScope.launch {
            val isFavorite = repository.isFavorite(mealId)
            _state.update { it.copy(isFavorite = isFavorite) }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val meal = _state.value.meal ?: return@launch

            if (_state.value.isFavorite) {
                meal.idMeal?.let { repository.removeFromFavorites(it) }
                _state.update { it.copy(isFavorite = false) }
            } else {
                repository.addToFavorites(meal)
                _state.update { it.copy(isFavorite = true) }
            }
        }
    }
}