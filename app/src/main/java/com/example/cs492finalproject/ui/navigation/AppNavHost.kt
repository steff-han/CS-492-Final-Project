package com.example.cs492finalproject.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.cs492finalproject.data.RecipeRepository
import com.example.cs492finalproject.data.TheMealDBService
import com.example.cs492finalproject.ui.profile.ProfileScreen
import com.example.cs492finalproject.ui.recipe.RecipeScreen
import com.example.cs492finalproject.ui.search.SearchRecipeScreen
import com.example.cs492finalproject.ui.search.SearchRecipeViewModel
import kotlinx.serialization.Serializable

@Serializable
data object SearchRoute

@Serializable
data class RecipeRoute(val id: String)

@Serializable
data object ProfileRoute

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val recipeRepository = remember { RecipeRepository(TheMealDBService.create()) }
    val openProfile = { navController.navigate(ProfileRoute) { launchSingleTop = true } }

    NavHost(navController = navController, startDestination = SearchRoute) {
        composable<SearchRoute> {
            SearchRecipeScreen(
                viewModel = viewModel(factory = SearchRecipeViewModel.factory(recipeRepository)),
                onRecipeClick = { id -> navController.navigate(RecipeRoute(id)) },
                onProfileClick = openProfile,
            )
        }
        composable<RecipeRoute> { entry ->
            val route = entry.toRoute<RecipeRoute>()
            RecipeScreen(
                recipeId = route.id,
                recipeRepository = recipeRepository,
                onBack = navController.backAction(),
                onProfileClick = openProfile,
            )
        }
        composable<ProfileRoute> {
            ProfileScreen(
                onBack = navController.backAction(),
                onRecipeClick = { id -> navController.navigate(RecipeRoute(id)) },
            )
        }
    }
}

private fun NavHostController.backAction(): (() -> Unit)? =
    if (previousBackStackEntry != null) {
        { popBackStack() }
    } else {
        null
    }
