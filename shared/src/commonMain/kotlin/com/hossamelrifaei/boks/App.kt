package com.hossamelrifaei.boks

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hossamelrifaei.boks.data.SessionState
import com.hossamelrifaei.boks.ui.AuthFlow
import com.hossamelrifaei.boks.ui.AuthViewModel
import com.hossamelrifaei.boks.ui.BoksTheme
import com.hossamelrifaei.boks.ui.SignedInFlow

@Composable
fun App(container: AppContainer) {
    BoksTheme {
        Surface {
            val session by container.account.session.collectAsStateWithLifecycle()
            when (val current = session) {
                SessionState.SignedOut ->
                    AuthFlow(viewModel { AuthViewModel(container.account) })

                // A new key for each login, so one user never sees another's data.
                is SessionState.SignedIn -> key(current.number) { SignedInFlow(container) }
            }
        }
    }
}
