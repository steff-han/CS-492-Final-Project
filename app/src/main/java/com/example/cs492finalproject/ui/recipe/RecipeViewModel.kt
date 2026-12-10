package com.example.cs492finalproject.ui.recipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cs492finalproject.data.AuthRepository
import com.example.cs492finalproject.data.RecipeRepository
import com.example.cs492finalproject.data.SavedRecipesRepository
import com.example.cs492finalproject.data.attempt
import com.example.cs492finalproject.data.mock.MockRecipeRepository
import com.example.cs492finalproject.data.model.AuthState
import com.example.cs492finalproject.data.model.Recipe
import com.example.cs492finalproject.data.userMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface RecipeUiState {
    data object Loading : RecipeUiState
    data class Success(val recipe: Recipe) : RecipeUiState
    data class Error(val message: String) : RecipeUiState
}

data class EngagementUiState(
    val userId: String? = null,
    val isLiked: Boolean = false,
    val likeCount: Long = 0,
    val isFavorite: Boolean = false,
    val error: String? = null,
) {
    val isSignedIn: Boolean get() = userId != null
}

class RecipeViewModel(
    private val recipeId: String,
    private val recipeRepository: RecipeRepository,
    private val savedRecipesRepository: SavedRecipesRepository,
    authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeUiState>(RecipeUiState.Loading)
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    private val _engagement = MutableStateFlow(EngagementUiState())
    val engagement: StateFlow<EngagementUiState> = _engagement.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            authRepository.authState.collect { auth ->
                val userId = (auth as? AuthState.SignedIn)?.user?.id
                _engagement.update { it.copy(userId = userId, isLiked = false, isFavorite = false, error = null) }
                refreshEngagement()
            }
        }
    }

    fun load() {
        _uiState.value = RecipeUiState.Loading
        viewModelScope.launch {
            _uiState.value = attempt { recipeRepository.getRecipe(recipeId) }.fold(
                onSuccess = { recipe ->
                    recipe?.let { RecipeUiState.Success(it) }
                        ?: RecipeUiState.Error("This recipe isn't available anymore.")
                },
                onFailure = { RecipeUiState.Error("Couldn't load this recipe. Check your connection and try again.") },
            )
        }
    }

    fun toggleLike() {
        val recipe = (_uiState.value as? RecipeUiState.Success)?.recipe ?: return
        val state = _engagement.value
        val userId = state.userId ?: return
        val liked = !state.isLiked
        _engagement.update {
            it.copy(isLiked = liked, likeCount = (it.likeCount + if (liked) 1 else -1).coerceAtLeast(0), error = null)
        }
        viewModelScope.launch {
            attempt { savedRecipesRepository.setLiked(userId, recipe, liked) }.onFailure { e ->
                _engagement.update { state.copy(error = e.userMessage("Couldn't update your like. Try again.")) }
            }
        }
    }

    fun toggleFavorite() {
        val recipe = (_uiState.value as? RecipeUiState.Success)?.recipe ?: return
        val state = _engagement.value
        val userId = state.userId ?: return
        val favorite = !state.isFavorite
        _engagement.update { it.copy(isFavorite = favorite, error = null) }
        viewModelScope.launch {
            attempt { savedRecipesRepository.setFavorite(userId, recipe, favorite) }.onFailure { e ->
                _engagement.update { state.copy(error = e.userMessage("Couldn't update your favorites. Try again.")) }
            }
        }
    }

    private fun refreshEngagement() {
        val userId = _engagement.value.userId
        viewModelScope.launch {
            attempt {
                Triple(
                    savedRecipesRepository.likeCount(recipeId),
                    userId?.let { savedRecipesRepository.isLiked(it, recipeId) } ?: false,
                    userId?.let { savedRecipesRepository.isFavorite(it, recipeId) } ?: false,
                )
            }.onSuccess { (count, liked, favorite) ->
                _engagement.update { it.copy(likeCount = count, isLiked = liked, isFavorite = favorite) }
            }
        }
    }

    companion object {
        fun factory(
            recipeId: String,
            recipeRepository: RecipeRepository = MockRecipeRepository(),
            savedRecipesRepository: SavedRecipesRepository = SavedRecipesRepository(),
            authRepository: AuthRepository = AuthRepository(),
        ) = viewModelFactory {
            initializer { RecipeViewModel(recipeId, recipeRepository, savedRecipesRepository, authRepository) }
        }
    }
}
