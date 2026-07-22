package com.vois.cookbook.data.remote.api

import com.vois.cookbook.data.remote.dto.MealsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MealApiService {
    @GET("search.php")
    suspend fun searchMeals(@Query("s") query: String): MealsResponseDto

    @GET("lookup.php")
    suspend fun lookupMeal(@Query("i") id: String): MealsResponseDto
}
