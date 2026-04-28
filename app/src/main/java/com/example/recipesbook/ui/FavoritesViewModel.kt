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

data class FavoritesUiState(
    val favoriteMeals: List<Meal> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = mutableStateOf(FavoritesUiState())
    val uiState: State<FavoritesUiState> = _uiState

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val favoriteIds = repository.getFavoriteMealIds()
                if (favoriteIds.isEmpty()) {
                    _uiState.value = _uiState.value.copy(favoriteMeals = emptyList(), isLoading = false)
                    return@launch
                }

                // Fetching all meals to filter favorites on the client side for now.
                // In a production app with many meals, we'd use a specific API query like ?id=1&id=2
                val allMeals = repository.getMeals()
                val favorites = allMeals.filter { it.id in favoriteIds }

                _uiState.value = _uiState.value.copy(
                    favoriteMeals = favorites,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun toggleFavorite(mealId: String) {
        repository.toggleFavorite(mealId)
        loadFavorites()
    }
}
