package com.hossamelrifaei.boks.ui

import androidx.lifecycle.ViewModel
import com.hossamelrifaei.boks.data.ApiException
import com.hossamelrifaei.boks.data.Property
import com.hossamelrifaei.boks.data.PropertyRepository
import com.hossamelrifaei.boks.data.Valuation
import com.hossamelrifaei.boks.resources.Res
import com.hossamelrifaei.boks.resources.error_limit
import com.hossamelrifaei.boks.resources.error_money
import com.hossamelrifaei.boks.resources.error_property_gone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.jetbrains.compose.resources.StringResource

data class PropertyUiState(
    /** Null until it has loaded. */
    val property: Property? = null,
    val valuations: List<Valuation> = emptyList(),
    val busy: Boolean = false,
    val error: StringResource? = null,
)

class PropertyViewModel(
    private val repository: PropertyRepository,
    private val id: String,
) : ViewModel() {
    private val _state = MutableStateFlow(PropertyUiState())
    val state: StateFlow<PropertyUiState> = _state.asStateFlow()

    fun load() = submit { refresh() }

    fun addValue(typed: String, date: String) {
        val amount = parseMoney(typed) ?: return fail(Res.string.error_money)
        submit {
            repository.saveValuation(id, amount, date)
            refresh()
        }
    }

    fun delete(onDeleted: () -> Unit) = submit {
        repository.delete(id)
        onDeleted()
    }

    private suspend fun refresh() {
        val property = repository.get(id)
        val valuations = repository.valuations(id)
        _state.update { it.copy(property = property, valuations = valuations) }
    }

    private fun fail(message: StringResource) {
        _state.update { it.copy(error = message) }
    }

    private fun submit(action: suspend () -> Unit) {
        if (state.value.busy) return
        _state.update { it.copy(busy = true, error = null) }
        runRequest(onError = ::fail, onEnd = { _state.update { it.copy(busy = false) } }) {
            try {
                action()
            } catch (e: ApiException) {
                when (e.status) {
                    404 -> fail(Res.string.error_property_gone)
                    409 -> fail(Res.string.error_limit)
                    else -> throw e
                }
            }
        }
    }
}
