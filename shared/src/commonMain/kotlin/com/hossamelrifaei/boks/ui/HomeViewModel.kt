package com.hossamelrifaei.boks.ui

import androidx.lifecycle.ViewModel
import com.hossamelrifaei.boks.data.ApiException
import com.hossamelrifaei.boks.data.Home
import com.hossamelrifaei.boks.data.HomeRepository
import com.hossamelrifaei.boks.resources.Res
import com.hossamelrifaei.boks.resources.error_limit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.jetbrains.compose.resources.StringResource

data class HomeUiState(
    /** Null until it has loaded. */
    val home: Home? = null,
    val busy: Boolean = false,
    val error: StringResource? = null,
)

class HomeViewModel(private val repository: HomeRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun load() = change {}

    fun addAction(title: String, dueOn: String?) =
        change { repository.addAction(title.trim(), dueOn) }

    fun completeAction(id: String, completed: Boolean) =
        change { repository.completeAction(id, completed) }

    fun deleteAction(id: String) = change { repository.deleteAction(id) }

    /** Makes a change, then loads everything again. */
    private fun change(action: suspend () -> Unit) {
        if (state.value.busy) return
        _state.update { it.copy(busy = true, error = null) }
        runRequest(
            onError = { message -> _state.update { it.copy(error = message) } },
            onEnd = { _state.update { it.copy(busy = false) } },
        ) {
            try {
                action()
            } catch (e: ApiException) {
                when (e.status) {
                    // Already gone, which loading again will show.
                    404 -> Unit
                    409 -> _state.update { it.copy(error = Res.string.error_limit) }
                    else -> throw e
                }
            }
            val home = repository.load()
            _state.update { it.copy(home = home) }
        }
    }
}
