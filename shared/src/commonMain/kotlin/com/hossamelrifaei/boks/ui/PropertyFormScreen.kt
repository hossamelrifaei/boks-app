package com.hossamelrifaei.boks.ui

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hossamelrifaei.boks.data.OccupancyStatus
import com.hossamelrifaei.boks.data.PropertyType
import com.hossamelrifaei.boks.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MoneyField(label: String, value: String, enabled: Boolean, onChange: (String) -> Unit) =
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
    )

@Composable
internal fun PropertyFormScreen(model: PropertyFormViewModel, isNew: Boolean, onClose: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    val enabled = !state.busy

    BarPage(
        stringResource(if (isNew) Res.string.add_property else Res.string.edit_property),
        onClose,
    ) {
        if (!state.ready) {
            if (state.busy) CircularProgressIndicator()
            Messages(state.error, notice = null)
            if (!state.busy) MainButton(Res.string.try_again, busy = false, model::load)
            return@BarPage
        }
        FormField(
            Res.string.property_name,
            state.name,
            { model.edit { copy(name = it) } },
            enabled,
            hint = Res.string.property_name_hint,
        )
        Text(
            stringResource(Res.string.location) + ": " + state.city,
            style = MaterialTheme.typography.labelLarge,
        )
        Choices(
            Res.string.type,
            PropertyType.entries,
            state.type,
            enabled,
            ::typeName,
        ) { model.edit { copy(type = it) } }
        Choices(
            Res.string.status,
            OccupancyStatus.entries,
            state.status,
            enabled,
            ::statusName,
        ) { model.edit { copy(status = it) } }
        FormField(
            Res.string.area,
            state.area,
            { model.edit { copy(area = it) } },
            enabled,
            hint = Res.string.area_hint,
        )
        FormField(Res.string.address, state.address, { model.edit { copy(address = it) } }, enabled)
        FormField(Res.string.unit, state.unit, { model.edit { copy(unit = it) } }, enabled)
        FormField(
            Res.string.size,
            state.sizeSqft,
            { model.edit { copy(sizeSqft = it) } },
            enabled,
            keyboard = KeyboardType.Number,
        )
        MoneyField(
            stringResource(Res.string.purchase_price_field, state.currency),
            state.purchasePrice,
            enabled,
        ) { model.edit { copy(purchasePrice = it) } }
        DateField(
            Res.string.purchase_date_field,
            state.purchaseDate,
            enabled,
            onChange = { model.edit { copy(purchaseDate = it) } },
            onClear = { model.edit { copy(purchaseDate = null) } },
        )
        MoneyField(
            stringResource(Res.string.annual_rent_field, state.currency),
            state.annualRent,
            enabled,
        ) { model.edit { copy(annualRent = it) } }
        // Later estimates are added on the property's own page, with a date.
        if (isNew) {
            MoneyField(
                stringResource(Res.string.current_value_field, state.currency),
                state.currentValue,
                enabled,
            ) { model.edit { copy(currentValue = it) } }
        }
        Messages(state.error, notice = null)
        MainButton(Res.string.save, state.busy) { model.save(onClose) }
    }
}
