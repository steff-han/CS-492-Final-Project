package com.example.cs492finalproject.data.model

import com.squareup.moshi.FromJson
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.ToJson

// This returns the format of a Kotlin Recipe object we want
// DECLARE AS ENTITY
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


// This represents a single raw recipe JSON object returned by the API
@JsonClass(generateAdapter = true)
data class RecipeJson(
    @Json(name = "idMeal") val id: String,
    @Json(name = "strMeal") val name: String?,
    @Json(name = "strMealThumb") val thumbnailUrl: String?,
    @Json(name = "strCategory") val category: String?,
    @Json(name = "strArea") val area: String?,
    @Json(name = "strInstructions") val instructions: String?,
    @Json(name = "strIngredient1") val ingredient1: String?,
    @Json(name = "strIngredient2") val ingredient2: String?,
    @Json(name = "strIngredient3") val ingredient3: String?,
    @Json(name = "strIngredient4") val ingredient4: String?,
    @Json(name = "strIngredient5") val ingredient5: String?,
    @Json(name = "strIngredient6") val ingredient6: String?,
    @Json(name = "strIngredient7") val ingredient7: String?,
    @Json(name = "strIngredient8") val ingredient8: String?,
    @Json(name = "strIngredient9") val ingredient9: String?,
    @Json(name = "strIngredient10") val ingredient10: String?,
    @Json(name = "strIngredient11") val ingredient11: String?,
    @Json(name = "strIngredient12") val ingredient12: String?,
    @Json(name = "strIngredient13") val ingredient13: String?,
    @Json(name = "strIngredient14") val ingredient14: String?,
    @Json(name = "strIngredient15") val ingredient15: String?,
    @Json(name = "strIngredient16") val ingredient16: String?,
    @Json(name = "strIngredient17") val ingredient17: String?,
    @Json(name = "strIngredient18") val ingredient18: String?,
    @Json(name = "strIngredient19") val ingredient19: String?,
    @Json(name = "strIngredient20") val ingredient20: String?,
    @Json(name = "strMeasure1") val measure1: String?,
    @Json(name = "strMeasure2") val measure2: String?,
    @Json(name = "strMeasure3") val measure3: String?,
    @Json(name = "strMeasure4") val measure4: String?,
    @Json(name = "strMeasure5") val measure5: String?,
    @Json(name = "strMeasure6") val measure6: String?,
    @Json(name = "strMeasure7") val measure7: String?,
    @Json(name = "strMeasure8") val measure8: String?,
    @Json(name = "strMeasure9") val measure9: String?,
    @Json(name = "strMeasure10") val measure10: String?,
    @Json(name = "strMeasure11") val measure11: String?,
    @Json(name = "strMeasure12") val measure12: String?,
    @Json(name = "strMeasure13") val measure13: String?,
    @Json(name = "strMeasure14") val measure14: String?,
    @Json(name = "strMeasure15") val measure15: String?,
    @Json(name = "strMeasure16") val measure16: String?,
    @Json(name = "strMeasure17") val measure17: String?,
    @Json(name = "strMeasure18") val measure18: String?,
    @Json(name = "strMeasure19") val measure19: String?,
    @Json(name = "strMeasure20") val measure20: String?,
    @Json(name = "strTags") val tags: String?,
    @Json(name = "strYoutube") val youtubeUrl: String?,
    @Json(name = "strSource") val sourceUrl: String?
)

// Parse the entire JSON array into
class TheMealDBRecipeSearchResultsJsonAdapter {

    @FromJson
    fun recipeSearchResultsFromJson(recipe: RecipeJson) = Recipe(
        id = recipe.id,
        name = recipe.name,
        thumbnailUrl = recipe.thumbnailUrl,
        category = recipe.category,
        area = recipe.area,
        instructions = parseInstructions(recipe.instructions),
        ingredients = makeIngredientsMeasuresList(
            recipe.ingredient1 to recipe.measure1,
            recipe.ingredient2 to recipe.measure2,
            recipe.ingredient3 to recipe.measure3,
            recipe.ingredient4 to recipe.measure4,
            recipe.ingredient5 to recipe.measure5,
            recipe.ingredient6 to recipe.measure6,
            recipe.ingredient7 to recipe.measure7,
            recipe.ingredient8 to recipe.measure8,
            recipe.ingredient9 to recipe.measure9,
            recipe.ingredient10 to recipe.measure10,
            recipe.ingredient11 to recipe.measure11,
            recipe.ingredient12 to recipe.measure12,
            recipe.ingredient13 to recipe.measure13,
            recipe.ingredient14 to recipe.measure14,
            recipe.ingredient15 to recipe.measure15,
            recipe.ingredient16 to recipe.measure16,
            recipe.ingredient17 to recipe.measure17,
            recipe.ingredient18 to recipe.measure18,
            recipe.ingredient19 to recipe.measure19,
            recipe.ingredient20 to recipe.measure20
        ),
        tags = parseTags(recipe.tags),
        youtubeUrl = recipe.youtubeUrl,
        sourceUrl = recipe.sourceUrl
    )

    @ToJson
    fun recipeSearchResultsToJson(recipe: Recipe): String {
        throw UnsupportedOperationException("encoding Recipe to JSON is not supported")
    }

    // Since instructions is a long string, we need to parse it to get each step
    private fun parseInstructions(strInstruction: String?): List<String> =
        // Use the \r\n delimiters between instructions in the string to split
        strInstruction?.split("\r\n", "\n")?.map{ it.trim() }?.filter{ it.isNotEmpty() }?: emptyList()

    // Since tags is a long string, we use the same approach as above to get each tag
    private fun parseTags(strTag: String?): List<String> =
        // Same logic as parseInstructions except the delimiter is ,
        strTag?.split(",")?.map{ it.trim() }?.filter{ it.isNotEmpty() }?: emptyList()

    // We want to map each measurement to its ingredient so that we make a pair
    private fun makeIngredientsMeasuresList(vararg pair: Pair<String?, String?>): List<Ingredient> =
        pair.mapNotNull { (name, measure) ->
            if (name.isNullOrBlank()) null
            else Ingredient(name.trim(), measure?.trim().orEmpty())
        }
}