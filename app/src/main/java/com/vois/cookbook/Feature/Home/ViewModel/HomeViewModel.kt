package com.vois.cookbook.Feature.Home.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vois.cookbook.Feature.auth.DataStore.UserSession
import com.vois.cookbook.data.repository.RecipeRepository
import com.vois.cookbook.domain.model.Recipe
import com.vois.cookbook.Feature.favorites.data.local.FavoriteRecipeItem
import com.vois.cookbook.Feature.favorites.data.repository.FavoritesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: RecipeRepository,
    private val favoritesRepository: FavoritesRepository,
    private val userSession: UserSession
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _userName = MutableStateFlow("Chef")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // مراقبة قائمة الـ IDs المفضلة لتحديث شكل القلب في الهوم تلقائياً
    val favoriteIds: StateFlow<Set<String>> = favoritesRepository.getAllFavorites()
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val categories = listOf("All", "Chicken", "Dessert", "Beef", "Pasta", "Seafood")

    init {
        setupSearchFlow()
        viewModelScope.launch {
            _userName.value = userSession.userName.first().ifBlank { "Chef" }
        }
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun setupSearchFlow() {
        searchQuery
            .debounce(500) // انتظر 500 ملي ثانية بعد آخر حرف لتقليل عدد الطلبات
            .distinctUntilChanged() // لا تبحث إذا لم يتغير النص
            .onEach { _uiState.value = HomeUiState.Loading }
            .flatMapLatest { query ->
                flow {
                    try {
                        val result = repository.searchRecipes(query)
                        emit(HomeUiState.Success(result))
                    } catch (e: Exception) {
                        emit(HomeUiState.Error(e.message ?: "An unexpected error occurred"))
                    }
                }
            }
            .onEach { _uiState.value = it }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
        _searchQuery.value = if (category == "All") "" else category
    }

    fun loadRecipes(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            val isFav = favoriteIds.value.contains(recipe.id)
            if (isFav) {
                favoritesRepository.removeFavorite(recipe.id)
            } else {
                favoritesRepository.addFavorite(
                    FavoriteRecipeItem(
                        id = recipe.id,
                        name = recipe.name,
                        category = recipe.category,
                        area = recipe.area,
                        thumbnailUrl = recipe.thumbnailUrl
                    )
                )
            }
        }
    }
}
