package com.kelompok.digitalsafe.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

// ===== Profil =====
@Serializable
data class Profile(
    val id: String,
    @SerialName("full_name") val fullName: String? = null,
    val email: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_admin") val isAdmin: Boolean = false
)

// ===== Materi (Anggota 1) =====
@Serializable
data class Category(
    val id: Long,
    @SerialName("category_name") val categoryName: String,
    val description: String? = null
)

@Serializable
data class EducationalContent(
    val id: String,
    @SerialName("category_id") val categoryId: Long? = null,
    val title: String,
    val content: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class ContentUpdate(
    @SerialName("category_id") val categoryId: Long,
    val title: String,
    val content: String,
    @SerialName("image_url") val imageUrl: String? = null
)

// Dipakai saat INSERT materi baru (tanpa id dan created_at)
@Serializable
data class NewContent(
    @SerialName("category_id") val categoryId: Long,
    val title: String,
    val content: String,
    @SerialName("image_url") val imageUrl: String? = null
)

// ===== Kuis (Anggota 2) =====
@Serializable
data class Quiz(
    val id: String,
    @SerialName("category_id") val categoryId: Long? = null,
    val title: String,
    val description: String? = null
)

@Serializable
data class QuizQuestion(
    val id: String,
    @SerialName("quiz_id") val quizId: String,
    val question: String,
    @SerialName("option_a") val optionA: String? = null,
    @SerialName("option_b") val optionB: String? = null,
    @SerialName("option_c") val optionC: String? = null,
    @SerialName("option_d") val optionD: String? = null,
    @SerialName("correct_answer") val correctAnswer: String,
    val explanation: String? = null
)

@Serializable
data class NewQuizAttempt(
    @SerialName("quiz_id") val quizId: String,
    val score: Int
)

@Serializable
data class QuizTitle(val title: String)

// Riwayat pengerjaan + judul kuis (hasil join)
@Serializable
data class QuizAttemptHistory(
    val id: String,
    val score: Int,
    @SerialName("completed_at") val completedAt: String? = null,
    val quizzes: QuizTitle? = null
)
// ===== Kuis: dipakai admin =====
@Serializable
data class NewQuiz(
    val id: String,
    @SerialName("category_id") val categoryId: Long,
    val title: String,
    val description: String
)

@Serializable
data class QuizUpdate(
    @SerialName("category_id") val categoryId: Long,
    val title: String,
    val description: String
)

@Serializable
data class NewQuizQuestion(
    @SerialName("quiz_id") val quizId: String,
    val question: String,
    @SerialName("option_a") val optionA: String,
    @SerialName("option_b") val optionB: String,
    @SerialName("option_c") val optionC: String,
    @SerialName("option_d") val optionD: String,
    @SerialName("correct_answer") val correctAnswer: String,
    val explanation: String
)


// ===== Bookmark (Anggota 3) =====
@Serializable
data class NewBookmark(
    @SerialName("content_id") val contentId: String
)

@Serializable
data class BookmarkRef(val id: String)

// Bookmark + materinya (hasil join)
@Serializable
data class BookmarkWithContent(
    val id: String,
    @SerialName("content_id") val contentId: String,
    @SerialName("educational_contents") val content: EducationalContent? = null
)

// ===== Cek Keamanan (Anggota 4) =====
@Serializable
data class ChecklistItem(
    val id: Long,
    val question: String,
    val recommendation: String? = null,
    val category: String? = null
)

@Serializable
data class NewAssessment(
    val score: Int,
    @SerialName("risk_level") val riskLevel: String,
    val answers: JsonObject
)

@Serializable
data class SecurityAssessment(
    val id: String,
    val score: Int,
    @SerialName("risk_level") val riskLevel: String,
    @SerialName("created_at") val createdAt: String? = null
)
// Dipakai admin saat tambah/ubah pertanyaan checklist
@Serializable
data class ChecklistInput(
    val question: String,
    val recommendation: String,
    val category: String
)
