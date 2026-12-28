package com.hossamelrifaei.boks

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hossamelrifaei.boks.data.SessionState
import com.hossamelrifaei.boks.ui.AuthFlow
import com.hossamelrifaei.boks.ui.AuthViewModel
import com.hossamelrifaei.boks.ui.ProfileScreen
import com.hossamelrifaei.boks.ui.ProfileViewModel

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F5F5B),
    onPrimary = Color.White,
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD3CC),
    onPrimary = Color(0xFF003735),
)

@Composable
fun App(container: AppContainer) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
        Surface {
            val session by container.account.session.collectAsStateWithLifecycle()
            when (val current = session) {
                SessionState.SignedOut ->
                    AuthFlow(viewModel { AuthViewModel(container.account) })

                is SessionState.SignedIn ->
                    // A new key for each login, so one user never sees another's data.
                    ProfileScreen(
                        viewModel(key = "profile-${current.number}") {
                            ProfileViewModel(container.account)
                        },
                    )
            }
        }
    }
}
