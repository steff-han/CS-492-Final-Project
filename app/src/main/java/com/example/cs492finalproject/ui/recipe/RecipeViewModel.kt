package com.example.cs492finalproject.ui.recipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cs492finalproject.data.RecipeRepository
import com.example.cs492finalproject.data.mock.MockRecipeRepository
import com.example.cs492finalproject.data.model.Recipe
import com.example.cs492finalproject.data.model.RecipeSearchResults
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// There are 3 states the UI can be in
sealed interface RecipeUiState {
    data object Loading : RecipeUiState
    data class Success(val recipe: Result<RecipeSearchResults>) : RecipeUiState
    data class Error(val message: String) : RecipeUiState
}

class RecipeViewModel(
    private val recipeId: String,
    private val repository: RecipeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeUiState>(RecipeUiState.Loading)
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    // Start loading when the screen first opens
    init {
        load()
    }

    // Try to get the test recipe when the screen first loads
    fun load() {
        _uiState.value = RecipeUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                repository.getRecipe(recipeId)
                    ?.let { RecipeUiState.Success(it) }
                    ?: RecipeUiState.Error("This recipe isn't available anymore.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RecipeUiState.Error("Couldn't load this recipe. Check your connection and try again.")
            }
        }
    }

    companion object {
        fun factory(
            recipeId: String,
            repository: RecipeRepository = MockRecipeRepository(),
        ) = viewModelFactory {
            initializer { RecipeViewModel(recipeId, repository) }
        }
    }
}
