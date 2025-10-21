package com.example.recipefinder.ui.screens.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipefinder.data.model.Category
import com.example.recipefinder.data.model.Meal
import com.example.recipefinder.data.repository.MealRepository
import com.example.recipefinder.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExploreState(
    val allMeals: List<Meal> = emptyList(),
    val filteredMeals: List<Meal> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategory: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ExploreState())
    val state: StateFlow<ExploreState> = _state.asStateFlow()

    init {
        loadExploreData()
    }

    private fun loadExploreData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            repository.getAllMeals().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val meals = result.data ?: emptyList()
                        _state.update {
                            it.copy(
                                allMeals = meals,
                                filteredMeals = meals,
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
                    is Resource.Error -> {
                        _state.update {
                            it.copy(
                                error = result.message,
                                isLoading = false
                            )
                        }
                    }
                    is Resource.Loading -> {}
                }
            }
        }
    }

    fun selectCategory(category: String?) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, selectedCategory = category) }

            if (category == null) {
                _state.update {
                    it.copy(
                        filteredMeals = it.allMeals,
                        isLoading = false
                    )
                }
            } else {
                repository.getMealsByCategory(category).collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            _state.update {
                                it.copy(
                                    filteredMeals = result.data ?: emptyList(),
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
            }
        }
    }
}