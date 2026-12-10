package com.example.cs492finalproject.data

import com.example.cs492finalproject.data.model.Review
import com.example.cs492finalproject.data.model.ReviewInput
import com.example.cs492finalproject.data.supabase.Supabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class ReviewRepository(private val supabase: SupabaseClient = Supabase.client) {

    private val reviews get() = supabase.postgrest.from("reviews")

    suspend fun getReviews(recipeId: String): List<Review> =
        reviews.select(REVIEW_COLUMNS) {
            filter { eq("recipe_id", recipeId) }
            order("created_at", Order.DESCENDING)
        }.decodeList()

    suspend fun saveReview(recipeId: String, userId: String, rating: Int, body: String?): Review =
        reviews.upsert(ReviewInput(recipeId, userId, rating, body)) {
            onConflict = "recipe_id,user_id"
            select(REVIEW_COLUMNS)
        }.decodeSingle()

    suspend fun deleteReview(reviewId: String) {
        reviews.delete { filter { eq("id", reviewId) } }
    }

    private companion object {
        val REVIEW_COLUMNS = Columns.raw("id, recipe_id, user_id, rating, body, created_at, author:profiles(username)")
    }
}
