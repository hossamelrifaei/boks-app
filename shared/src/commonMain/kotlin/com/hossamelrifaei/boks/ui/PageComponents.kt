package com.hossamelrifaei.boks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hossamelrifaei.boks.resources.Res
import com.hossamelrifaei.boks.resources.back
import com.hossamelrifaei.boks.resources.cancel
import com.hossamelrifaei.boks.resources.choose_date
import com.hossamelrifaei.boks.resources.clear
import com.hossamelrifaei.boks.resources.months
import com.hossamelrifaei.boks.resources.ok
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/** A page with a title bar and a way back. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BarScaffold(
    title: String,
    onBack: () -> Unit,
    floatingButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) = Scaffold(
    topBar = {
        TopAppBar(
            title = { Text(title, maxLines = 1) },
            navigationIcon = {
                TextButton(onBack) { Text(stringResource(Res.string.back)) }
            },
        )
    },
    floatingActionButton = floatingButton,
    content = content,
)

/** The same, with a scrolling column inside. */
@Composable
internal fun BarPage(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) = BarScaffold(title, onBack) { padding ->
    Box(Modifier.fillMaxSize().padding(padding).imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> Choices(
    label: StringResource,
    options: List<T>,
    selected: T,
    enabled: Boolean,
    name: (T) -> StringResource,
    onSelect: (T) -> Unit,
) = Column {
    Text(stringResource(label), style = MaterialTheme.typography.labelLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(stringResource(name(option))) },
                enabled = enabled,
            )
        }
    }
}

/** For example "15 Mar 2021". */
@Composable
internal fun dateText(date: String): String {
    val (year, month, day) = date.split("-")
    val names = stringArrayResource(Res.array.months)
    // The names are empty for a moment, while the app loads its texts.
    return "${day.toInt()} ${names.getOrElse(month.toInt() - 1) { month }} $year"
}

@OptIn(ExperimentalMaterial3Api::class)
private object UntilToday : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= nowMillis()
}

/** Leave out [onClear] when a date is required. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DateField(
    label: StringResource,
    date: String?,
    enabled: Boolean,
    onChange: (String) -> Unit,
    onClear: (() -> Unit)? = null,
    allowFuture: Boolean = false,
) {
    var open by remember { mutableStateOf(false) }
    Column {
        Text(stringResource(label), style = MaterialTheme.typography.labelLarge)
        OutlinedButton({ open = true }, Modifier.fillMaxWidth(), enabled = enabled) {
            Text(date?.let { dateText(it) } ?: stringResource(Res.string.choose_date))
        }
    }
    if (!open) return

    val picker = rememberDatePickerState(
        initialSelectedDateMillis = date?.let(::dateToMillis),
        selectableDates = if (allowFuture) DatePickerDefaults.AllDates else UntilToday,
    )
    DatePickerDialog(
        onDismissRequest = { open = false },
        confirmButton = {
            TextButton(
                onClick = {
                    picker.selectedDateMillis?.let { onChange(millisToDate(it)) }
                    open = false
                },
                enabled = picker.selectedDateMillis != null,
            ) { Text(stringResource(Res.string.ok)) }
        },
        dismissButton = {
            if (onClear != null && date != null) {
                TextButton({ onClear(); open = false }) { Text(stringResource(Res.string.clear)) }
            }
            TextButton({ open = false }) { Text(stringResource(Res.string.cancel)) }
        },
    ) { DatePicker(picker) }
}
