package com.hossamelrifaei.boks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hossamelrifaei.boks.data.Property
import com.hossamelrifaei.boks.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PropertyScreen(
    model: PropertyViewModel,
    onEdit: () -> Unit,
    onDeleted: () -> Unit,
    onBack: () -> Unit,
) {
    val state by model.state.collectAsStateWithLifecycle()
    var addingValue by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    // Runs each time the screen appears, so edits show up.
    LaunchedEffect(Unit) { model.load() }

    val property = state.property
    BarPage(property?.name.orEmpty(), onBack) {
        if (property == null) {
            if (state.busy) CircularProgressIndicator()
            Messages(state.error, notice = null)
            if (!state.busy) MainButton(Res.string.try_again, busy = false, model::load)
            return@BarPage
        }
        Details(property)
        Messages(state.error, notice = null)
        MainButton(Res.string.edit, state.busy, onEdit)

        HorizontalDivider()
        Text(stringResource(Res.string.value_history), style = MaterialTheme.typography.titleMedium)
        if (state.valuations.isEmpty()) Text(stringResource(Res.string.no_values))
        state.valuations.forEach {
            Line(dateText(it.valuedOn), formatMoney(property.currency, it.amount))
        }
        LinkButton(Res.string.add_value, !state.busy) { addingValue = true }
        LinkButton(Res.string.delete_property, !state.busy) { deleting = true }
    }

    if (addingValue && property != null) {
        AddValueDialog(property.currency, onCancel = { addingValue = false }) { amount, date ->
            addingValue = false
            model.addValue(amount, date)
        }
    }
    if (deleting && property != null) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            title = { Text(stringResource(Res.string.delete_property)) },
            text = { Text(stringResource(Res.string.delete_property_text, property.name)) },
            confirmButton = {
                TextButton({ deleting = false; model.delete(onDeleted) }) {
                    Text(
                        stringResource(Res.string.delete_property),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton({ deleting = false }) { Text(stringResource(Res.string.cancel)) }
            },
        )
    }
}

@Composable
private fun Details(property: Property) {
    val price = property.purchasePrice
    val value = property.currentValue?.amount

    Line(Res.string.status, stringResource(statusName(property.status)))
    Line(Res.string.type, stringResource(typeName(property.type)))
    Line(Res.string.location, property.city)
    Line(Res.string.label_area, property.area)
    Line(Res.string.label_address, property.address)
    Line(Res.string.label_unit, property.unitNumber)
    property.sizeSqm?.let {
        val sqft = formatNumber(sqmToSqft(it).toString())
        Line(Res.string.label_size, stringResource(Res.string.size_both, sqft, formatNumber(it)))
    }
    Line(Res.string.label_purchase_price, price?.let { formatMoney(property.currency, it) })
    Line(Res.string.label_purchase_date, property.purchaseDate?.let { dateText(it) })
    Line(Res.string.label_annual_rent, property.annualRent?.let { formatMoney(property.currency, it) })
    Line(Res.string.label_current_value, value?.let { formatMoney(property.currency, it) })
    if (price != null && value != null) {
        Line(Res.string.label_gain, formatGain(property.currency, price, value))
    }
}

/** Shows nothing when there is no value. */
@Composable
private fun Line(label: StringResource, value: String?) {
    if (value != null) Line(stringResource(label), value)
}

@Composable
private fun Line(label: String, value: String) = Row(
    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(16.dp),
) {
    Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, Modifier.weight(1.4f))
}

@Composable
private fun AddValueDialog(
    currency: String,
    onCancel: () -> Unit,
    onSave: (amount: String, date: String) -> Unit,
) {
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(millisToDate(nowMillis())) }
    var wrong by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.add_value)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                MoneyField(stringResource(Res.string.value_amount, currency), amount, enabled = true) {
                    amount = it
                    wrong = false
                }
                DateField(Res.string.value_date, date, enabled = true, onChange = { date = it })
                if (wrong) Messages(Res.string.error_money, notice = null)
            }
        },
        confirmButton = {
            TextButton({ if (parseMoney(amount) == null) wrong = true else onSave(amount, date) }) {
                Text(stringResource(Res.string.save))
            }
        },
        dismissButton = { TextButton(onCancel) { Text(stringResource(Res.string.cancel)) } },
    )
}
