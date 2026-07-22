package com.vois.cookbook.Feature.Home.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vois.cookbook.Feature.auth.DataStore.UserSession
import com.vois.cookbook.data.repository.RecipeRepository
import com.vois.cookbook.Feature.favorites.data.repository.FavoritesRepository

class HomeViewModelFactory(
    private val repository: RecipeRepository,
    private val favoritesRepository: FavoritesRepository,
    private val userSession: UserSession
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository, favoritesRepository, userSession) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
