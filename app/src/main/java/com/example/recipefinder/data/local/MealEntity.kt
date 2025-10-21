package com.example.recipefinder.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_meals")
data class MealEntity(
    @PrimaryKey
    val idMeal: String,
    val strMeal: String,
    val strCategory: String?,
    val strArea: String?,
    val strMealThumb: String?,
    val strInstructions: String?,
    val timestamp: Long = System.currentTimeMillis()
)