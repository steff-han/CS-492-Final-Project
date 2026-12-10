package com.example.cs492finalproject.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Review(
    val id: String,
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("user_id") val userId: String,
    val rating: Int,
    val body: String? = null,
    @SerialName("created_at") val createdAt: String,
    val author: Author? = null,
)

@Serializable
data class Author(val username: String? = null)

@Serializable
data class ReviewInput(
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("user_id") val userId: String,
    val rating: Int,
    val body: String?,
)

@Serializable
data class RecipeRating(
    @SerialName("recipe_id") val recipeId: String,
    val rating: Int,
)

data class RatingSummary(val average: Double, val count: Int)
