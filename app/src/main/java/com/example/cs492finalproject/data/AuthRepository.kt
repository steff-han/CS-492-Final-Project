package com.example.cs492finalproject.data

import com.example.cs492finalproject.data.model.AuthState
import com.example.cs492finalproject.data.model.CurrentUser
import com.example.cs492finalproject.data.supabase.Supabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository(private val supabase: SupabaseClient = Supabase.client) {

    val authState: Flow<AuthState> = supabase.auth.sessionStatus
        .map { status ->
            when (status) {
                is SessionStatus.Authenticated -> status.session.user
                    ?.let { AuthState.SignedIn(CurrentUser(id = it.id, email = it.email)) }
                    ?: AuthState.SignedOut
                is SessionStatus.Initializing -> AuthState.Loading
                else -> AuthState.SignedOut
            }
        }
        .distinctUntilChanged()

    suspend fun signIn(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signUp(email: String, password: String, username: String): Boolean {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
            data = buildJsonObject { put("username", username) }
        }
        return supabase.auth.currentSessionOrNull() != null
    }

    suspend fun signOut() = supabase.auth.signOut()
}
