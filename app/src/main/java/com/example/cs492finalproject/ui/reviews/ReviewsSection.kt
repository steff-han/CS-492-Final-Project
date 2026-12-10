package com.example.cs492finalproject.ui.reviews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.cs492finalproject.data.model.Review
import com.example.cs492finalproject.ui.components.LoadingView
import com.example.cs492finalproject.ui.components.MessageView
import com.example.cs492finalproject.ui.recipe.FallbackText
import com.example.cs492finalproject.ui.recipe.section
import java.text.SimpleDateFormat
import java.util.Locale

fun LazyListScope.reviewsSection(
    state: ReviewsUiState,
    onEvent: (ReviewsEvent) -> Unit,
    onSignInClick: () -> Unit,
) {
    section(title = "Reviews", trailing = state.summary())

    when {
        state.isLoading -> item(key = "reviews-loading") { LoadingView() }
        state.loadError != null -> item(key = "reviews-error") {
            MessageView(
                message = state.loadError,
                actionLabel = "Try again",
                onAction = { onEvent(ReviewsEvent.Retry) },
            )
        }
        else -> {
            item(key = "review-composer") {
                ReviewComposer(state = state, onEvent = onEvent, onSignInClick = onSignInClick)
            }
            if (state.reviews.isEmpty()) {
                item(key = "reviews-empty") { FallbackText("No reviews yet. Be the first to say how it turned out.") }
            }
            items(state.otherReviews, key = { it.id }) { review -> ReviewCard(review) }
        }
    }
}

private fun ReviewsUiState.summary(): String? {
    val average = averageRating ?: return null
    val count = reviews.size
    return "%.1f from %d %s".format(average, count, if (count == 1) "review" else "reviews")
}

@Composable
private fun ReviewComposer(
    state: ReviewsUiState,
    onEvent: (ReviewsEvent) -> Unit,
    onSignInClick: () -> Unit,
) {
    val mine = state.myReview
    when {
        state.currentUser == null -> ComposerCard {
            Text("Cooked this one?", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Sign in to rate it and share how it went.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onSignInClick, modifier = Modifier.padding(top = 4.dp)) {
                Text("Sign in to write a review")
            }
        }

        state.showForm -> ComposerCard {
            Text(
                text = if (mine == null) "Write a review" else "Edit your review",
                style = MaterialTheme.typography.titleMedium,
            )
            StarRatingInput(
                rating = state.draftRating,
                onRatingChange = { onEvent(ReviewsEvent.RatingChanged(it)) },
                enabled = !state.isSaving,
            )
            OutlinedTextField(
                value = state.draftBody,
                onValueChange = { onEvent(ReviewsEvent.BodyChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("How did it turn out? Any changes you made?") },
                minLines = 3,
                enabled = !state.isSaving,
                supportingText = {
                    Text("${state.draftBody.length} / ${ReviewsViewModel.MAX_BODY_LENGTH}")
                },
            )
            state.saveError?.let { ErrorText(it) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (mine != null) {
                    TextButton(onClick = { onEvent(ReviewsEvent.CancelEdit) }, enabled = !state.isSaving) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Button(onClick = { onEvent(ReviewsEvent.Submit) }, enabled = !state.isSaving) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text(if (mine == null) "Post review" else "Save changes")
                    }
                }
            }
        }

        mine != null -> ComposerCard {
            Text("Your review", style = MaterialTheme.typography.titleMedium)
            StarRow(rating = mine.rating)
            mine.body?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
            Text(
                text = formatDate(mine.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.saveError?.let { ErrorText(it) }
            Row {
                TextButton(onClick = { onEvent(ReviewsEvent.EditMine) }, enabled = !state.isSaving) { Text("Edit") }
                TextButton(onClick = { onEvent(ReviewsEvent.DeleteMine) }, enabled = !state.isSaving) { Text("Delete") }
            }
        }
    }
}

@Composable
private fun ComposerCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = review.author?.username ?: "A home cook",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatDate(review.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StarRow(rating = review.rating)
        review.body?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
    }
}

@Composable
private fun StarRatingInput(rating: Int, onRatingChange: (Int) -> Unit, enabled: Boolean) {
    Row {
        for (value in 1..5) {
            IconButton(onClick = { onRatingChange(value) }, enabled = enabled) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Rate $value out of 5",
                    tint = starColor(filled = value <= rating),
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

@Composable
private fun StarRow(rating: Int, size: Dp = 18.dp) {
    Row(Modifier.semantics { contentDescription = "Rated $rating out of 5" }) {
        for (value in 1..5) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = starColor(filled = value <= rating),
                modifier = Modifier.size(size),
            )
        }
    }
}

@Composable
private fun starColor(filled: Boolean) =
    if (filled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant

@Composable
private fun ErrorText(message: String) {
    Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
}

private val isoDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)

private fun formatDate(timestamp: String): String =
    runCatching {
        val date = isoDate.parse(timestamp.take(10)) ?: return timestamp
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(date)
    }.getOrDefault(timestamp.take(10))
