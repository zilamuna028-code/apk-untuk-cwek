package com.example.data.repository

import com.example.data.local.SessionStorage
import com.example.data.remote.AuthCredentialsRequest
import com.example.data.remote.AuthTokenResponse
import com.example.data.remote.PeriodEntryDto
import com.example.data.remote.RefreshTokenRequest
import com.example.data.remote.SupabaseAuthApi
import com.example.data.remote.SupabaseClient
import com.example.data.remote.SupabaseConfig
import com.example.data.remote.SupabaseRestApi
import com.example.domain.model.AuthSession
import com.example.domain.model.PeriodEntry
import com.example.domain.util.SimpleDate
import kotlinx.coroutines.CancellationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

sealed class SignUpResult {
    data class Authenticated(val session: AuthSession) : SignUpResult()
    data class ConfirmationRequired(val message: String) : SignUpResult()
}

class PeriodDiaryRepository(
    private val sessionStorage: SessionStorage,
    private val authApi: SupabaseAuthApi = SupabaseClient.authApi,
    private val restApi: SupabaseRestApi = SupabaseClient.restApi
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    val isSupabaseConfigured: Boolean
        get() = SupabaseConfig.isConfigured

    suspend fun restoreSession(): AuthSession? {
        if (!SupabaseConfig.isConfigured) return null
        val stored = sessionStorage.readSession() ?: return null
        val nowSeconds = System.currentTimeMillis() / 1000L
        return if (stored.expiresAtEpochSeconds <= nowSeconds + 60L) {
            refreshSession(stored).getOrNull()
        } else {
            stored
        }
    }

    suspend fun signIn(email: String, password: String): Result<AuthSession> {
        if (!SupabaseConfig.isConfigured) {
            return Result.failure(IllegalStateException(NOT_CONFIGURED_MESSAGE))
        }
        return runSafe {
            val response = authApi.signInWithPassword(
                apiKey = SupabaseConfig.anonKey,
                body = AuthCredentialsRequest(email.trim(), password)
            )
            if (response.isSuccessful) {
                val session = response.body()?.toSession(email.trim())
                    ?: throw IllegalStateException("Respons login Supabase tidak lengkap.")
                sessionStorage.saveSession(session)
                session
            } else {
                throw IllegalStateException(parseErrorMessage(response, fallback = "Email atau kata sandi salah."))
            }
        }
    }

    suspend fun signUp(email: String, password: String): Result<SignUpResult> {
        if (!SupabaseConfig.isConfigured) {
            return Result.failure(IllegalStateException(NOT_CONFIGURED_MESSAGE))
        }
        return runSafe {
            val response = authApi.signUp(
                apiKey = SupabaseConfig.anonKey,
                body = AuthCredentialsRequest(email.trim(), password)
            )
            if (response.isSuccessful) {
                val body = response.body()
                val session = body?.toSession(email.trim())
                if (session != null) {
                    sessionStorage.saveSession(session)
                    SignUpResult.Authenticated(session)
                } else {
                    SignUpResult.ConfirmationRequired(
                        "Pendaftaran berhasil. Silakan periksa email Anda untuk konfirmasi akun sebelum masuk."
                    )
                }
            } else {
                throw IllegalStateException(parseErrorMessage(response, fallback = "Gagal membuat akun baru."))
            }
        }
    }

    suspend fun signOut(currentSession: AuthSession?): Result<Unit> {
        return runSafe {
            if (SupabaseConfig.isConfigured && currentSession != null) {
                try {
                    authApi.signOut(
                        apiKey = SupabaseConfig.anonKey,
                        bearerToken = "Bearer ${currentSession.accessToken}"
                    )
                } catch (_: IOException) {
                    // Always clear local session even if device is offline
                }
            }
            sessionStorage.clearSession()
        }
    }

    suspend fun fetchEntries(session: AuthSession): Result<Pair<List<PeriodEntry>, AuthSession>> {
        return executeAuthenticated(session) { activeSession ->
            val response = restApi.getEntries(
                apiKey = SupabaseConfig.anonKey,
                bearerToken = "Bearer ${activeSession.accessToken}"
            )
            if (response.isSuccessful) {
                response.body().orEmpty().mapNotNull { it.toDomain() }
            } else {
                throw HttpExceptionWithCode(
                    response.code(),
                    parseErrorMessage(response, fallback = "Gagal memuat riwayat menstruasi.")
                )
            }
        }
    }

    suspend fun createEntry(
        session: AuthSession,
        startDate: SimpleDate,
        endDate: SimpleDate?,
        notes: String
    ): Result<Pair<PeriodEntry, AuthSession>> {
        return executeAuthenticated(session) { activeSession ->
            val body = buildEntryRequestBody(
                userId = activeSession.userId,
                startDate = startDate,
                endDate = endDate,
                notes = notes.trim()
            )
            val response = restApi.createEntry(
                apiKey = SupabaseConfig.anonKey,
                bearerToken = "Bearer ${activeSession.accessToken}",
                body = body
            )
            if (response.isSuccessful) {
                response.body()?.firstOrNull()?.toDomain()
                    ?: throw IllegalStateException("Data berhasil dikirim tetapi respons kosong.")
            } else {
                throw HttpExceptionWithCode(
                    response.code(),
                    parseErrorMessage(response, fallback = "Gagal menyimpan catatan menstruasi.")
                )
            }
        }
    }

    suspend fun updateEntry(
        session: AuthSession,
        entryId: String,
        startDate: SimpleDate,
        endDate: SimpleDate?,
        notes: String
    ): Result<Pair<PeriodEntry, AuthSession>> {
        return executeAuthenticated(session) { activeSession ->
            val body = buildUpdateRequestBody(
                startDate = startDate,
                endDate = endDate,
                notes = notes.trim()
            )
            val response = restApi.updateEntry(
                apiKey = SupabaseConfig.anonKey,
                bearerToken = "Bearer ${activeSession.accessToken}",
                idFilter = "eq.$entryId",
                body = body
            )
            if (response.isSuccessful) {
                response.body()?.firstOrNull()?.toDomain()
                    ?: throw IllegalStateException("Catatan tidak ditemukan atau Anda tidak memiliki akses.")
            } else {
                throw HttpExceptionWithCode(
                    response.code(),
                    parseErrorMessage(response, fallback = "Gagal memperbarui catatan menstruasi.")
                )
            }
        }
    }

    suspend fun deleteEntry(
        session: AuthSession,
        entryId: String
    ): Result<AuthSession> {
        return executeAuthenticated(session) { activeSession ->
            val response = restApi.deleteEntry(
                apiKey = SupabaseConfig.anonKey,
                bearerToken = "Bearer ${activeSession.accessToken}",
                idFilter = "eq.$entryId"
            )
            if (!response.isSuccessful) {
                throw HttpExceptionWithCode(
                    response.code(),
                    parseErrorMessage(response, fallback = "Gagal menghapus catatan menstruasi.")
                )
            }
            Unit
        }.map { it.second }
    }

    private suspend fun <T> executeAuthenticated(
        session: AuthSession,
        block: suspend (AuthSession) -> T
    ): Result<Pair<T, AuthSession>> {
        if (!SupabaseConfig.isConfigured) {
            return Result.failure(IllegalStateException(NOT_CONFIGURED_MESSAGE))
        }
        return runSafe {
            val nowSeconds = System.currentTimeMillis() / 1000L
            val activeSession = if (session.expiresAtEpochSeconds <= nowSeconds + 60L) {
                refreshSession(session).getOrThrow()
            } else {
                session
            }
            try {
                block(activeSession) to activeSession
            } catch (e: HttpExceptionWithCode) {
                if (e.code == 401) {
                    val refreshed = refreshSession(activeSession).getOrElse {
                        sessionStorage.clearSession()
                        throw IllegalStateException("Sesi Anda telah berakhir. Silakan masuk kembali.")
                    }
                    block(refreshed) to refreshed
                } else {
                    throw IllegalStateException(e.message)
                }
            }
        }
    }

    private suspend fun refreshSession(session: AuthSession): Result<AuthSession> {
        return runSafe {
            val response = authApi.refreshToken(
                apiKey = SupabaseConfig.anonKey,
                body = RefreshTokenRequest(session.refreshToken)
            )
            if (response.isSuccessful) {
                val updated = response.body()?.toSession(session.email)
                    ?: throw IllegalStateException("Gagal memperbarui sesi login.")
                sessionStorage.saveSession(updated)
                updated
            } else {
                sessionStorage.clearSession()
                throw IllegalStateException("Sesi Anda telah berakhir. Silakan masuk kembali.")
            }
        }
    }

    private fun buildEntryRequestBody(
        userId: String,
        startDate: SimpleDate,
        endDate: SimpleDate?,
        notes: String
    ): RequestBody {
        val json = JSONObject().apply {
            put("user_id", userId)
            put("start_date", startDate.toIsoString())
            put("end_date", endDate?.toIsoString() ?: JSONObject.NULL)
            put("notes", notes)
        }
        return json.toString().toRequestBody(jsonMediaType)
    }

    private fun buildUpdateRequestBody(
        startDate: SimpleDate,
        endDate: SimpleDate?,
        notes: String
    ): RequestBody {
        val json = JSONObject().apply {
            put("start_date", startDate.toIsoString())
            put("end_date", endDate?.toIsoString() ?: JSONObject.NULL)
            put("notes", notes)
        }
        return json.toString().toRequestBody(jsonMediaType)
    }

    private fun AuthTokenResponse.toSession(fallbackEmail: String): AuthSession? {
        val token = accessToken?.takeIf { it.isNotBlank() } ?: return null
        val refresh = refreshToken?.takeIf { it.isNotBlank() } ?: return null
        val uid = user?.id?.takeIf { it.isNotBlank() } ?: return null
        val resolvedEmail = user.email?.takeIf { it.isNotBlank() } ?: fallbackEmail
        val nowSeconds = System.currentTimeMillis() / 1000L
        val exp = expiresAt ?: (nowSeconds + (expiresIn ?: 3600L))
        return AuthSession(
            userId = uid,
            email = resolvedEmail,
            accessToken = token,
            refreshToken = refresh,
            expiresAtEpochSeconds = exp
        )
    }

    private fun PeriodEntryDto.toDomain(): PeriodEntry? {
        val parsedStart = SimpleDate.parseIso(startDate) ?: return null
        val parsedEnd = if (endDate.isNullOrBlank()) null else SimpleDate.parseIso(endDate)
        return PeriodEntry(
            id = id,
            userId = userId,
            startDate = parsedStart,
            endDate = parsedEnd,
            notes = notes.orEmpty(),
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun parseErrorMessage(response: Response<*>, fallback: String): String {
        val rawBody = try {
            response.errorBody()?.string().orEmpty()
        } catch (_: IOException) {
            ""
        }
        if (rawBody.isBlank()) return fallback
        return try {
            val obj = JSONObject(rawBody)
            val code = obj.optString("code")
            val message = obj.optString("msg")
                .ifBlank { obj.optString("message") }
                .ifBlank { obj.optString("error_description") }
                .ifBlank { obj.optString("error") }
            when {
                code == "23505" || message.contains("duplicate key", ignoreCase = true) ->
                    "Sudah ada catatan haid dengan tanggal mulai tersebut."
                code == "42P01" || message.contains("does not exist", ignoreCase = true) ->
                    "Tabel period_entries belum dibuat. Jalankan file supabase_schema.sql di SQL Editor Supabase Anda."
                message.contains("Invalid login credentials", ignoreCase = true) ->
                    "Email atau kata sandi tidak sesuai."
                message.contains("Email not confirmed", ignoreCase = true) ->
                    "Email belum dikonfirmasi. Silakan cek kotak masuk email Anda."
                message.contains("User already registered", ignoreCase = true) ->
                    "Email ini sudah terdaftar. Silakan masuk dengan akun Anda."
                message.contains("only request this after", ignoreCase = true) -> {
                    val secs = Regex("""(\d+)\s*seconds?""").find(message)?.groupValues?.getOrNull(1)
                    if (secs != null) {
                        "Demi keamanan, tunggu $secs detik sebelum mencoba lagi. Jika sudah mendaftar, silakan cek email Anda untuk konfirmasi lalu pindah ke tab Masuk."
                    } else {
                        "Demi keamanan, tunggu sebentar sebelum mencoba lagi. Jika sudah mendaftar, silakan cek email Anda lalu pindah ke tab Masuk."
                    }
                }
                message.contains("rate limit", ignoreCase = true) ->
                    "Batas permintaan email tercapai. Tunggu beberapa saat sebelum mencoba lagi, atau konfirmasi akun dari email yang sudah masuk."
                message.isNotBlank() -> message
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }

    private suspend fun <T> runSafe(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(IllegalStateException("Tidak dapat terhubung ke server Supabase. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Terjadi kesalahan yang tidak diketahui."))
        }
    }

    private class HttpExceptionWithCode(val code: Int, message: String) : Exception(message)

    companion object {
        const val NOT_CONFIGURED_MESSAGE =
            "Supabase belum dikonfigurasi. Isi SUPABASE_URL dan SUPABASE_ANON_KEY pada panel Secrets di AI Studio, lalu jalankan skrip supabase_schema.sql di proyek Supabase Anda."
    }
}
