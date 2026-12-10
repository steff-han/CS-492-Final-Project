package com.example.cs492finalproject.data.model

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Json

/**
 * Use Moshi to parse the meals array from search.php and lookup.php
 * from a list of JSON objects to a list of Kotlin Recipe object
 * NOTE: Even though lookup.php should only return 1 Recipe object (since queried by ID),
 *       the returned recipe is still nested within the meals array
 */

// Use Moshi to parse when API returns a list of JSON objects
@JsonClass(generateAdapter = true)
data class RecipeSearchResults(
    // search.php?s=<QUERY> returns an array called "meal" of recipe objects
    @Json(name = "meals") val recipesList: List<Recipe>? // Return null when search has no matches
)

// I don't think I need an adapter class?
