package com.example.recipesbook.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.recipesbook.data.repository.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class OnboardingUiState(
    val isOnboardingCompleted: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = mutableStateOf(OnboardingUiState())
    val uiState: State<OnboardingUiState> = _uiState

    init {
        _uiState.value = _uiState.value.copy(
            isOnboardingCompleted = repository.isOnboardingCompleted()
        )
    }

    fun completeOnboarding() {
        repository.setOnboardingCompleted()
        _uiState.value = _uiState.value.copy(isOnboardingCompleted = true)
    }
}
