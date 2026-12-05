package com.kelompok.digitalsafe.data.repository

import com.kelompok.digitalsafe.data.model.NewQuizAttempt
import com.kelompok.digitalsafe.data.model.Quiz
import com.kelompok.digitalsafe.data.model.QuizAttemptHistory
import com.kelompok.digitalsafe.data.model.QuizQuestion
import com.kelompok.digitalsafe.data.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class QuizRepository {

    // READ: daftar kuis
    suspend fun getQuizzes(): List<Quiz> =
        supabase.from("quizzes")
            .select { order("title", Order.ASCENDING) }
            .decodeList<Quiz>()

    // READ: soal milik satu kuis
    suspend fun getQuestions(quizId: String): List<QuizQuestion> =
        supabase.from("quiz_questions")
            .select { filter { eq("quiz_id", quizId) } }
            .decodeList<QuizQuestion>()

    // CREATE: simpan hasil pengerjaan (user_id diisi otomatis oleh database)
    suspend fun saveAttempt(quizId: String, score: Int) {
        supabase.from("quiz_attempts").insert(NewQuizAttempt(quizId = quizId, score = score))
    }

    // READ: riwayat milik user yang sedang login, beserta judul kuis (join)
    suspend fun getHistory(): List<QuizAttemptHistory> {
        val uid = supabase.auth.currentUserOrNull()?.id ?: return emptyList()
        return supabase.from("quiz_attempts")
            .select(Columns.raw("id, score, completed_at, quizzes(title)")) {
                filter { eq("user_id", uid) }
                order("completed_at", Order.DESCENDING)
            }
            .decodeList<QuizAttemptHistory>()
    }
}
