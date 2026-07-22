package com.vois.cookbook.data.repository

import com.vois.cookbook.data.remote.api.RetrofitClient
import com.vois.cookbook.data.remote.dto.toRecipe
import com.vois.cookbook.domain.model.Recipe

/**
 * Repository class responsible for data orchestration.
 * It fetches raw data from the API and maps it to domain models.
 */
class RecipeRepository {
    private val api = RetrofitClient.api

    suspend fun searchRecipes(query: String): List<Recipe> {
        return try {
            val response = api.searchMeals(query)
            response.meals?.map { it.toRecipe() } ?: emptyList()
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun getRecipeById(id: String): Recipe? {
        return try {
            val response = api.lookupMeal(id)
            response.meals?.firstOrNull()?.toRecipe()
        } catch (e: Exception) {
            throw e
        }
    }
}
