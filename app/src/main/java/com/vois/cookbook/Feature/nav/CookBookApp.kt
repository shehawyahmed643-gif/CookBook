package com.vois.cookbook.Feature.nav

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vois.cookbook.Feature.Home.Screens.HomeRoute
import com.vois.cookbook.Feature.Home.Screens.RecipeDetailScreen
import com.vois.cookbook.Feature.Profile.Screens.EditProfileRoute
import com.vois.cookbook.Feature.Profile.Screens.ProfileRoute
import com.vois.cookbook.Feature.Profile.ViewModel.ProfileViewModel
import com.vois.cookbook.Feature.Profile.ViewModel.ProfileViewModelFactory
import com.vois.cookbook.Feature.Profile.data.SettingsDataStore
import com.vois.cookbook.Feature.Splash.SplashScreen
import com.vois.cookbook.Feature.auth.DataStore.UserSession
import com.vois.cookbook.Feature.auth.ViewModel.AuthViewModel
import com.vois.cookbook.Feature.auth.ViewModel.AuthViewModelFactory
import com.vois.cookbook.Feature.auth.repo.AuthRepositoryImpl
import com.vois.cookbook.Feature.auth.screens.ForgotScreen
import com.vois.cookbook.Feature.auth.screens.LoginScreen
import com.vois.cookbook.Feature.auth.screens.SignUpScreen
import com.vois.cookbook.Feature.favorites.data.local.AppDatabase
import com.vois.cookbook.Feature.favorites.data.local.FavoriteRecipeItem
import com.vois.cookbook.Feature.favorites.data.repository.FavoritesRepository
import com.vois.cookbook.Feature.favorites.view.FavoritesRoute
import com.vois.cookbook.Feature.favorites.viewModel.FavoritesViewModel
import com.vois.cookbook.Feature.favorites.viewModel.ViewModelFactory
import com.vois.cookbook.data.repository.RecipeRepository
import com.vois.cookbook.domain.model.Recipe

@Composable
fun CookBookApp() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // تعريف الـ Repositories والـ DataStores مرة واحدة
    val userSession = remember { UserSession(context) }
    val settingsDataStore = remember { SettingsDataStore(context) }
    val recipeRepository = remember { RecipeRepository() }

    // إعداد قاعدة البيانات والـ Repository للمفضلة
    val database = AppDatabase.getInstance(context)
    val favoritesRepository = FavoritesRepository(database.favoriteRecipeDao())
    
    // إنشاء ViewModels لمشاركتها بين الشاشات ذات الصلة
    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = ViewModelFactory(favoritesRepository)
    )
    
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(settingsDataStore)
    )

    val sessionInfo by userSession.sessionInfo.collectAsState(initial = null)
    var selectedRecipe by remember { mutableStateOf<Recipe?>(null) }

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                onTimeout = {
                    if (sessionInfo != null) {
                        val destination = if (sessionInfo?.isLoggedIn == true) "home" else "login"
                        navController.navigate(destination) {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
            )
        }
        
        composable("login") {
            val authRepository = AuthRepositoryImpl(userSession)
            val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository, userSession))
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToSignUp = { navController.navigate("signup") },
                onNavigateToForgot = { navController.navigate("forgot") },
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        
        composable("signup") {
            val authRepository = AuthRepositoryImpl(userSession)
            val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository, userSession))
            SignUpScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { navController.popBackStack() }
            )
        }
        
        composable("forgot") {
            val authRepository = AuthRepositoryImpl(userSession)
            val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository, userSession))
            ForgotScreen(
                viewModel = authViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        
        composable("home") {
            HomeRoute(
                userSession = userSession,
                repository = recipeRepository,
                favoritesRepository = favoritesRepository,
                onNavigateToFavorites = { navController.navigate("favorites") },
                onNavigateToProfile = { navController.navigate("profile") },
                onRecipeClick = { recipe ->
                    selectedRecipe = recipe
                    navController.navigate("recipe_detail")
                }
            )
        }
        
        composable("favorites") {
            FavoritesRoute(
                viewModel = favoritesViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onNavigateToProfile = {
                    navController.navigate("profile") {
                        popUpTo("home")
                    }
                },
                onRecipeClick = { favoriteItem ->
                    selectedRecipe = Recipe(
                        id = favoriteItem.id,
                        name = favoriteItem.name,
                        category = favoriteItem.category,
                        area = favoriteItem.area,
                        thumbnailUrl = favoriteItem.thumbnailUrl,
                        instructions = "" 
                    )
                    navController.navigate("recipe_detail")
                }
            )
        }
        
        composable("profile") {
            ProfileRoute(
                viewModel = profileViewModel,
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onNavigateToFavorites = {
                    navController.navigate("favorites") {
                        popUpTo("home")
                    }
                },
                onNavigateToEditProfile = { navController.navigate("edit_profile") },
                onLoggedOut = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable("edit_profile") {
            EditProfileRoute(
                viewModel = profileViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        
        composable("recipe_detail") {
            selectedRecipe?.let { recipe ->
                val favorites by favoritesViewModel.favorites.collectAsStateWithLifecycle()
                val isFavorite = favorites.any { it.id == recipe.id }
                
                RecipeDetailScreen(
                    recipe = recipe,
                    isFavorite = isFavorite,
                    onBack = { navController.popBackStack() },
                    onToggleFavorite = {
                        favoritesViewModel.toggleFavorite(
                            FavoriteRecipeItem(
                                id = recipe.id,
                                name = recipe.name,
                                category = recipe.category,
                                area = recipe.area,
                                thumbnailUrl = recipe.thumbnailUrl
                            )
                        )
                    }
                )
            }
        }
    }
}
