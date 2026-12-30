package com.hossamelrifaei.boks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hossamelrifaei.boks.data.AccountRepository
import com.hossamelrifaei.boks.data.ApiException
import com.hossamelrifaei.boks.resources.Res
import com.hossamelrifaei.boks.resources.code_sent
import com.hossamelrifaei.boks.resources.error_wrong_code
import com.hossamelrifaei.boks.resources.error_wrong_login
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

/** What the user typed. Shared by the screens and kept in memory only. */
data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val code: String = "",
    val busy: Boolean = false,
    val error: StringResource? = null,
    val notice: StringResource? = null,
)

class AuthViewModel(private val account: AccountRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun edit(change: AuthUiState.() -> AuthUiState) =
        _state.update { it.change().copy(error = null, notice = null) }

    /** Call when moving between screens. The email is kept, to save typing. */
    fun clearSecrets() = edit { copy(password = "", code = "") }

    fun login(onUnverified: () -> Unit) = submit(emailError(state.value.email)) {
        try {
            account.login(email(), state.value.password)
            _state.value = AuthUiState()
        } catch (e: ApiException) {
            when {
                e.code == "EMAIL_NOT_VERIFIED" -> {
                    account.resendCode(email())
                    onUnverified()
                }

                e.status == 401 || e.status == 400 -> fail(Res.string.error_wrong_login)
                else -> throw e
            }
        }
    }

    fun register(onCodeSent: () -> Unit) = submit(
        nameError(state.value.name)
            ?: emailError(state.value.email)
            ?: newPasswordError(state.value.password),
    ) {
        account.register(email(), state.value.password, state.value.name.trim())
        onCodeSent()
    }

    fun verifyEmail() = submit(codeError(state.value.code)) {
        try {
            account.verifyEmail(email(), state.value.password, state.value.code.trim())
            _state.value = AuthUiState()
        } catch (e: ApiException) {
            // 401 also happens when this email belongs to someone else's account.
            if (e.status == 400 || e.status == 401) fail(Res.string.error_wrong_code) else throw e
        }
    }

    fun resendCode() = submit(null) {
        account.resendCode(email())
        _state.update { it.copy(notice = Res.string.code_sent) }
    }

    fun forgotPassword(onCodeSent: () -> Unit) = submit(emailError(state.value.email)) {
        account.forgotPassword(email())
        onCodeSent()
    }

    /** Sets the new password, then logs in with it. */
    fun resetPassword(onDone: () -> Unit) = submit(
        codeError(state.value.code) ?: newPasswordError(state.value.password),
    ) {
        val password = state.value.password
        try {
            account.resetPassword(email(), state.value.code.trim(), password)
        } catch (e: ApiException) {
            if (e.status == 400) return@submit fail(Res.string.error_wrong_code) else throw e
        }
        // The code is used up now, so leave this screen even if login fails.
        onDone()
        account.login(email(), password)
        _state.value = AuthUiState()
    }

    private fun email() = state.value.email.trim()

    private fun fail(message: StringResource) = _state.update { it.copy(error = message) }

    private fun submit(problem: StringResource?, action: suspend () -> Unit) {
        if (state.value.busy) return
        if (problem != null) return fail(problem)
        _state.update { it.copy(busy = true, error = null, notice = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fail(errorMessage(e))
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }
}
