package com.example.cs492finalproject.data

import com.example.cs492finalproject.data.model.Recipe
import com.example.cs492finalproject.data.model.RecipeSearchResults
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeSource

/**
 * A repository is used to act as an interface for the API
 * and perform our app's underlying CRUD data operations
 */

class RecipeRepository(
    private val service: TheMealDBService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    /** CACHING **/
    private val cacheMaxAge = 5.minutes
    private val timeSource = TimeSource.Monotonic
    private var timeStamp = timeSource.markNow()

    /** SAVED SCREEN CACHE **/
    private var currentID: String? = null

    suspend fun searchRecipes(query: String) : Result<RecipeSearchResults> {
        // Edit this later to add caching
        return withContext(ioDispatcher){
            try {
                val response = service.searchMeals(query)
                if (response.isSuccessful) {
                    Result.success(response.body() ?: RecipeSearchResults(recipesList = null))
                } else {
                    Result.failure(Exception(response.errorBody()?.string()))
                }
            } catch (e: Exception){
                Result.failure(e)
            }
        }
    }

    suspend fun getRecipe(mealId: String): Result<RecipeSearchResults> {
        return withContext(ioDispatcher) {
            try {
                val response = service.getRecipe(mealId)
                if (response.isSuccessful) {
                    Result.success(response.body() ?: RecipeSearchResults(recipesList = null))
                } else {
                    Result.failure(Exception(response.errorBody()?.string()))
                }
            } catch (e: Exception){
                Result.failure(e)
            }
        }
    }

    // Check whether the cached recipe has expired
//    private fun shouldFetch(mealId: String?): Boolean =
//        cachedRecipe == null
//        || mealId != currentID
//        || (timeStamp + cacheMaxAge).hasPassedNow()
}
