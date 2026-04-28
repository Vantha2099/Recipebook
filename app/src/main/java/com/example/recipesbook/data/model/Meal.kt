package com.example.recipesbook.data.model

import com.google.gson.annotations.SerializedName

data class Meal(
    val id: String,
    val meal: String,
    val category: String,
    val area: String,
    val instructions: String,
    @SerializedName("meal_thumb")
    val mealThumb: String,
    val ingredients: List<Ingredient>,
    val youtube: String?,
    val source_url: String?,
    val tags: String? = null
)

data class Ingredient(
    val ingredient: String,
    val measure: String
)