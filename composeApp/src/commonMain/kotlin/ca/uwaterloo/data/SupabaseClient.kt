package ca.uwaterloo.data


import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://xthwkzgvvawwzaaskzlc.supabase.co",
        supabaseKey = "sb_publishable_5q_1dQ8ttqKa_e7EXILFrg_DXwYTB8W"
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
    }
}

