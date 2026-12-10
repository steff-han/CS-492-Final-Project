package com.example.cs492finalproject.ui.search

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cs492finalproject.data.model.RatingSummary
import com.example.cs492finalproject.data.model.Recipe
import com.example.cs492finalproject.ui.components.RecyclerViewList


/** A Composable is a function that describes what the screen looks like for a given piece of data.
 *  When the data changes, Compose re-runs the function and updates the screen
 *  Thus, Compose is a function of STATE
 */

@Composable
fun SearchRecipeScreen(
    viewModel: SearchRecipeViewModel,
    // A unit is similar to void; It says onRecipeClick takes a string but returns nothing
    onRecipeClick: (String) -> Unit,
    onProfileClick: () -> Unit = {},
){

    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ratings by viewModel.ratings.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshRatings()
    }

    // Search by user input
    Column (
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 24.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Search Recipes",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            FilledTonalIconButton(onClick = onProfileClick) {
                Icon(Icons.Filled.Person, contentDescription = "Your profile")
            }
        }

        SearchField(
            query = query,
            onQueryChange = viewModel::onQueryChange,
            onSearch = viewModel::search,
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        Spacer(Modifier.height(16.dp))

        // Handle each state scenario for display
        when (val state = uiState) {
            // If user hasn't searched anything yet, prompt them
            SearchRecipeUiState.Idle -> CenteredMessage("Search for a recipe by any keyword to get started")
            // If a search has begun, begin loading progress
            SearchRecipeUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is SearchRecipeUiState.Error -> CenteredMessage(state.message)
            is SearchRecipeUiState.Success -> {
                if (state.recipes.isEmpty()){
                    CenteredMessage("No recipes found. Try a different keyword.")
                } else {
                    ResultsList(state.recipes, ratings, onRecipeClick)
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
){
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Enter a keyword to begin the search") },
        singleLine = true,
        trailingIcon = {
            IconButton(onClick = onSearch) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() })
    )
}

@Composable
private fun ResultsList(
    recipes: List<Recipe>,
    ratings: Map<String, RatingSummary>,
    onRecipeClick: (String) -> Unit
){
    val currentOnRecipeClick by rememberUpdatedState(onRecipeClick)
    val adapter = remember { SearchResultAdapter(onClick = { currentOnRecipeClick(it.id) }) }
    val colors = SearchResultColors(
        title = MaterialTheme.colorScheme.onSurface.toArgb(),
        subtitle = MaterialTheme.colorScheme.onSurfaceVariant.toArgb(),
        star = MaterialTheme.colorScheme.secondary.toArgb(),
        emptyStar = MaterialTheme.colorScheme.outlineVariant.toArgb(),
    )
    val items = recipes.map { SearchResultItem(it, ratings[it.id]) }

    SideEffect {
        adapter.colors = colors
        adapter.submitList(items)
    }

    RecyclerViewList(
        adapter = adapter,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    )
}

@Composable
private fun CenteredMessage(
    text: String,
){
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    }
}