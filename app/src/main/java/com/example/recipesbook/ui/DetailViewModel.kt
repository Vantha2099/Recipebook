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

data class DetailUiState(
    val meal: Meal? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = mutableStateOf(DetailUiState())
    val uiState: State<DetailUiState> = _uiState

    fun loadMeal(mealId: String?) {
        if (mealId == null) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // Since we don't have a getMealById API yet, we fetch all and filter
                // In a real app, you'd have api.getMealById(mealId)
                val meals = repository.getMeals()
                val meal = meals.find { it.id == mealId }
                val isFavorite = repository.getFavoriteMealIds().contains(mealId)
                
                _uiState.value = _uiState.value.copy(
                    meal = meal,
                    isFavorite = isFavorite,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun toggleFavorite() {
        val mealId = _uiState.value.meal?.id ?: return
        repository.toggleFavorite(mealId)
        _uiState.value = _uiState.value.copy(
            isFavorite = repository.getFavoriteMealIds().contains(mealId)
        )
    }
}
