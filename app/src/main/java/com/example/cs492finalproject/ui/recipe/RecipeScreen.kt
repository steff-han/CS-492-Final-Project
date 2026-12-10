package com.example.cs492finalproject.ui.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.cs492finalproject.data.RecipeRepository
import com.example.cs492finalproject.data.model.Ingredient
import com.example.cs492finalproject.data.model.Recipe
import com.example.cs492finalproject.ui.components.LoadingView
import com.example.cs492finalproject.ui.components.MessageView
import com.example.cs492finalproject.ui.reviews.ReviewsEvent
import com.example.cs492finalproject.ui.reviews.ReviewsUiState
import com.example.cs492finalproject.ui.reviews.ReviewsViewModel
import com.example.cs492finalproject.ui.reviews.reviewsSection
import com.example.cs492finalproject.ui.theme.StepNumberStyle

@Composable
fun RecipeScreen(
    recipeId: String,
    recipeRepository: RecipeRepository,
    onBack: (() -> Unit)? = null,
    onProfileClick: () -> Unit = {},
    viewModel: RecipeViewModel = viewModel(key = recipeId, factory = RecipeViewModel.factory(recipeId, recipeRepository)),
    reviewsViewModel: ReviewsViewModel = viewModel(key = "reviews-$recipeId", factory = ReviewsViewModel.factory(recipeId)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val engagement by viewModel.engagement.collectAsStateWithLifecycle()
    val reviews by reviewsViewModel.uiState.collectAsStateWithLifecycle()

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (val s = state) {
            RecipeUiState.Loading -> LoadingView(Modifier.align(Alignment.Center))
            is RecipeUiState.Error -> MessageView(
                message = s.message,
                actionLabel = "Try again",
                onAction = viewModel::load,
                modifier = Modifier.align(Alignment.Center),
            )
            is RecipeUiState.Success -> RecipeContent(
                recipe = s.recipe,
                engagement = engagement,
                onLikeClick = { if (engagement.isSignedIn) viewModel.toggleLike() else onProfileClick() },
                onFavoriteClick = { if (engagement.isSignedIn) viewModel.toggleFavorite() else onProfileClick() },
                reviews = reviews,
                onReviewsEvent = reviewsViewModel::onEvent,
                onSignInClick = onProfileClick,
            )
        }

        FilledTonalIconButton(
            onClick = onProfileClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(12.dp),
        ) {
            Icon(Icons.Filled.Person, contentDescription = "Your profile")
        }

        if (onBack != null) {
            FilledTonalIconButton(
                onClick = onBack,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(12.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    }
}

@Composable
private fun RecipeContent(
    recipe: Recipe,
    engagement: EngagementUiState,
    onLikeClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    reviews: ReviewsUiState,
    onReviewsEvent: (ReviewsEvent) -> Unit,
    onSignInClick: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val listState = rememberLazyListState()
    val heroScrolledAway by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    Box {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
        ) {
            item { Hero(recipe) }
            item { EngagementRow(engagement, onLikeClick = onLikeClick, onFavoriteClick = onFavoriteClick) }

            section(
                title = "Ingredients",
                trailing = recipe.ingredients.size.takeIf { it > 0 }?.let { "$it items" },
            )
            if (recipe.ingredients.isEmpty()) {
                item { FallbackText("No ingredients listed yet.") }
            } else {
                itemsIndexed(recipe.ingredients) { index, ingredient ->
                    IngredientRow(ingredient, showDivider = index < recipe.ingredients.lastIndex)
                }
            }

            section("Method")
            if (recipe.instructions.isEmpty()) {
                item { FallbackText("No steps added yet.") }
            } else {
                itemsIndexed(recipe.instructions) { index, step ->
                    StepRow(number = index + 1, text = step)
                }
            }

            if (recipe.youtubeUrl != null || recipe.sourceUrl != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        recipe.youtubeUrl?.let { url ->
                            OutlinedButton(onClick = { uriHandler.openUri(url) }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                                Text("Watch the video")
                            }
                        }
                        recipe.sourceUrl?.let { url ->
                            TextButton(onClick = { uriHandler.openUri(url) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Open the original recipe")
                            }
                        }
                    }
                }
            }

            reviewsSection(state = reviews, onEvent = onReviewsEvent, onSignInClick = onSignInClick)

            item { Spacer(Modifier.navigationBarsPadding().height(24.dp)) }
        }

        if (heroScrolledAway) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(MaterialTheme.colorScheme.background)
            )
        }
    }
}

@Composable
private fun EngagementRow(
    engagement: EngagementUiState,
    onLikeClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ToggleButton(
                selected = engagement.isLiked,
                onClick = onLikeClick,
                icon = Icons.Filled.ThumbUp,
                label = when {
                    engagement.likeCount > 0 -> "${engagement.likeCount} ${if (engagement.likeCount == 1L) "like" else "likes"}"
                    engagement.isLiked -> "Liked"
                    else -> "Like"
                },
                description = if (engagement.isLiked) "Remove your like" else "Like this recipe",
            )
            ToggleButton(
                selected = engagement.isFavorite,
                onClick = onFavoriteClick,
                icon = if (engagement.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = if (engagement.isFavorite) "Favorited" else "Favorite",
                description = if (engagement.isFavorite) "Remove from favorites" else "Add to favorites",
            )
        }
        engagement.error?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun ToggleButton(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    description: String,
) {
    val content: @Composable RowScope.() -> Unit = {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
    val modifier = Modifier.semantics { contentDescription = description }
    if (selected) {
        FilledTonalButton(onClick = onClick, modifier = modifier, content = content)
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier, content = content)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Hero(recipe: Recipe) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val imageHeight = maxWidth * 0.85f
        val overlap = 32.dp

        if (recipe.thumbnailUrl != null) {
            AsyncImage(
                model = recipe.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(bottom = overlap),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No photo yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = imageHeight - overlap),
            shape = RoundedCornerShape(topStart = overlap, topEnd = overlap),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp)) {
                Text(
                    text = recipe.name ?: "Untitled recipe",
                    style = MaterialTheme.typography.displaySmall,
                    color = if (recipe.name != null) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )

                val facts = listOfNotNull(recipe.area, recipe.category) + recipe.tags
                if (facts.isEmpty()) {
                    Text(
                        text = "No cuisine or category yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        facts.distinct().forEachIndexed { index, fact ->
                            FactPill(text = fact, emphasized = index < 2 && fact in listOf(recipe.area, recipe.category))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FactPill(text: String, emphasized: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (emphasized) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (emphasized) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@Composable
internal fun FallbackText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
    )
}

internal fun LazyListScope.section(title: String, trailing: String? = null) {
    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            if (trailing != null) {
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun IngredientRow(ingredient: Ingredient, showDivider: Boolean) {
    Column(Modifier.padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = ingredient.name.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            if (ingredient.measure.isNotBlank()) {
                Text(
                    text = ingredient.measure,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(start = 16.dp),
                )
            }
        }
        if (showDivider) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun StepRow(number: Int, text: String) {
    Row(Modifier.padding(horizontal = 24.dp, vertical = 10.dp)) {
        Text(
            text = number.toString(),
            style = StepNumberStyle,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(40.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
    }
}
