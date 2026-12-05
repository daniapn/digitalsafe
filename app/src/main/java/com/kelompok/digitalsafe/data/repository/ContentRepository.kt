package com.kelompok.digitalsafe.data.repository

import com.kelompok.digitalsafe.data.model.Category
import com.kelompok.digitalsafe.data.model.EducationalContent
import com.kelompok.digitalsafe.data.model.NewContent
import com.kelompok.digitalsafe.data.supabase
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.util.UUID

class ContentRepository {

    // READ: semua kategori
    suspend fun getCategories(): List<Category> =
        supabase.from("categories")
            .select { order("id", Order.ASCENDING) }
            .decodeList<Category>()

    // READ: daftar materi, boleh difilter kategori dan dibatasi jumlahnya
    suspend fun getContents(categoryId: Long? = null, limit: Long? = null): List<EducationalContent> =
        supabase.from("educational_contents")
            .select {
                filter { if (categoryId != null) eq("category_id", categoryId) }
                order("created_at", Order.DESCENDING)
                if (limit != null) limit(limit)
            }
            .decodeList<EducationalContent>()

    // READ: satu materi berdasarkan id
    suspend fun getContent(id: String): EducationalContent =
        supabase.from("educational_contents")
            .select { filter { eq("id", id) } }
            .decodeSingle<EducationalContent>()

    // UPLOAD: simpan gambar ke bucket dan kembalikan URL publiknya
    suspend fun uploadImage(bytes: ByteArray): String {
        val bucket = supabase.storage.from("educational-images")
        val path = "contents/${UUID.randomUUID()}.jpg"
        bucket.upload(path, bytes) { contentType = ContentType.Image.JPEG }
        return bucket.publicUrl(path)
    }

    // CREATE: tambah materi baru (hanya admin yang lolos RLS)
    suspend fun addContent(newContent: NewContent) {
        supabase.from("educational_contents").insert(newContent)
    }
}
