package com.example.recipesbook.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipesbook.data.model.Meal
import com.example.recipesbook.data.repository.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExploreUiState(
    val filteredMeals: List<Meal> = emptyList(),
    val favoriteMealIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val selectedArea: String = "All",
    val selectedCategory: String = "All",
    val selectedTag: String = "All",
    val searchQuery: String = ""
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = mutableStateOf(ExploreUiState())
    val uiState: State<ExploreUiState> = _uiState

    val areas = listOf(
        "All", "British", "American", "Jamaican", "Mexican", "Egyptian",
        "Indian", "French", "Italian", "Irish", "Chinese",
        "Canadian", "Filipino", "Portuguese", "Croatian", "Moroccan",
        "Japanese", "Russian", "Dutch", "Polish", "Vietnamese",
        "Greek", "Malaysian", "Spanish"
    )

    val categoryNames = listOf(
        "All", "Beef", "Chicken", "Dessert", "Lamb", "Miscellaneous", "Pasta", "Pork", "Seafood", "Side", "Starter", "Vegan", "Vegetarian", "Breakfast", "Goat"
    )

    val tags = listOf(
        "All", "Curry", "Seafood", "Meat", "Spicy", "Pasta", "Pizza", "Salad", "Desert", "Healthy"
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
                
                val meals = if (_uiState.value.searchQuery.isNotBlank()) {
                    fetchedMeals.filter { it.meal.contains(_uiState.value.searchQuery, ignoreCase = true) }
                } else {
                    fetchedMeals
                }

                _uiState.value = _uiState.value.copy(
                    filteredMeals = meals,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        fetchMeals()
    }

    fun selectArea(area: String) {
        _uiState.value = _uiState.value.copy(selectedArea = area)
        fetchMeals()
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        fetchMeals()
    }

    fun selectTag(tag: String) {
        _uiState.value = _uiState.value.copy(selectedTag = tag)
        fetchMeals()
    }

    fun resetFilters() {
        _uiState.value = _uiState.value.copy(
            selectedArea = "All",
            selectedCategory = "All",
            selectedTag = "All",
            searchQuery = ""
        )
        fetchMeals()
    }

    fun toggleFavorite(mealId: String) {
        repository.toggleFavorite(mealId)
        refreshFavorites()
    }
}
