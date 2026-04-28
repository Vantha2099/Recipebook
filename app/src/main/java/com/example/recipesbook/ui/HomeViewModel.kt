package com.example.recipesbook.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipesbook.R
import com.example.recipesbook.data.model.Meal
import com.example.recipesbook.data.repository.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryItem(val name: String, val imageUrl: Any?)

data class HomeUiState(
    val meals: List<Meal> = emptyList(),
    val filteredMeals: List<Meal> = emptyList(),
    val randomSuggestions: List<Meal> = emptyList(),
    val favoriteMealIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val selectedArea: String = "All",
    val selectedCategory: String = "All",
    val selectedTag: String = "All"
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = mutableStateOf(HomeUiState())
    val uiState: State<HomeUiState> = _uiState

    val areas = listOf(
        "All", "British", "American", "Jamaican", "Mexican", "Egyptian",
        "Indian", "French", "Italian", "Irish", "Chinese",
        "Canadian", "Filipino", "Portuguese", "Croatian", "Moroccan",
        "Japanese", "Russian", "Dutch", "Polish", "Vietnamese",
        "Greek", "Malaysian", "Spanish"
    )

    val categories = listOf(
        CategoryItem("All", R.drawable.outline_clear_all_24),
        CategoryItem("Seafood", "https://www.themealdb.com/images/media/meals/uvuyxu1503067369.jpg"),
        CategoryItem("Beef", "https://www.themealdb.com/images/media/meals/wsqqsw1515364068.jpg"),
        CategoryItem("Chicken", "https://www.themealdb.com/images/media/meals/qptpvt1487339892.jpg"),
        CategoryItem("Dessert", "https://www.themealdb.com/images/media/meals/xqqqtu1511637379.jpg"),
        CategoryItem("Vegan", "https://www.themealdb.com/images/media/meals/b66myb1683207208.jpg"),
    )

    init {
        refreshFavorites()
        fetchMeals()
    }

    fun refreshFavorites() {
        _uiState.value = _uiState.value.copy(
            favoriteMealIds = repository.getFavoriteMealIds()
        )
    }

    fun fetchMeals() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val fetchedMeals = repository.getMeals(
                    area = _uiState.value.selectedArea,
                    category = _uiState.value.selectedCategory,
                    tag = _uiState.value.selectedTag
                )

                val isInitialLoad = _uiState.value.selectedArea == "All" &&
                        _uiState.value.selectedCategory == "All" &&
                        _uiState.value.selectedTag == "All"

                _uiState.value = _uiState.value.copy(
                    meals = if (isInitialLoad) fetchedMeals else _uiState.value.meals,
                    filteredMeals = fetchedMeals,
                    randomSuggestions = if (isInitialLoad) generateRandomSuggestions(fetchedMeals) else _uiState.value.randomSuggestions
                )
            } catch (e: Exception) {
                // Handle error
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun toggleFavorite(mealId: String) {
        repository.toggleFavorite(mealId)
        refreshFavorites()
    }

    fun selectArea(area: String) {
        _uiState.value = _uiState.value.copy(selectedArea = area)
        fetchMeals()
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        fetchMeals()
    }

    fun refreshRandomSuggestions() {
        _uiState.value = _uiState.value.copy(
            randomSuggestions = generateRandomSuggestions(_uiState.value.meals)
        )
    }

    private fun generateRandomSuggestions(allMeals: List<Meal>): List<Meal> {
        val categoriesToShow = listOf(
            "Dessert", "Beef", "Vegetarian", "Chicken", "Pork",
            "Miscellaneous", "Seafood", "Vegan", "Side", "Lamb", "Breakfast", "Pasta"
        )
        return categoriesToShow.mapNotNull { category ->
            allMeals.filter { it.category == category }.randomOrNull()
        }
    }
}
