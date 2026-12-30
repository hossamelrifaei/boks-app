package com.hossamelrifaei.boks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hossamelrifaei.boks.data.OccupancyStatus
import com.hossamelrifaei.boks.data.Property
import com.hossamelrifaei.boks.data.PropertyType
import com.hossamelrifaei.boks.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal fun typeName(type: PropertyType): StringResource = when (type) {
    PropertyType.APARTMENT -> Res.string.type_apartment
    PropertyType.VILLA -> Res.string.type_villa
    PropertyType.TOWNHOUSE -> Res.string.type_townhouse
    PropertyType.LAND -> Res.string.type_land
    PropertyType.COMMERCIAL -> Res.string.type_commercial
    PropertyType.OTHER -> Res.string.type_other
}

internal fun statusName(status: OccupancyStatus): StringResource = when (status) {
    OccupancyStatus.RENTED -> Res.string.status_rented
    OccupancyStatus.VACANT -> Res.string.status_vacant
    OccupancyStatus.OWNER_OCCUPIED -> Res.string.status_owner
}

@Composable
internal fun PropertyListScreen(
    model: PropertyListViewModel,
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by model.state.collectAsStateWithLifecycle()
    // Runs each time the screen appears, so changes made elsewhere show up.
    LaunchedEffect(Unit) { model.load() }

    BarScaffold(
        stringResource(Res.string.my_properties),
        onBack,
        floatingButton = {
            val label = stringResource(Res.string.add_property)
            FloatingActionButton(onAdd, Modifier.semantics { contentDescription = label }) {
                Text(
                    "+",
                    Modifier.clearAndSetSemantics {},
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            val properties = state.properties
            if (properties == null) {
                Column(Modifier.widthIn(max = 480.dp).padding(24.dp)) {
                    if (state.busy) CircularProgressIndicator()
                    Messages(state.error, notice = null)
                    if (!state.busy) MainButton(Res.string.try_again, busy = false, model::load)
                }
                return@Box
            }
            LazyColumn(
                Modifier.widthIn(max = 600.dp).fillMaxSize(),
                // Room at the end, so the + button never covers the last one.
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.error != null) item { Messages(state.error, notice = null) }
                if (properties.isEmpty()) item { Text(stringResource(Res.string.no_properties)) }
                items(properties, key = { it.id }) { PropertyCard(it) { onOpen(it.id) } }
            }
        }
    }
}

@Composable
private fun PropertyCard(property: Property, onClick: () -> Unit) =
    Card(onClick, Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(property.name, style = MaterialTheme.typography.titleMedium)
            Text(
                listOfNotNull(property.area, property.city).joinToString(", "),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stringResource(typeName(property.type)) + " · " + stringResource(statusName(property.status)))
            property.currentValue?.let {
                Text(
                    formatMoney(property.currency, it.amount),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
