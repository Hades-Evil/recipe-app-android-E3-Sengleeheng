package com.example.recipefinder.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMealDao {
    @Query("SELECT * FROM favorite_meals ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<MealEntity>>

    @Query("SELECT * FROM favorite_meals WHERE idMeal = :mealId")
    suspend fun getFavoriteById(mealId: String): MealEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(meal: MealEntity)

    @Delete
    suspend fun deleteFavorite(meal: MealEntity)

    @Query("DELETE FROM favorite_meals WHERE idMeal = :mealId")
    suspend fun deleteFavoriteById(mealId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_meals WHERE idMeal = :mealId)")
    suspend fun isFavorite(mealId: String): Boolean
}
