package com.vois.cookbook.Feature.Home.ViewModel

import com.vois.cookbook.domain.model.Recipe

/**
 * Sealed interface representing the different states of the Home screen.
 * This pattern allows the UI to react predictably to data changes and errors.
 */
sealed interface HomeUiState {
    object Loading : HomeUiState
    data class Success(val recipes: List<Recipe>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}
