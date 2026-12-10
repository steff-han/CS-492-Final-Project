package com.example.cs492finalproject.data.mock

import com.example.cs492finalproject.data.RecipeRepository
import com.example.cs492finalproject.data.model.Recipe
import kotlinx.coroutines.delay

class MockRecipeRepository : RecipeRepository {

    override suspend fun getRecipe(id: String): Recipe? {
        delay(300)
        return MockRecipes.all.firstOrNull { it.id == id }
    }
}
