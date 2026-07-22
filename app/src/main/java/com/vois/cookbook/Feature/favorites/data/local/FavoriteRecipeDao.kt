package com.vois.cookbook.Feature.favorites.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the favorite_recipes table.
 * Returns Flow for reactive updates: any change in the DB automatically notifies the UI.
 */
@Dao
interface FavoriteRecipeDao {
    @Query("SELECT * FROM favorite_recipes")
    fun getAllFavorites(): Flow<List<FavoriteRecipeItem>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_recipes WHERE id = :id)")
    fun isFavorite(id: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(item: FavoriteRecipeItem)

    @Delete
    suspend fun removeFavorite(item: FavoriteRecipeItem)

    @Query("DELETE FROM favorite_recipes WHERE id = :id")
    suspend fun removeFavoriteById(id: String)
}
