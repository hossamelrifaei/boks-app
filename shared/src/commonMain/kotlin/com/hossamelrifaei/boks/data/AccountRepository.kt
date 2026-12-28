package com.hossamelrifaei.boks.data

import io.ktor.client.call.body
import io.ktor.http.HttpMethod
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow

class AccountRepository(private val api: ApiClient, private val deviceName: String) {
    val session: StateFlow<SessionState> = api.session

    suspend fun register(email: String, password: String, displayName: String) {
        api.send(HttpMethod.Post, "/auth/register", RegisterRequest(email, password, displayName))
    }

    suspend fun verifyEmail(email: String, password: String, code: String) {
        val request = VerifyEmailRequest(email, password, code, deviceName)
        api.signIn(api.send(HttpMethod.Post, "/auth/verify-email", request).body<Tokens>())
    }

    suspend fun resendCode(email: String) {
        api.send(HttpMethod.Post, "/auth/resend-code", EmailRequest(email))
    }

    suspend fun login(email: String, password: String) {
        val request = LoginRequest(email, password, deviceName)
        api.signIn(api.send(HttpMethod.Post, "/auth/login", request).body<Tokens>())
    }

    suspend fun forgotPassword(email: String) {
        api.send(HttpMethod.Post, "/auth/forgot-password", EmailRequest(email))
    }

    suspend fun resetPassword(email: String, code: String, newPassword: String) {
        val request = ResetPasswordRequest(email, code, newPassword)
        api.send(HttpMethod.Post, "/auth/reset-password", request)
    }

    suspend fun user(): User = api.sendSignedIn(HttpMethod.Get, "/me").body()

    suspend fun updateProfile(displayName: String, phone: String?): User =
        api.sendSignedIn(HttpMethod.Patch, "/me", UpdateProfileRequest(displayName, phone)).body()

    suspend fun deleteAccount(password: String) {
        api.sendSignedIn(HttpMethod.Delete, "/me", PasswordRequest(password))
        api.signOut()
    }

    /** Always signs out on this phone, even when the server is unreachable. */
    suspend fun logout() {
        val refreshToken = api.refreshToken()
        api.signOut()
        if (refreshToken == null) return
        try {
            api.send(HttpMethod.Post, "/auth/logout", RefreshTokenRequest(refreshToken))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // The session on the server ends by itself after 30 days.
        }
    }
}
