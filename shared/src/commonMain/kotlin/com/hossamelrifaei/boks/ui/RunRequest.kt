package com.hossamelrifaei.boks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hossamelrifaei.boks.data.SignedOutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

/** Runs a request and turns whatever goes wrong into a message. */
internal fun ViewModel.runRequest(
    onError: (StringResource) -> Unit,
    onEnd: () -> Unit,
    action: suspend () -> Unit,
) {
    viewModelScope.launch {
        try {
            action()
        } catch (e: CancellationException) {
            throw e
        } catch (_: SignedOutException) {
            // The app shows the login screen by itself.
        } catch (e: Exception) {
            onError(errorMessage(e))
        } finally {
            onEnd()
        }
    }
}
