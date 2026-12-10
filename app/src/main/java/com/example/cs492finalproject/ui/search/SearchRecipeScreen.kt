package com.example.cs492finalproject.ui.search

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cs492finalproject.data.model.RecipeSearchResults


/** A Composable is a function that describes what the screen looks like for a given piece of data.
 *  When the data changes, Compose re-runs the function and updates the screen
 *  Thus, Compose is a function of STATE
 */

@Composable
fun SearchRecipeScreen(
    viewModel: SearchRecipeViewModel,
    // A unit is similar to void; It says onRecipeClick takes a string but returns nothing
    onRecipeClick: (String) -> Unit,
){

    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Search by user input
    Column (
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Text(
            text = "Search Recipes"
        )

        SearchField(
            query = query,
            onQueryChange = viewModel::onQueryChange,
            onSearch = viewModel::search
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
                    RecipeSearchResults(state.recipes)
                }
            }
        }
    }

    // Use RecyclerView to display results


    // When user selects recipe, go to RecipeScreen

}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
){
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Enter a keyword to begin the search") },
        singleLine = true,
        trailingIcon = {
            IconButton(onClick = onSearch) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardOptions(onSearch = { onSearch() })
    )
}

private fun ResultsList(
    recipes: List<Result>,
    onRecipeClick: (String) -> Unit
){

}

@Composable
private fun CenteredMessage(
    text: String,
){
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    }
}