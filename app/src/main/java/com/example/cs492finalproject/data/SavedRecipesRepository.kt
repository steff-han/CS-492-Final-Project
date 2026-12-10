package com.example.cs492finalproject.data

import com.example.cs492finalproject.data.model.Recipe
import com.example.cs492finalproject.data.model.SavedRecipe
import com.example.cs492finalproject.data.model.SavedRecipeInput
import com.example.cs492finalproject.data.supabase.Supabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.Order

class SavedRecipesRepository(private val supabase: SupabaseClient = Supabase.client) {

    suspend fun getFavorites(userId: String) = list(FAVORITES, userId)

    suspend fun getLiked(userId: String) = list(LIKES, userId)

    suspend fun isFavorite(userId: String, recipeId: String) = contains(FAVORITES, userId, recipeId)

    suspend fun isLiked(userId: String, recipeId: String) = contains(LIKES, userId, recipeId)

    suspend fun setFavorite(userId: String, recipe: Recipe, favorite: Boolean) = set(FAVORITES, userId, recipe, favorite)

    suspend fun setLiked(userId: String, recipe: Recipe, liked: Boolean) = set(LIKES, userId, recipe, liked)

    suspend fun likeCount(recipeId: String): Long =
        supabase.postgrest.from(LIKES).select {
            head = true
            count(Count.EXACT)
            filter { eq("recipe_id", recipeId) }
        }.countOrNull() ?: 0

    private suspend fun list(table: String, userId: String): List<SavedRecipe> =
        supabase.postgrest.from(table).select {
            filter { eq("user_id", userId) }
            order("created_at", Order.DESCENDING)
        }.decodeList()

    private suspend fun contains(table: String, userId: String, recipeId: String): Boolean =
        supabase.postgrest.from(table).select {
            filter {
                eq("user_id", userId)
                eq("recipe_id", recipeId)
            }
        }.decodeList<SavedRecipe>().isNotEmpty()

    private suspend fun set(table: String, userId: String, recipe: Recipe, enabled: Boolean) {
        if (enabled) {
            supabase.postgrest.from(table).upsert(
                SavedRecipeInput(userId, recipe.id, recipe.name, recipe.thumbnailUrl)
            ) {
                onConflict = "user_id,recipe_id"
                ignoreDuplicates = true
            }
        } else {
            supabase.postgrest.from(table).delete {
                filter {
                    eq("user_id", userId)
                    eq("recipe_id", recipe.id)
                }
            }
        }
    }

    private companion object {
        const val FAVORITES = "favorites"
        const val LIKES = "recipe_likes"
    }
}
