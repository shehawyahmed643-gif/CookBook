package com.vois.cookbook.Feature.favorites.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity representing a favorite recipe.
 * This class defines the schema for the 'favorite_recipes' table.
 */
@Entity(tableName = "favorite_recipes")
data class FavoriteRecipeItem(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val area: String,
    val thumbnailUrl: String
)
