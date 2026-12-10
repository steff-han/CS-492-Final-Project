package com.example.cs492finalproject.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.cs492finalproject.ui.profile.ProfileScreen
import com.example.cs492finalproject.ui.recipe.RecipeScreen
import kotlinx.serialization.Serializable

@Serializable
data class RecipeRoute(val id: String)

@Serializable
data object ProfileRoute

@Composable
fun AppNavHost(startRecipeId: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RecipeRoute(startRecipeId)) {
        composable<RecipeRoute> { entry ->
            val route = entry.toRoute<RecipeRoute>()
            RecipeScreen(
                recipeId = route.id,
                onBack = navController.backAction(),
                onProfileClick = { navController.navigate(ProfileRoute) { launchSingleTop = true } },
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
