package com.example.cs492finalproject.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cs492finalproject.data.model.AuthState
import com.example.cs492finalproject.data.model.CurrentUser
import com.example.cs492finalproject.ui.components.LoadingView
import com.example.cs492finalproject.ui.components.MessageView
import com.example.cs492finalproject.ui.components.RecyclerViewList

@Composable
fun ProfileScreen(
    onBack: (() -> Unit)?,
    onRecipeClick: (String) -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.factory()),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(ProfileEvent.Refresh)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            } else {
                Spacer(Modifier.width(16.dp))
            }
            Text("Profile", style = MaterialTheme.typography.titleLarge)
        }

        when (val auth = state.auth) {
            AuthState.Loading -> LoadingView()
            AuthState.SignedOut -> AuthForm(form = state.form, onEvent = viewModel::onEvent)
            is AuthState.SignedIn -> SignedInContent(
                user = auth.user,
                state = state,
                onEvent = viewModel::onEvent,
                onRecipeClick = onRecipeClick,
            )
        }
    }
}

@Composable
private fun AuthForm(form: AuthFormState, onEvent: (ProfileEvent) -> Unit) {
    val signingUp = form.mode == AuthMode.SignUp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (signingUp) "Create your account" else "Welcome back",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Sign in to review, like and save recipes.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))

        if (signingUp) {
            OutlinedTextField(
                value = form.username,
                onValueChange = { onEvent(ProfileEvent.UsernameChanged(it)) },
                label = { Text("Username") },
                supportingText = { Text("Shown next to your reviews") },
                singleLine = true,
                enabled = !form.isWorking,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        OutlinedTextField(
            value = form.email,
            onValueChange = { onEvent(ProfileEvent.EmailChanged(it)) },
            label = { Text("Email") },
            singleLine = true,
            enabled = !form.isWorking,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.password,
            onValueChange = { onEvent(ProfileEvent.PasswordChanged(it)) },
            label = { Text("Password") },
            singleLine = true,
            enabled = !form.isWorking,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )

        form.error?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
        form.message?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }

        Button(
            onClick = { onEvent(ProfileEvent.SubmitAuth) },
            enabled = !form.isWorking,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (form.isWorking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text(if (signingUp) "Create account" else "Sign in")
            }
        }
        TextButton(
            onClick = { onEvent(ProfileEvent.ModeChanged(if (signingUp) AuthMode.SignIn else AuthMode.SignUp)) },
            enabled = !form.isWorking,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (signingUp) "Already have an account? Sign in" else "New here? Create an account")
        }
    }
}

@Composable
private fun SignedInContent(
    user: CurrentUser,
    state: ProfileUiState,
    onEvent: (ProfileEvent) -> Unit,
    onRecipeClick: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        AccountHeader(user = user, state = state, onEvent = onEvent)

        PrimaryTabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(top = 8.dp),
        ) {
            ProfileTab.entries.forEach { tab ->
                val count = if (tab == ProfileTab.Favorites) state.favorites.size else state.liked.size
                Tab(
                    selected = state.selectedTab == tab,
                    onClick = { onEvent(ProfileEvent.TabSelected(tab)) },
                    text = { Text(if (tab == ProfileTab.Favorites) "Favorites ($count)" else "Liked ($count)") },
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                state.isLoadingLists && state.visibleRecipes.isEmpty() -> LoadingView()
                state.error != null && state.visibleRecipes.isEmpty() && !state.isEditingUsername -> MessageView(
                    message = state.error,
                    actionLabel = "Try again",
                    onAction = { onEvent(ProfileEvent.Refresh) },
                )
                state.visibleRecipes.isEmpty() -> MessageView(
                    message = if (state.selectedTab == ProfileTab.Favorites) {
                        "Tap Favorite on a recipe to keep it here."
                    } else {
                        "Recipes you like will show up here."
                    },
                )
                else -> SavedRecipeList(state = state, onRecipeClick = onRecipeClick)
            }
        }
    }
}

@Composable
private fun AccountHeader(user: CurrentUser, state: ProfileUiState, onEvent: (ProfileEvent) -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val initial = (state.username ?: user.email)?.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Column(Modifier.padding(start = 16.dp)) {
                Text(
                    text = state.username ?: "No username yet",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (state.username != null) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                user.email?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (state.isEditingUsername) {
            OutlinedTextField(
                value = state.usernameDraft,
                onValueChange = { onEvent(ProfileEvent.UsernameDraftChanged(it)) },
                label = { Text("Username") },
                singleLine = true,
                enabled = !state.isSavingUsername,
                modifier = Modifier.fillMaxWidth(),
            )
            state.error?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onEvent(ProfileEvent.CancelUsername) }, enabled = !state.isSavingUsername) {
                    Text("Cancel")
                }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { onEvent(ProfileEvent.SaveUsername) }, enabled = !state.isSavingUsername) {
                    Text("Save username")
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onEvent(ProfileEvent.EditUsername) }) { Text("Edit username") }
                TextButton(onClick = { onEvent(ProfileEvent.SignOut) }) { Text("Sign out") }
            }
        }
    }
}

@Composable
private fun SavedRecipeList(state: ProfileUiState, onRecipeClick: (String) -> Unit) {
    val currentOnRecipeClick by rememberUpdatedState(onRecipeClick)
    val adapter = remember { SavedRecipeAdapter(onClick = { currentOnRecipeClick(it.recipeId) }) }
    val colors = SavedRecipeRowColors(
        title = MaterialTheme.colorScheme.onSurface.toArgb(),
        subtitle = MaterialTheme.colorScheme.onSurfaceVariant.toArgb(),
    )
    val recipes = state.visibleRecipes
    val savedLabel = if (state.selectedTab == ProfileTab.Favorites) "Saved" else "Liked"

    SideEffect {
        adapter.colors = colors
        adapter.savedLabel = savedLabel
        adapter.submitList(recipes)
    }

    RecyclerViewList(
        adapter = adapter,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    )
}
