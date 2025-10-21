package com.example.recipefinder.data.remote

import com.example.recipefinder.data.model.MealResponse
import com.example.recipefinder.data.model.CategoryResponse
import com.example.recipefinder.data.model.AreaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface MealApiService {
    @GET("search.php")
    suspend fun getAllMeals(@Query("s") s: String = ""): Response<MealResponse>

    @GET("filter.php")
    suspend fun getMealsByCategory(@Query("c") category: String): Response<MealResponse>

    @GET("filter.php")
    suspend fun getMealsByArea(@Query("a") area: String): Response<MealResponse>

    @GET("categories.php")
    suspend fun getCategories(): Response<CategoryResponse>

    @GET("list.php?a=list")
    suspend fun getAreas(): Response<AreaResponse>

}
