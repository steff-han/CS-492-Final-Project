package com.example.cs492finalproject.data.model

// A recipe is nested within the meals array, so Moshi cannot parse them here
data class Recipe(
    val id: String,
    val name: String? = null,
    val thumbnailUrl: String? = null,
    val category: String? = null,
    val area: String? = null,
    val instructions: List<String> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val tags: List<String> = emptyList(),
    val youtubeUrl: String? = null,
    val sourceUrl: String? = null,
)

data class Ingredient(
    val name: String,
    val measure: String
)
