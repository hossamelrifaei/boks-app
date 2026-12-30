package com.hossamelrifaei.boks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hossamelrifaei.boks.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProfileScreen(model: ProfileViewModel, onBack: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf(false) }

    BarPage(stringResource(Res.string.profile), onBack) {
        val email = state.email
        if (email == null) {
            if (state.busy) CircularProgressIndicator()
            Messages(state.error, state.notice)
            if (!state.busy) MainButton(Res.string.try_again, busy = false, model::load)
        } else {
            Text(email, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FormField(
                Res.string.name,
                state.name,
                { model.edit { copy(name = it) } },
                enabled = !state.busy,
                autofill = ContentType.PersonFullName,
            )
            FormField(
                Res.string.phone,
                state.phone,
                { model.edit { copy(phone = it) } },
                enabled = !state.busy,
                keyboard = KeyboardType.Phone,
                autofill = ContentType.PhoneNumber,
                hint = Res.string.phone_hint,
            )
            Messages(state.error, state.notice)
            MainButton(Res.string.save, state.busy, model::save)
            LinkButton(Res.string.delete_account, !state.busy) { deleting = true }
        }
        LinkButton(Res.string.log_out, !state.busy, model::logout)
    }

    if (deleting) {
        DeleteDialog(
            onCancel = { deleting = false },
            onConfirm = { password ->
                deleting = false
                model.deleteAccount(password)
            },
        )
    }
}

@Composable
private fun DeleteDialog(onCancel: () -> Unit, onConfirm: (String) -> Unit) {
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.delete_account)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(Res.string.delete_text))
                PasswordField(Res.string.password, password, { password = it }, enabled = true)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(password) }, enabled = password.isNotEmpty()) {
                Text(
                    stringResource(Res.string.delete_account),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text(stringResource(Res.string.cancel)) }
        },
    )
}
