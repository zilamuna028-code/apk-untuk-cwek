package com.example.data.remote

import com.example.BuildConfig

object SupabaseConfig {
    private val rawUrl: String = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
    private val rawAnonKey: String = BuildConfig.SUPABASE_ANON_KEY.trim()

    val isConfigured: Boolean
        get() = rawUrl.isNotBlank() &&
            !rawUrl.contains("YOUR_SUPABASE_URL", ignoreCase = true) &&
            rawUrl.startsWith("https://", ignoreCase = true) &&
            rawAnonKey.isNotBlank() &&
            !rawAnonKey.contains("YOUR_SUPABASE_ANON_KEY", ignoreCase = true)

    val baseUrl: String
        get() = if (isConfigured) "$rawUrl/" else "https://placeholder.supabase.invalid/"

    val anonKey: String
        get() = rawAnonKey
}
