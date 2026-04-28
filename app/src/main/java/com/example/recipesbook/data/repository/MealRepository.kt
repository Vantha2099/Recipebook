package com.example.recipesbook.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.recipesbook.data.model.Meal
import com.example.recipesbook.data.remote.MealApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealRepository @Inject constructor(
    private val api: MealApi,
    private val sharedPreferences: SharedPreferences
) {
    suspend fun getMeals(
        area: String? = null,
        category: String? = null,
        tag: String? = null
    ): List<Meal> {
        return api.getMeals(
            area = if (area == "All") null else area,
            category = if (category == "All") null else category,
            tag = if (tag == "All") null else tag
        )
    }

    fun getFavoriteMealIds(): Set<String> {
        return sharedPreferences.getStringSet("favorite_ids", emptySet()) ?: emptySet()
    }

    fun toggleFavorite(mealId: String) {
        val currentFavorites = getFavoriteMealIds().toMutableSet()
        if (currentFavorites.contains(mealId)) {
            currentFavorites.remove(mealId)
        } else {
            currentFavorites.add(mealId)
        }
        sharedPreferences.edit { putStringSet("favorite_ids", currentFavorites) }
    }

    fun isOnboardingCompleted(): Boolean {
        return sharedPreferences.getBoolean("onboarding_completed", false)
    }

    fun setOnboardingCompleted() {
        sharedPreferences.edit { putBoolean("onboarding_completed", true) }
    }
}
