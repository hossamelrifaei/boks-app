package com.hossamelrifaei.boks.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hossamelrifaei.boks.resources.*
import org.jetbrains.compose.resources.stringResource

private const val LOGIN = "login"
private const val REGISTER = "register"
private const val VERIFY = "verify"
private const val FORGOT = "forgot"
private const val RESET = "reset"

@Composable
fun AuthFlow(model: AuthViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val navigation = rememberNavController()

    fun open(route: String) = navigation.navigate(route) { launchSingleTop = true }

    fun toLogin() {
        model.clearSecrets()
        navigation.popBackStack(LOGIN, inclusive = false)
    }

    // After Android closes the app in the background, the typed email is gone.
    LaunchedEffect(Unit) {
        if (model.state.value.email.isEmpty()) navigation.popBackStack(LOGIN, inclusive = false)
    }

    NavHost(navigation, startDestination = LOGIN) {
        composable(LOGIN) {
            LoginScreen(
                state,
                model,
                onRegister = { model.clearSecrets(); open(REGISTER) },
                onForgot = { model.clearSecrets(); open(FORGOT) },
                onUnverified = { open(VERIFY) },
            )
        }
        composable(REGISTER) { RegisterScreen(state, model, { open(VERIFY) }, ::toLogin) }
        composable(VERIFY) { VerifyScreen(state, model, ::toLogin) }
        composable(FORGOT) { ForgotScreen(state, model, { open(RESET) }, ::toLogin) }
        composable(RESET) {
            ResetScreen(
                state,
                model,
                onDone = { navigation.popBackStack(LOGIN, inclusive = false) },
                onBack = ::toLogin,
            )
        }
    }
}

@Composable
private fun EmailField(state: AuthUiState, model: AuthViewModel) = FormField(
    Res.string.email,
    state.email,
    { model.edit { copy(email = it) } },
    enabled = !state.busy,
    keyboard = KeyboardType.Email,
    autofill = ContentType.EmailAddress,
)

@Composable
private fun CodeField(state: AuthUiState, model: AuthViewModel) = FormField(
    Res.string.code,
    state.code,
    { typed -> model.edit { copy(code = typed.filter { it in '0'..'9' }.take(8)) } },
    enabled = !state.busy,
    keyboard = KeyboardType.Number,
)

@Composable
private fun LoginScreen(
    state: AuthUiState,
    model: AuthViewModel,
    onRegister: () -> Unit,
    onForgot: () -> Unit,
    onUnverified: () -> Unit,
) = FormPage(stringResource(Res.string.log_in)) {
    EmailField(state, model)
    PasswordField(
        Res.string.password,
        state.password,
        { model.edit { copy(password = it) } },
        enabled = !state.busy,
    )
    Messages(state.error, state.notice)
    MainButton(Res.string.log_in, state.busy) { model.login(onUnverified) }
    LinkButton(Res.string.forgot_password, !state.busy, onForgot)
    LinkButton(Res.string.create_account, !state.busy, onRegister)
}

@Composable
private fun RegisterScreen(
    state: AuthUiState,
    model: AuthViewModel,
    onCodeSent: () -> Unit,
    onBack: () -> Unit,
) = FormPage(stringResource(Res.string.create_account)) {
    FormField(
        Res.string.name,
        state.name,
        { model.edit { copy(name = it) } },
        enabled = !state.busy,
        autofill = ContentType.PersonFullName,
    )
    EmailField(state, model)
    PasswordField(
        Res.string.password,
        state.password,
        { model.edit { copy(password = it) } },
        enabled = !state.busy,
        isNew = true,
        hint = Res.string.password_hint,
    )
    Messages(state.error, state.notice)
    MainButton(Res.string.create_account, state.busy) { model.register(onCodeSent) }
    LinkButton(Res.string.have_account, !state.busy, onBack)
}

@Composable
private fun VerifyScreen(state: AuthUiState, model: AuthViewModel, onBack: () -> Unit) =
    FormPage(stringResource(Res.string.verify_title)) {
        Text(stringResource(Res.string.verify_text, state.email.trim()))
        CodeField(state, model)
        Messages(state.error, state.notice)
        MainButton(Res.string.verify, state.busy, model::verifyEmail)
        LinkButton(Res.string.send_new_code, !state.busy, model::resendCode)
        LinkButton(Res.string.back, !state.busy, onBack)
    }

@Composable
private fun ForgotScreen(
    state: AuthUiState,
    model: AuthViewModel,
    onCodeSent: () -> Unit,
    onBack: () -> Unit,
) = FormPage(stringResource(Res.string.reset_title)) {
    Text(stringResource(Res.string.reset_text))
    EmailField(state, model)
    Messages(state.error, state.notice)
    MainButton(Res.string.send_code, state.busy) { model.forgotPassword(onCodeSent) }
    LinkButton(Res.string.back, !state.busy, onBack)
}

@Composable
private fun ResetScreen(
    state: AuthUiState,
    model: AuthViewModel,
    onDone: () -> Unit,
    onBack: () -> Unit,
) = FormPage(stringResource(Res.string.reset_title)) {
    Text(stringResource(Res.string.reset_code_text, state.email.trim()))
    CodeField(state, model)
    PasswordField(
        Res.string.new_password,
        state.password,
        { model.edit { copy(password = it) } },
        enabled = !state.busy,
        isNew = true,
        hint = Res.string.password_hint,
    )
    Messages(state.error, state.notice)
    MainButton(Res.string.set_password, state.busy) { model.resetPassword(onDone) }
    LinkButton(Res.string.back, !state.busy, onBack)
}
