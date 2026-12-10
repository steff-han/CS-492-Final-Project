package com.example.cs492finalproject.data

import com.example.cs492finalproject.data.model.Recipe

interface RecipeRepository {
    suspend fun getRecipe(id: String): Recipe?
}
