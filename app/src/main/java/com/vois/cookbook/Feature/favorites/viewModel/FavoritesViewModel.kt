package com.vois.cookbook.Feature.favorites.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vois.cookbook.Feature.favorites.data.local.FavoriteRecipeItem
import com.vois.cookbook.Feature.favorites.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class FavoritesViewModel(private val repository: FavoritesRepository) : ViewModel() {
    val favorites: StateFlow<List<FavoriteRecipeItem>> = repository.getAllFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    fun toggleFavorite(item: FavoriteRecipeItem) {
        viewModelScope.launch {
            val isFav = favorites.value.any { it.id == item.id }
            if (isFav) {
                repository.removeFavorite(item.id)
            } else {
                repository.addFavorite(item)
            }
        }
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch {
            repository.removeFavorite(id)
        }
    }
}
