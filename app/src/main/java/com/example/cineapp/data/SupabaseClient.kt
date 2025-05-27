package com.example.cineapp.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.cio.* // moteur compatible Android

object SupabaseClient {
    val supabase: SupabaseClient = createSupabaseClient(
        supabaseUrl = "https://cylhngzitnyhekuntyyx.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImN5bGhuZ3ppdG55aGVrdW50eXl4Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDgxNzg4NjgsImV4cCI6MjA2Mzc1NDg2OH0.yMz0FefRFmtapAK3-zw0etusuR388RCKuBvLpGVmKF4"
    ) {

        install(GoTrue)
        install(Postgrest)
        httpEngine = CIO.create()
    }
}
