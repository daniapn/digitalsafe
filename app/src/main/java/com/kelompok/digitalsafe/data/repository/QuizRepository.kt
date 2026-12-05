package com.kelompok.digitalsafe.data.repository

import com.kelompok.digitalsafe.data.model.NewQuiz
import com.kelompok.digitalsafe.data.model.NewQuizAttempt
import com.kelompok.digitalsafe.data.model.NewQuizQuestion
import com.kelompok.digitalsafe.data.model.Quiz
import com.kelompok.digitalsafe.data.model.QuizAttemptHistory
import com.kelompok.digitalsafe.data.model.QuizQuestion
import com.kelompok.digitalsafe.data.model.QuizUpdate
import com.kelompok.digitalsafe.data.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class QuizRepository {

    suspend fun getQuizzes(): List<Quiz> =
        supabase.from("quizzes")
            .select { order("title", Order.ASCENDING) }
            .decodeList<Quiz>()

    suspend fun getQuiz(id: String): Quiz =
        supabase.from("quizzes")
            .select { filter { eq("id", id) } }
            .decodeSingle<Quiz>()

    suspend fun getQuestions(quizId: String): List<QuizQuestion> =
        supabase.from("quiz_questions")
            .select { filter { eq("quiz_id", quizId) } }
            .decodeList<QuizQuestion>()

    suspend fun saveAttempt(quizId: String, score: Int) {
        supabase.from("quiz_attempts").insert(NewQuizAttempt(quizId = quizId, score = score))
    }

    suspend fun getHistory(): List<QuizAttemptHistory> {
        val uid = supabase.auth.currentUserOrNull()?.id ?: return emptyList()
        return supabase.from("quiz_attempts")
            .select(Columns.raw("id, score, completed_at, quizzes(title)")) {
                filter { eq("user_id", uid) }
                order("completed_at", Order.DESCENDING)
            }
            .decodeList<QuizAttemptHistory>()
    }

    // ===== Khusus admin =====

    // CREATE: kuis baru + semua soalnya
    suspend fun createQuiz(quiz: NewQuiz, questions: List<NewQuizQuestion>) {
        supabase.from("quizzes").insert(quiz)
        if (questions.isNotEmpty()) {
            supabase.from("quiz_questions").insert(questions)
        }
    }

    // UPDATE: ubah kuis, hapus soal lama, masukkan soal dari form
    suspend fun updateQuiz(id: String, quiz: QuizUpdate, questions: List<NewQuizQuestion>) {
        supabase.from("quizzes").update(quiz) { filter { eq("id", id) } }
        supabase.from("quiz_questions").delete { filter { eq("quiz_id", id) } }
        if (questions.isNotEmpty()) {
            supabase.from("quiz_questions").insert(questions)
        }
    }

    // DELETE: soal dan riwayat ikut terhapus (ON DELETE CASCADE)
    suspend fun deleteQuiz(id: String) {
        supabase.from("quizzes").delete { filter { eq("id", id) } }
    }
}

