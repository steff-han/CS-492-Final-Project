package com.example.cs492finalproject.data

import com.example.cs492finalproject.data.model.Profile
import com.example.cs492finalproject.data.supabase.Supabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest

class ProfileRepository(private val supabase: SupabaseClient = Supabase.client) {

    private val profiles get() = supabase.postgrest.from("profiles")

    suspend fun getProfile(userId: String): Profile? =
        profiles.select { filter { eq("id", userId) } }.decodeSingleOrNull()

    suspend fun updateUsername(userId: String, username: String) {
        profiles.update({ set("username", username) }) { filter { eq("id", userId) } }
    }
}
