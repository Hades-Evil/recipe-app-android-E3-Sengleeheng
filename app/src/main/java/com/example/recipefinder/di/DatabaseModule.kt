package com.example.recipefinder.di

import android.content.Context
import androidx.room.Room
import com.example.recipefinder.data.local.FavoriteMealDao
import com.example.recipefinder.data.local.RecipeDatabase
import com.example.recipefinder.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideRecipeDatabase(@ApplicationContext context: Context): RecipeDatabase {
        return Room.databaseBuilder(
            context,
            RecipeDatabase::class.java,
            Constants.DB_NAME
        )
            .fallbackToDestructiveMigration()
            .allowMainThreadQueries()
            .build()
    }

    @Provides
    @Singleton
    fun provideFavoriteMealDao(database: RecipeDatabase): FavoriteMealDao {
        return database.favoriteMealDao()
    }
}