package com.vois.cookbook.Feature.Home.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vois.cookbook.Feature.Home.ViewModel.HomeUiState
import com.vois.cookbook.Feature.Home.ViewModel.HomeViewModel
import com.vois.cookbook.Feature.Home.ViewModel.HomeViewModelFactory
import com.vois.cookbook.Feature.auth.DataStore.UserSession
import com.vois.cookbook.Feature.favorites.data.repository.FavoritesRepository
import com.vois.cookbook.data.repository.RecipeRepository
import com.vois.cookbook.domain.model.Recipe
import com.vois.cookbook.ui.theme.Brand
import com.vois.cookbook.ui.theme.DarkSurface

@Composable
fun HomeRoute(
    userSession: UserSession,
    repository: RecipeRepository,
    favoritesRepository: FavoritesRepository,
    onNavigateToFavorites: () -> Unit,
    onNavigateToProfile: () -> Unit, // أضفنا هذا الباراميتر
    onRecipeClick: (Recipe) -> Unit
) {
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(repository, favoritesRepository, userSession)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categories = viewModel.categories

    var lastSuccessRecipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    
    val recipesToDisplay = remember(uiState) {
        val state = uiState
        if (state is HomeUiState.Success) {
            lastSuccessRecipes = state.recipes
            state.recipes
        } else {
            lastSuccessRecipes
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                contentColor = Brand
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Brand,
                        selectedTextColor = Brand,
                        indicatorColor = DarkSurface,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToFavorites,
                    icon = { Icon(Icons.Default.FavoriteBorder, null) },
                    label = { Text("Favorites") },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToProfile, // تفعيل زر البروفايل
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            HomeScreen(
                userName = userName,
                recipes = recipesToDisplay,
                categories = categories,
                selectedCategory = selectedCategory,
                searchQuery = searchQuery,
                favoriteIds = favoriteIds,
                onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                onCategorySelected = { viewModel.onCategorySelected(it) },
                onRecipeClick = onRecipeClick,
                onToggleFavorite = { viewModel.toggleFavorite(it) }
            )

            if (uiState is HomeUiState.Loading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.TopCenter),
                    color = Brand,
                    trackColor = Color.Transparent
                )
            }

            if (uiState is HomeUiState.Error) {
                val errorState = uiState as HomeUiState.Error
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
                    color = Color.Red.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = errorState.message,
                        color = Color.White,
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
