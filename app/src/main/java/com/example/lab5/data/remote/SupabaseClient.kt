package com.example.lab5.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.auth.Auth

val supabase = createSupabaseClient(
    supabaseUrl = "https://SEU_PROJECT_URL.supabase.co",
    supabaseKey = "SEU_ANON_KEY"
) {
    install(Postgrest)
    install(Auth)
}
