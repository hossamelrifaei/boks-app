package com.hossamelrifaei.boks.ui

import com.hossamelrifaei.boks.data.ApiException
import com.hossamelrifaei.boks.data.NetworkException
import com.hossamelrifaei.boks.resources.Res
import com.hossamelrifaei.boks.resources.error_code
import com.hossamelrifaei.boks.resources.error_email
import com.hossamelrifaei.boks.resources.error_name
import com.hossamelrifaei.boks.resources.error_network
import com.hossamelrifaei.boks.resources.error_password
import com.hossamelrifaei.boks.resources.error_phone
import com.hossamelrifaei.boks.resources.error_too_many
import com.hossamelrifaei.boks.resources.error_unknown
import org.jetbrains.compose.resources.StringResource

// These repeat the server's rules, so mistakes show without waiting for it.
private val EMAIL = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
private val PHONE = Regex("""^\+[1-9]\d{6,14}$""")
private val CODE = Regex("""^\d{8}$""")

internal fun emailError(email: String) =
    if (EMAIL.matches(email.trim())) null else Res.string.error_email

internal fun nameError(name: String) =
    if (name.trim().length in 1..50) null else Res.string.error_name

internal fun newPasswordError(password: String) =
    if (password.length in 10..128) null else Res.string.error_password

internal fun codeError(code: String) =
    if (CODE.matches(code.trim())) null else Res.string.error_code

/** Drops the spaces and dashes people type in phone numbers. */
internal fun cleanPhone(phone: String): String? =
    phone.filterNot { it in " -()" }.ifEmpty { null }

internal fun phoneError(phone: String) =
    if (cleanPhone(phone)?.let(PHONE::matches) != false) null else Res.string.error_phone

/** The message for problems that can happen to any request. */
internal fun errorMessage(error: Exception): StringResource = when {
    error is NetworkException -> Res.string.error_network
    error is ApiException && error.status == 429 -> Res.string.error_too_many
    else -> Res.string.error_unknown
}
