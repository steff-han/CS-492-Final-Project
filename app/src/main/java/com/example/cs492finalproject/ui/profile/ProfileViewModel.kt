package com.example.cs492finalproject.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cs492finalproject.data.AuthRepository
import com.example.cs492finalproject.data.ProfileRepository
import com.example.cs492finalproject.data.SavedRecipesRepository
import com.example.cs492finalproject.data.attempt
import com.example.cs492finalproject.data.model.AuthState
import com.example.cs492finalproject.data.model.CurrentUser
import com.example.cs492finalproject.data.model.SavedRecipe
import com.example.cs492finalproject.data.userMessage
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { SignIn, SignUp }

enum class ProfileTab { Favorites, Liked }

data class AuthFormState(
    val mode: AuthMode = AuthMode.SignIn,
    val email: String = "",
    val password: String = "",
    val username: String = "",
    val isWorking: Boolean = false,
    val error: String? = null,
    val message: String? = null,
)

data class ProfileUiState(
    val auth: AuthState = AuthState.Loading,
    val username: String? = null,
    val isEditingUsername: Boolean = false,
    val usernameDraft: String = "",
    val isSavingUsername: Boolean = false,
    val favorites: List<SavedRecipe> = emptyList(),
    val liked: List<SavedRecipe> = emptyList(),
    val selectedTab: ProfileTab = ProfileTab.Favorites,
    val isLoadingLists: Boolean = false,
    val error: String? = null,
    val form: AuthFormState = AuthFormState(),
) {
    val user: CurrentUser? get() = (auth as? AuthState.SignedIn)?.user
    val visibleRecipes: List<SavedRecipe> get() = if (selectedTab == ProfileTab.Favorites) favorites else liked
}

sealed interface ProfileEvent {
    data class EmailChanged(val value: String) : ProfileEvent
    data class PasswordChanged(val value: String) : ProfileEvent
    data class UsernameChanged(val value: String) : ProfileEvent
    data class ModeChanged(val mode: AuthMode) : ProfileEvent
    data object SubmitAuth : ProfileEvent
    data object SignOut : ProfileEvent
    data object EditUsername : ProfileEvent
    data class UsernameDraftChanged(val value: String) : ProfileEvent
    data object SaveUsername : ProfileEvent
    data object CancelUsername : ProfileEvent
    data class TabSelected(val tab: ProfileTab) : ProfileEvent
    data object Refresh : ProfileEvent
}

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val savedRecipesRepository: SavedRecipesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.authState.collect { auth ->
                _uiState.update {
                    it.copy(
                        auth = auth,
                        username = null,
                        favorites = emptyList(),
                        liked = emptyList(),
                        isEditingUsername = false,
                        error = null,
                    )
                }
                if (auth is AuthState.SignedIn) {
                    _uiState.update { it.copy(form = AuthFormState()) }
                    loadAccount(auth.user.id)
                }
            }
        }
    }

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.EmailChanged -> updateForm { it.copy(email = event.value.trim(), error = null) }
            is ProfileEvent.PasswordChanged -> updateForm { it.copy(password = event.value, error = null) }
            is ProfileEvent.UsernameChanged -> updateForm { it.copy(username = event.value, error = null) }
            is ProfileEvent.ModeChanged -> updateForm { it.copy(mode = event.mode, error = null, message = null) }
            ProfileEvent.SubmitAuth -> submitAuth()
            ProfileEvent.SignOut -> viewModelScope.launch { attempt { authRepository.signOut() } }
            ProfileEvent.EditUsername -> _uiState.update {
                it.copy(isEditingUsername = true, usernameDraft = it.username.orEmpty(), error = null)
            }
            is ProfileEvent.UsernameDraftChanged -> _uiState.update { it.copy(usernameDraft = event.value.take(30)) }
            ProfileEvent.SaveUsername -> saveUsername()
            ProfileEvent.CancelUsername -> _uiState.update { it.copy(isEditingUsername = false) }
            is ProfileEvent.TabSelected -> _uiState.update { it.copy(selectedTab = event.tab) }
            ProfileEvent.Refresh -> _uiState.value.user?.let { loadAccount(it.id) }
        }
    }

    private fun updateForm(transform: (AuthFormState) -> AuthFormState) {
        _uiState.update { it.copy(form = transform(it.form)) }
    }

    private fun submitAuth() {
        val form = _uiState.value.form
        val problem = when {
            !form.email.contains('@') -> "Enter a valid email address."
            form.password.length < 6 -> "Passwords need at least 6 characters."
            form.mode == AuthMode.SignUp && form.username.trim().length < 2 -> "Usernames need at least 2 characters."
            else -> null
        }
        if (problem != null) {
            updateForm { it.copy(error = problem) }
            return
        }

        updateForm { it.copy(isWorking = true, error = null, message = null) }
        viewModelScope.launch {
            when (form.mode) {
                AuthMode.SignIn -> attempt { authRepository.signIn(form.email, form.password) }
                    .onSuccess { updateForm { it.copy(isWorking = false) } }
                    .onFailure { e ->
                        updateForm { it.copy(isWorking = false, error = e.userMessage("Couldn't sign in. Check your connection and try again.")) }
                    }
                AuthMode.SignUp -> attempt { authRepository.signUp(form.email, form.password, form.username.trim()) }
                    .onSuccess { signedIn ->
                        updateForm {
                            if (signedIn) {
                                it.copy(isWorking = false)
                            } else {
                                it.copy(
                                    isWorking = false,
                                    mode = AuthMode.SignIn,
                                    password = "",
                                    message = "Account created. Confirm your email from the link we sent, then sign in.",
                                )
                            }
                        }
                    }
                    .onFailure { e ->
                        updateForm { it.copy(isWorking = false, error = e.userMessage("Couldn't create your account. Try again.")) }
                    }
            }
        }
    }

    private fun loadAccount(userId: String) {
        _uiState.update { it.copy(isLoadingLists = true, error = null) }
        viewModelScope.launch {
            attempt {
                val profile = async { profileRepository.getProfile(userId) }
                val favorites = async { savedRecipesRepository.getFavorites(userId) }
                val liked = async { savedRecipesRepository.getLiked(userId) }
                Triple(profile.await(), favorites.await(), liked.await())
            }.onSuccess { (profile, favorites, liked) ->
                _uiState.update {
                    it.copy(username = profile?.username, favorites = favorites, liked = liked, isLoadingLists = false)
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isLoadingLists = false, error = e.userMessage("Couldn't load your profile. Check your connection and try again."))
                }
            }
        }
    }

    private fun saveUsername() {
        val state = _uiState.value
        val user = state.user ?: return
        val username = state.usernameDraft.trim()
        if (username.length < 2) {
            _uiState.update { it.copy(error = "Usernames need at least 2 characters.") }
            return
        }
        _uiState.update { it.copy(isSavingUsername = true, error = null) }
        viewModelScope.launch {
            attempt { profileRepository.updateUsername(user.id, username) }
                .onSuccess {
                    _uiState.update { it.copy(username = username, isEditingUsername = false, isSavingUsername = false) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isSavingUsername = false, error = e.userMessage("Couldn't save your username. Try again.")) }
                }
        }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository = AuthRepository(),
            profileRepository: ProfileRepository = ProfileRepository(),
            savedRecipesRepository: SavedRecipesRepository = SavedRecipesRepository(),
        ) = viewModelFactory {
            initializer { ProfileViewModel(authRepository, profileRepository, savedRecipesRepository) }
        }
    }
}
