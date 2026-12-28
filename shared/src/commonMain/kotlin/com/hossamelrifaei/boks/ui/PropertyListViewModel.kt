package com.hossamelrifaei.boks.ui

import androidx.lifecycle.ViewModel
import com.hossamelrifaei.boks.data.Property
import com.hossamelrifaei.boks.data.PropertyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.jetbrains.compose.resources.StringResource

data class PropertyListUiState(
    /** Null until the list has loaded. */
    val properties: List<Property>? = null,
    val busy: Boolean = false,
    val error: StringResource? = null,
)

class PropertyListViewModel(private val repository: PropertyRepository) : ViewModel() {
    private val _state = MutableStateFlow(PropertyListUiState())
    val state: StateFlow<PropertyListUiState> = _state.asStateFlow()

    fun load() {
        if (state.value.busy) return
        _state.update { it.copy(busy = true, error = null) }
        runRequest(
            onError = { message -> _state.update { it.copy(error = message) } },
            onEnd = { _state.update { it.copy(busy = false) } },
        ) {
            val properties = repository.list()
            _state.update { it.copy(properties = properties) }
        }
    }
}
