package com.example.recipesbook.data.remote

import com.example.recipesbook.data.model.Meal
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface MealApi {
    @GET("meals")
    suspend fun getMeals(
        @Header("X-DB-NAME") dbName: String = "91153358-dc97-4282-a7a5-fd59028e98be",
        @Query("area") area: String? = null,
        @Query("category") category: String? = null,
        @Query("tags_like") tag: String? = null
    ): List<Meal>

    companion object {
        const val BASE_URL = "https://meal-db-sandy.vercel.app/"
    }
}
