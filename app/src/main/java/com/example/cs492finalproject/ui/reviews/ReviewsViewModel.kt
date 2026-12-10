package com.example.cs492finalproject.ui.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cs492finalproject.data.AuthRepository
import com.example.cs492finalproject.data.ReviewRepository
import com.example.cs492finalproject.data.attempt
import com.example.cs492finalproject.data.model.AuthState
import com.example.cs492finalproject.data.model.CurrentUser
import com.example.cs492finalproject.data.model.Review
import com.example.cs492finalproject.data.userMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewsUiState(
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val currentUser: CurrentUser? = null,
    val draftRating: Int = 0,
    val draftBody: String = "",
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: String? = null,
) {
    val myReview: Review? get() = currentUser?.let { user -> reviews.firstOrNull { it.userId == user.id } }
    val otherReviews: List<Review> get() = reviews.filter { it.userId != currentUser?.id }
    val averageRating: Double? get() = reviews.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()
    val showForm: Boolean get() = currentUser != null && (myReview == null || isEditing)
}

sealed interface ReviewsEvent {
    data class RatingChanged(val rating: Int) : ReviewsEvent
    data class BodyChanged(val body: String) : ReviewsEvent
    data object Submit : ReviewsEvent
    data object EditMine : ReviewsEvent
    data object CancelEdit : ReviewsEvent
    data object DeleteMine : ReviewsEvent
    data object Retry : ReviewsEvent
}

class ReviewsViewModel(
    private val recipeId: String,
    private val reviewRepository: ReviewRepository,
    authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewsUiState())
    val uiState: StateFlow<ReviewsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.authState.collect { auth ->
                val user = (auth as? AuthState.SignedIn)?.user
                _uiState.update { it.copy(currentUser = user, isEditing = false, saveError = null) }
            }
        }
        load()
    }

    fun onEvent(event: ReviewsEvent) {
        when (event) {
            is ReviewsEvent.RatingChanged -> _uiState.update { it.copy(draftRating = event.rating, saveError = null) }
            is ReviewsEvent.BodyChanged -> _uiState.update { it.copy(draftBody = event.body.take(MAX_BODY_LENGTH)) }
            ReviewsEvent.Submit -> submit()
            ReviewsEvent.EditMine -> _uiState.update { state ->
                state.copy(
                    isEditing = true,
                    draftRating = state.myReview?.rating ?: 0,
                    draftBody = state.myReview?.body.orEmpty(),
                    saveError = null,
                )
            }
            ReviewsEvent.CancelEdit -> _uiState.update { it.copy(isEditing = false, saveError = null) }
            ReviewsEvent.DeleteMine -> deleteMine()
            ReviewsEvent.Retry -> load()
        }
    }

    private fun load() {
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            attempt { reviewRepository.getReviews(recipeId) }
                .onSuccess { reviews -> _uiState.update { it.copy(reviews = reviews, isLoading = false) } }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, loadError = e.userMessage("Couldn't load reviews. Check your connection and try again."))
                    }
                }
        }
    }

    private fun submit() {
        val state = _uiState.value
        val user = state.currentUser ?: return
        if (state.draftRating !in 1..5) {
            _uiState.update { it.copy(saveError = "Pick a star rating before posting.") }
            return
        }
        _uiState.update { it.copy(isSaving = true, saveError = null) }
        viewModelScope.launch {
            attempt {
                reviewRepository.saveReview(
                    recipeId = recipeId,
                    userId = user.id,
                    rating = state.draftRating,
                    body = state.draftBody.trim().takeIf { it.isNotEmpty() },
                )
            }.onSuccess { saved ->
                _uiState.update {
                    it.copy(
                        reviews = listOf(saved) + it.reviews.filter { review -> review.id != saved.id && review.userId != saved.userId },
                        isSaving = false,
                        isEditing = false,
                        draftRating = 0,
                        draftBody = "",
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isSaving = false, saveError = e.userMessage("Couldn't post your review. Try again.")) }
            }
        }
    }

    private fun deleteMine() {
        val mine = _uiState.value.myReview ?: return
        _uiState.update { it.copy(isSaving = true, saveError = null) }
        viewModelScope.launch {
            attempt { reviewRepository.deleteReview(mine.id) }
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(reviews = state.reviews.filter { it.id != mine.id }, isSaving = false, isEditing = false)
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isSaving = false, saveError = e.userMessage("Couldn't delete your review. Try again.")) }
                }
        }
    }

    companion object {
        const val MAX_BODY_LENGTH = 2000

        fun factory(
            recipeId: String,
            reviewRepository: ReviewRepository = ReviewRepository(),
            authRepository: AuthRepository = AuthRepository(),
        ) = viewModelFactory {
            initializer { ReviewsViewModel(recipeId, reviewRepository, authRepository) }
        }
    }
}
