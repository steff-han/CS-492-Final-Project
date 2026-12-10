package com.example.cs492finalproject.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cs492finalproject.data.mock.MockRecipes
import com.example.cs492finalproject.ui.navigation.AppNavHost
import com.example.cs492finalproject.ui.theme.RecipeAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecipeAppTheme {
                AppNavHost(startRecipeId = MockRecipes.arrabiata.id)
            }
        }
    }
}
