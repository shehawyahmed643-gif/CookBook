package com.vois.cookbook.Feature.favorites.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vois.cookbook.Feature.favorites.data.repository.FavoritesRepository

/**
 * ViewModelProvider.Factory for manual Dependency Injection.
 * Creates FavoritesViewModel with the required repository.
 */
class ViewModelFactory(private val repository: FavoritesRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FavoritesViewModel::class.java)) {
            return FavoritesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
