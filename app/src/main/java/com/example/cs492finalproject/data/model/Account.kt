package com.example.cs492finalproject.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class CurrentUser(val id: String, val email: String?)

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val user: CurrentUser) : AuthState
}

@Serializable
data class Profile(
    val id: String,
    val username: String,
)

@Serializable
data class SavedRecipe(
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("recipe_name") val recipeName: String? = null,
    @SerialName("recipe_thumbnail") val recipeThumbnail: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class SavedRecipeInput(
    @SerialName("user_id") val userId: String,
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("recipe_name") val recipeName: String?,
    @SerialName("recipe_thumbnail") val recipeThumbnail: String?,
)
