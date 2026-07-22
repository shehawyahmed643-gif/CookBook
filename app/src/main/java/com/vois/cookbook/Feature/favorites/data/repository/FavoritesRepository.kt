package com.vois.cookbook.Feature.favorites.data.repository

import com.vois.cookbook.Feature.favorites.data.local.FavoriteRecipeDao
import com.vois.cookbook.Feature.favorites.data.local.FavoriteRecipeItem
import kotlinx.coroutines.flow.Flow

/**
 * Repository class that abstracts access to the local Room data source.
 * Acts as a bridge between the ViewModel and the DAO.
 */
class FavoritesRepository(private val dao: FavoriteRecipeDao) {
    fun getAllFavorites(): Flow<List<FavoriteRecipeItem>> = dao.getAllFavorites()

    fun isFavorite(id: String): Flow<Boolean> = dao.isFavorite(id)

    suspend fun addFavorite(item: FavoriteRecipeItem) {
        dao.addFavorite(item)
    }

    suspend fun removeFavorite(id: String) {
        dao.removeFavoriteById(id)
    }

    suspend fun toggleFavorite(item: FavoriteRecipeItem, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) dao.removeFavoriteById(item.id)
        else dao.addFavorite(item)
    }
}
