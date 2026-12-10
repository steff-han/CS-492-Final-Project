package com.example.cs492finalproject.data

import com.example.cs492finalproject.data.model.Recipe
import com.example.cs492finalproject.data.model.RecipeSearchResults
import com.squareup.moshi.Moshi
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * A Retrofit service allows us to create a Kotlin interface that declares methods
 * corresponding to API endpoints our app communicates with.
 * This makes it easier for us to use HTTP method with the API
 */

interface TheMealDBService {

    /** SEARCH FILTER QUERY **/
    @GET("search.php")
    suspend fun searchMeals(
        @Query("s") query: String
    ): Response<RecipeSearchResults>

    /** GET ONE RECIPE FILTER QUERY **/
//    @GET("lookup.php")
//    suspend fun lookupRecipe(
//        @Query("i") id: String
//    ): Response<Recipe>

    companion object {
        private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

        fun create(): TheMealDBService {
            val moshi = Moshi.Builder()
                // Add TheMealDBRecipeJsonAdapter
                // Add TheMealDBRecipeJsonAdapte
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                // Let Retrofit's Moshi converter handle JSON parsing for us
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(TheMealDBService::class.java)
        }
    }
}
