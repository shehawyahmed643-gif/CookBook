package com.vois.cookbook.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Domain model for a Recipe.
 * Decoupled from API-specific naming conventions.
 */
@Parcelize
data class Recipe(
    val id: String,
    val name: String,
    val category: String,
    val area: String,
    val thumbnailUrl: String,
    val instructions: String,
    val ingredients: List<Ingredient> = emptyList()
) : Parcelable

@Parcelize
data class Ingredient(
    val name: String,
    val measure: String
) : Parcelable
