package com.kelompok.digitalsafe.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

val supabase = createSupabaseClient(
    supabaseUrl = "https://zgbjkdonlxmunwnfrdxf.supabase.co",
    supabaseKey = "sb_publishable_5b23meguDTADSnD-nvbQxQ_LxNNGug9"
) {
    install(Auth)
    install(Postgrest)
    install(Storage)
}
