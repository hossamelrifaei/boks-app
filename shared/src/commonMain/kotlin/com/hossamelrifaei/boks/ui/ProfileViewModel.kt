package com.hossamelrifaei.boks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hossamelrifaei.boks.data.AccountRepository
import com.hossamelrifaei.boks.data.ApiException
import com.hossamelrifaei.boks.data.SignedOutException
import com.hossamelrifaei.boks.data.User
import com.hossamelrifaei.boks.resources.Res
import com.hossamelrifaei.boks.resources.error_wrong_password
import com.hossamelrifaei.boks.resources.saved
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

data class ProfileUiState(
    /** Null until the profile has loaded. */
    val email: String? = null,
    val name: String = "",
    val phone: String = "",
    val busy: Boolean = false,
    val error: StringResource? = null,
    val notice: StringResource? = null,
)

class ProfileViewModel(private val account: AccountRepository) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() = submit(null) { show(account.user()) }

    fun edit(change: ProfileUiState.() -> ProfileUiState) =
        _state.update { it.change().copy(error = null, notice = null) }

    fun save() = submit(nameError(state.value.name) ?: phoneError(state.value.phone)) {
        show(account.updateProfile(state.value.name.trim(), cleanPhone(state.value.phone)))
        _state.update { it.copy(notice = Res.string.saved) }
    }

    fun logout() = submit(null) { account.logout() }

    fun deleteAccount(password: String) = submit(null) {
        try {
            account.deleteAccount(password)
        } catch (e: ApiException) {
            if (e.status == 403) fail(Res.string.error_wrong_password) else throw e
        }
    }

    private fun show(user: User) = _state.update {
        it.copy(
            email = user.email,
            name = user.profile.displayName,
            phone = user.profile.phone.orEmpty(),
        )
    }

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
            } catch (_: SignedOutException) {
                // The app shows the login screen by itself.
            } catch (e: Exception) {
                fail(errorMessage(e))
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }
}
