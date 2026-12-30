package com.hossamelrifaei.boks.ui

import androidx.lifecycle.ViewModel
import com.hossamelrifaei.boks.data.ApiException
import com.hossamelrifaei.boks.data.CreatePropertyRequest
import com.hossamelrifaei.boks.data.LAUNCH_MARKET
import com.hossamelrifaei.boks.data.OccupancyStatus
import com.hossamelrifaei.boks.data.Property
import com.hossamelrifaei.boks.data.PropertyRepository
import com.hossamelrifaei.boks.data.PropertyType
import com.hossamelrifaei.boks.data.UpdatePropertyRequest
import com.hossamelrifaei.boks.resources.Res
import com.hossamelrifaei.boks.resources.error_limit
import com.hossamelrifaei.boks.resources.error_money
import com.hossamelrifaei.boks.resources.error_property_gone
import com.hossamelrifaei.boks.resources.error_property_name
import com.hossamelrifaei.boks.resources.error_size
import com.hossamelrifaei.boks.resources.error_too_long
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.jetbrains.compose.resources.StringResource

data class PropertyFormUiState(
    val name: String = "",
    val type: PropertyType = PropertyType.APARTMENT,
    val status: OccupancyStatus = OccupancyStatus.VACANT,
    val city: String = LAUNCH_MARKET.city,
    val currency: String = LAUNCH_MARKET.currency,
    val area: String = "",
    val address: String = "",
    val unit: String = "",
    val sizeSqft: String = "",
    val purchasePrice: String = "",
    val purchaseDate: String? = null,
    val annualRent: String = "",
    val currentValue: String = "",
    /** False while an existing property is loading, or could not be loaded. */
    val ready: Boolean = true,
    val busy: Boolean = false,
    val error: StringResource? = null,
)

/** Adds a property, or edits the one with this ID. */
class PropertyFormViewModel(
    private val repository: PropertyRepository,
    private val id: String?,
) : ViewModel() {
    private val _state = MutableStateFlow(PropertyFormUiState(ready = id == null))
    val state: StateFlow<PropertyFormUiState> = _state.asStateFlow()
    private var original: Property? = null

    init {
        load()
    }

    fun load() {
        if (id == null) return
        submit {
            val property = repository.get(id)
            original = property
            _state.update {
                it.copy(
                    name = property.name,
                    type = property.type,
                    status = property.status,
                    city = property.city,
                    currency = property.currency,
                    area = property.area.orEmpty(),
                    address = property.address.orEmpty(),
                    unit = property.unitNumber.orEmpty(),
                    sizeSqft = property.sizeSqm?.let { size -> sqmToSqft(size).toString() }.orEmpty(),
                    purchasePrice = property.purchasePrice?.let(::formatNumber).orEmpty(),
                    purchaseDate = property.purchaseDate,
                    annualRent = property.annualRent?.let(::formatNumber).orEmpty(),
                    ready = true,
                )
            }
        }
    }

    fun edit(change: PropertyFormUiState.() -> PropertyFormUiState) =
        _state.update { it.change().copy(error = null) }

    fun save(onSaved: () -> Unit) {
        val form = state.value
        problem(form)?.let { return fail(it) }
        submit {
            if (id == null) repository.create(form.toCreate()) else repository.update(id, form.toUpdate())
            onSaved()
        }
    }

    private fun problem(form: PropertyFormUiState): StringResource? = when {
        form.name.trim().length !in 1..100 -> Res.string.error_property_name
        form.area.trim().length > 100 ||
            form.address.trim().length > 300 ||
            form.unit.trim().length > 50 -> Res.string.error_too_long

        form.sizeSqft.isNotBlank() && sqftToSqm(form.sizeSqft) == null -> Res.string.error_size
        form.purchasePrice.isNotBlank() && parseMoney(form.purchasePrice) == null ->
            Res.string.error_money

        form.annualRent.isNotBlank() && parseMoney(form.annualRent) == null ->
            Res.string.error_money

        form.currentValue.isNotBlank() && parseMoney(form.currentValue) == null ->
            Res.string.error_money

        else -> null
    }

    private fun PropertyFormUiState.toCreate() = CreatePropertyRequest(
        name = name.trim(),
        type = type,
        status = status,
        countryCode = LAUNCH_MARKET.countryCode,
        city = city,
        area = area.orNull(),
        address = address.orNull(),
        unitNumber = unit.orNull(),
        sizeSqm = sqftToSqm(sizeSqft),
        currency = currency,
        purchasePrice = parseMoney(purchasePrice),
        purchaseDate = purchaseDate,
        annualRent = parseMoney(annualRent),
        currentValue = parseMoney(currentValue),
    )

    private fun PropertyFormUiState.toUpdate(): UpdatePropertyRequest {
        // Keep the exact saved size unless the user changed what they saw.
        val savedSize = original?.sizeSqm
        val unchanged = savedSize != null && sizeSqft == sqmToSqft(savedSize).toString()
        return UpdatePropertyRequest(
            name = name.trim(),
            type = type,
            status = status,
            area = area.orNull(),
            address = address.orNull(),
            unitNumber = unit.orNull(),
            sizeSqm = if (unchanged) savedSize else sqftToSqm(sizeSqft),
            purchasePrice = parseMoney(purchasePrice),
            purchaseDate = purchaseDate,
            annualRent = parseMoney(annualRent),
        )
    }

    private fun String.orNull() = trim().ifEmpty { null }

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
