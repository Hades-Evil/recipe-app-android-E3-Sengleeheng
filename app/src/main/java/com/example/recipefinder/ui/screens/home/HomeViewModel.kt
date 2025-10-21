package com.example.recipefinder.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipefinder.data.model.Area
import com.example.recipefinder.data.model.Category
import com.example.recipefinder.data.model.Meal
import com.example.recipefinder.data.repository.MealRepository
import com.example.recipefinder.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val meals: List<Meal> = emptyList(),
    val categories: List<Category> = emptyList(),
    val areas: List<Area> = emptyList(),
    val randomMeal: Meal? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            repository.getAllMeals().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val meals = result.data ?: emptyList()
                        _state.update {
                            it.copy(
                                meals = meals.take(10),
                                randomMeal = meals.randomOrNull(),
                                isLoading = false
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

            loadCategories()
            loadAreas()
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _state.update {
                            it.copy(categories = result.data ?: emptyList())
                        }
                    }
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                }
            }
        }
    }

    private fun loadAreas() {
        viewModelScope.launch {
            repository.getAreas().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _state.update {
                            it.copy(areas = result.data ?: emptyList())
                        }
                    }
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                }
            }
        }
    }

    fun refresh() {
        loadHomeData()
    }
}