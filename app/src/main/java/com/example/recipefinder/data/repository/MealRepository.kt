package com.example.recipefinder.data.repository

import com.example.recipefinder.data.local.FavoriteMealDao
import com.example.recipefinder.data.local.MealEntity
import com.example.recipefinder.data.model.Area
import com.example.recipefinder.data.model.Category
import com.example.recipefinder.data.model.Meal
import com.example.recipefinder.data.remote.MealApiService
import com.example.recipefinder.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealRepository @Inject constructor(
    private val apiService: MealApiService,
    private val favoriteMealDao: FavoriteMealDao
) {
    fun getAllMeals(): Flow<Resource<List<Meal>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getAllMeals()
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!.meals))
            } else {
                emit(Resource.Error("Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "An error occurred"))
        }
    }.flowOn(Dispatchers.IO)

    fun getMealsByCategory(category: String): Flow<Resource<List<Meal>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getMealsByCategory(category)
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!.meals))
            } else {
                emit(Resource.Error("Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "An error occurred"))
        }
    }.flowOn(Dispatchers.IO)

    fun getMealsByArea(area: String): Flow<Resource<List<Meal>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getMealsByArea(area)
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!.meals))
            } else {
                emit(Resource.Error("Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "An error occurred"))
        }
    }.flowOn(Dispatchers.IO)

    fun getCategories(): Flow<Resource<List<Category>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getCategories()
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!.categories))
            } else {
                emit(Resource.Error("Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "An error occurred"))
        }
    }.flowOn(Dispatchers.IO)

    fun getAreas(): Flow<Resource<List<Area>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getAreas()
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!.meals))
            } else {
                emit(Resource.Error("Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "An error occurred"))
        }
    }.flowOn(Dispatchers.IO)

    fun getFavoriteMeals(): Flow<List<MealEntity>> {
        return favoriteMealDao.getAllFavorites()
    }

    suspend fun addToFavorites(meal: Meal) {
        val favoriteEntity = MealEntity(
            idMeal = meal.idMeal ?: "",
            strMeal = meal.strMeal ?: "",
            strCategory = meal.strCategory,
            strArea = meal.strArea,
            strMealThumb = meal.strMealThumb,
            strInstructions = meal.strInstructions
        )
        favoriteMealDao.insertFavorite(favoriteEntity)
    }

    suspend fun removeFromFavorites(mealId: String) {
        favoriteMealDao.deleteFavoriteById(mealId)
    }

    suspend fun isFavorite(mealId: String): Boolean {
        return favoriteMealDao.isFavorite(mealId)
    }
}
