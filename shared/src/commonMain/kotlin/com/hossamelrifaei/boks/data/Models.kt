package com.hossamelrifaei.boks.data

import kotlinx.serialization.Serializable

@Serializable
data class Tokens(val accessToken: String, val refreshToken: String) {
    // Keeps tokens out of logs.
    override fun toString() = "Tokens(hidden)"
}

@Serializable
data class User(val id: String, val email: String, val profile: Profile)

@Serializable
data class Profile(
    val displayName: String,
    val phone: String? = null,
    val photoUrl: String? = null,
    val language: String = "en",
)

@Serializable
internal class RegisterRequest(val email: String, val password: String, val displayName: String)

@Serializable
internal class LoginRequest(val email: String, val password: String, val deviceName: String)

@Serializable
internal class VerifyEmailRequest(
    val email: String,
    val password: String,
    val code: String,
    val deviceName: String,
)

@Serializable
internal class EmailRequest(val email: String)

@Serializable
internal class ResetPasswordRequest(val email: String, val code: String, val password: String)

@Serializable
internal class RefreshTokenRequest(val refreshToken: String)

/** No defaults, so a null phone is sent and removes the number. */
@Serializable
internal class UpdateProfileRequest(val displayName: String, val phone: String?)

@Serializable
internal class PasswordRequest(val password: String)

@Serializable
internal class ErrorResponse(val code: String? = null)
