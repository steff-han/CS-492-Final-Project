package com.example.cs492finalproject.data.mock

import com.example.cs492finalproject.data.model.Ingredient
import com.example.cs492finalproject.data.model.Recipe

object MockRecipes {

    val placeholder = Recipe(id = "mock-recipe")

    val arrabiata = Recipe(
        id = "52771",
        name = "Spicy Arrabiata Penne",
        thumbnailUrl = "https://www.themealdb.com/images/media/meals/ustsqw1468250014.jpg",
        category = "Vegetarian",
        area = "Italian",
        instructions = listOf(
            "Bring a large pot of water to a boil. Add kosher salt to the boiling water, then add the pasta. Cook according to the package instructions, about 9 minutes.",
            "In a large skillet over medium-high heat, add the olive oil and heat until the oil starts to shimmer. Add the garlic and cook, stirring, until fragrant, 1 to 2 minutes. Add the chopped tomatoes, red chile flakes, Italian seasoning and salt and pepper to taste. Bring to a boil and cook for 5 minutes. Remove from the heat and add the chopped basil.",
            "Drain the pasta and add it to the sauce. Garnish with Parmigiano-Reggiano flakes and more basil and serve warm.",
        ),
        ingredients = listOf(
            Ingredient("penne rigate", "1 pound"),
            Ingredient("olive oil", "1/4 cup"),
            Ingredient("garlic", "3 cloves"),
            Ingredient("chopped tomatoes", "1 tin"),
            Ingredient("red chilli flakes", "1/2 teaspoon"),
            Ingredient("italian seasoning", "1/2 teaspoon"),
            Ingredient("basil", "6 leaves"),
            Ingredient("Parmigiano-Reggiano", "sprinkling"),
        ),
        tags = listOf("Pasta", "Curry"),
        youtubeUrl = "https://www.youtube.com/watch?v=1IszT_guI08",
        sourceUrl = null,
    )

    val all = listOf(placeholder, arrabiata)
}
