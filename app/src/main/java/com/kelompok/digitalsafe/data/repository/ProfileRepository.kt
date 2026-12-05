package com.kelompok.digitalsafe.data.repository

import com.kelompok.digitalsafe.data.model.Profile
import com.kelompok.digitalsafe.data.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.util.UUID

class ProfileRepository {

    suspend fun getMyProfile(): Profile? {
        val uid = supabase.auth.currentUserOrNull()?.id ?: return null
        return supabase.from("profiles")
            .select { filter { eq("id", uid) } }
            .decodeSingleOrNull<Profile>()
    }

    suspend fun isAdmin(): Boolean = getMyProfile()?.isAdmin == true

    // Upload foto profil ke bucket "avatars", lalu simpan URL-nya di profiles
    suspend fun uploadAvatar(bytes: ByteArray): String {
        val uid = supabase.auth.currentUserOrNull()?.id ?: error("Belum login")
        val bucket = supabase.storage.from("avatars")
        val path = "$uid/${UUID.randomUUID()}.jpg"
        bucket.upload(path, bytes) { contentType = ContentType.Image.JPEG }
        val url = bucket.publicUrl(path)
        supabase.from("profiles").update({ set("avatar_url", url) }) {
            filter { eq("id", uid) }
        }
        return url
    }
    // UPDATE: ubah nama lengkap
    suspend fun updateFullName(name: String) {
        val uid = supabase.auth.currentUserOrNull()?.id ?: error("Belum login")
        supabase.from("profiles").update({ set("full_name", name) }) {
            filter { eq("id", uid) }
        }
    }

}
