package com.kelompok.digitalsafe.data.repository

import com.kelompok.digitalsafe.data.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository {

    suspend fun signUp(email: String, password: String, fullName: String) {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
            data = buildJsonObject { put("full_name", fullName) }
        }
        // Jika konfirmasi email nonaktif, sesi sudah terbentuk.
        // Jika belum, lakukan login manual sebagai pengaman.
        if (supabase.auth.currentSessionOrNull() == null) {
            signIn(email, password)
        }
    }

    suspend fun signIn(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signOut() {
        supabase.auth.signOut()
    }

    // Dipakai saat aplikasi dibuka: apakah sudah ada sesi login?
    suspend fun hasSession(): Boolean {
        supabase.auth.awaitInitialization()
        return supabase.auth.currentSessionOrNull() != null
    }

    fun currentUserId(): String? = supabase.auth.currentUserOrNull()?.id
}
