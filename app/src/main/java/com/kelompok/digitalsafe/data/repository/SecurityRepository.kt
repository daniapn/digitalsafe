package com.kelompok.digitalsafe.data.repository

import com.kelompok.digitalsafe.data.model.ChecklistInput
import com.kelompok.digitalsafe.data.model.ChecklistItem
import com.kelompok.digitalsafe.data.model.NewAssessment
import com.kelompok.digitalsafe.data.model.SecurityAssessment
import com.kelompok.digitalsafe.data.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.JsonObject

class SecurityRepository {

    suspend fun getItems(): List<ChecklistItem> =
        supabase.from("security_checklist_items")
            .select { order("id", Order.ASCENDING) }
            .decodeList<ChecklistItem>()

    suspend fun saveAssessment(score: Int, riskLevel: String, answers: JsonObject) {
        supabase.from("security_assessments").insert(
            NewAssessment(score = score, riskLevel = riskLevel, answers = answers)
        )
    }

    suspend fun getHistory(): List<SecurityAssessment> {
        val uid = supabase.auth.currentUserOrNull()?.id ?: return emptyList()
        return supabase.from("security_assessments")
            .select(Columns.raw("id, score, risk_level, created_at")) {
                filter { eq("user_id", uid) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<SecurityAssessment>()
    }

    // ===== Khusus admin =====

    suspend fun addItem(input: ChecklistInput) {
        supabase.from("security_checklist_items").insert(input)
    }

    suspend fun updateItem(id: Long, input: ChecklistInput) {
        supabase.from("security_checklist_items").update(input) {
            filter { eq("id", id) }
        }
    }

    suspend fun deleteItem(id: Long) {
        supabase.from("security_checklist_items").delete {
            filter { eq("id", id) }
        }
    }
}
