package com.example.cs492finalproject.data

import com.example.cs492finalproject.data.model.RatingSummary
import com.example.cs492finalproject.data.model.RecipeRating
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

    suspend fun ratingSummaries(recipeIds: List<String>): Map<String, RatingSummary> {
        if (recipeIds.isEmpty()) return emptyMap()
        return reviews.select(Columns.list("recipe_id", "rating")) {
            filter { isIn("recipe_id", recipeIds) }
        }.decodeList<RecipeRating>()
            .groupBy { it.recipeId }
            .mapValues { (_, ratings) -> RatingSummary(ratings.map { it.rating }.average(), ratings.size) }
    }

    suspend fun deleteReview(reviewId: String) {
        reviews.delete { filter { eq("id", reviewId) } }
    }

    private companion object {
        val REVIEW_COLUMNS = Columns.raw("id, recipe_id, user_id, rating, body, created_at, author:profiles(username)")
    }
}
