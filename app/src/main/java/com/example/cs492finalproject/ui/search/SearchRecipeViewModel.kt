package com.example.cs492finalproject.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cs492finalproject.data.RecipeRepository
import com.example.cs492finalproject.data.ReviewRepository
import com.example.cs492finalproject.data.attempt
import com.example.cs492finalproject.data.model.RatingSummary
import com.example.cs492finalproject.data.model.Recipe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SearchRecipeUiState {
    data object Idle : SearchRecipeUiState
    data object Loading : SearchRecipeUiState
    data class Success(val recipes: List<Recipe>) : SearchRecipeUiState
    data class Error(val message: String) : SearchRecipeUiState
}

/**
 * A ViewModel holds the STATE and LOGIC for a Compose function.
 * ViewModel can change _query, but Compose will only display query
 * If data changes in the screen, screen calls ViewModel.<method> and ViewModel updates its state
 * Then, screen sees new state and refreshes
 */

class SearchRecipeViewModel(
    private val repository: RecipeRepository,
    private val reviewRepository: ReviewRepository = ReviewRepository(),
) : ViewModel() {

    // Initially, there is no query
    private val _query = MutableStateFlow("")
    val query : StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchRecipeUiState>(SearchRecipeUiState.Idle)
    val uiState : StateFlow<SearchRecipeUiState> = _uiState.asStateFlow()

    private val _ratings = MutableStateFlow<Map<String, RatingSummary>>(emptyMap())
    val ratings: StateFlow<Map<String, RatingSummary>> = _ratings.asStateFlow()

    // Is the search bar currently performing a search?
    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun search(){
        // Get the user input from searchbar
        val q = _query.value.trim()
        if (q.isEmpty()) return

        // If a search job is currently running, cancel it (old query)
        searchJob?.cancel()
        // Set the current UI state to loading
        _uiState.value = SearchRecipeUiState.Loading
        // Then, launch a new search job
        searchJob = viewModelScope.launch {
            _uiState.value = try {
                val recipes = repository.searchRecipes(q)
                    .getOrThrow()
                    .recipesList
                    .orEmpty()
                // On success, we get a list of recipes or an empty list
                loadRatings(recipes)
                SearchRecipeUiState.Success(recipes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SearchRecipeUiState.Error("Couldn't search recipes.")
            }
        }
    }

    fun refreshRatings() {
        val recipes = (_uiState.value as? SearchRecipeUiState.Success)?.recipes ?: return
        viewModelScope.launch { loadRatings(recipes) }
    }

    private suspend fun loadRatings(recipes: List<Recipe>) {
        attempt { reviewRepository.ratingSummaries(recipes.map { it.id }) }
            .onSuccess { _ratings.value = it }
    }

    // Create a factory companion object to tell
    companion object {
        fun factory(repository: RecipeRepository) = viewModelFactory {
            initializer { SearchRecipeViewModel(repository) }
        }
    }
}