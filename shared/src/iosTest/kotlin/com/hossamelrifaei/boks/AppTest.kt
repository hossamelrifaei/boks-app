package com.hossamelrifaei.boks

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import com.hossamelrifaei.boks.data.TokenStore
import com.hossamelrifaei.boks.data.Tokens
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals

private const val TOKENS = """{"accessToken":"a","refreshToken":"r","expiresIn":900}"""
private const val USER =
    """{"id":"1","email":"sam@example.com","profile":{"displayName":"Sam","phone":null,"language":"en"}}"""

private class MemoryTokenStore : TokenStore {
    private var tokens: Tokens? = null
    override fun load() = tokens
    override fun save(tokens: Tokens) {
        this.tokens = tokens
    }

    override fun clear() {
        tokens = null
    }
}

/** Uses the real screens with a pretend server. */
@OptIn(ExperimentalTestApi::class)
class AppTest {
    private val requests = mutableListOf<String>()

    private fun container(answer: (String) -> Pair<String, HttpStatusCode>) = AppContainer(
        apiUrl = "http://test",
        tokenStore = MemoryTokenStore(),
        deviceName = "Test phone",
        client = HttpClient(
            MockEngine { request ->
                requests += "${request.method.value} ${request.url.encodedPath}"
                val (body, status) = answer(request.url.encodedPath)
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            },
        ),
    )

    private fun ComposeUiTest.type(label: String, text: String) =
        onNode(hasText(label) and hasSetTextAction()).performScrollTo().performTextInput(text)

    private fun ComposeUiTest.press(label: String) =
        onNode(hasText(label) and hasClickAction()).performScrollTo().performClick()

    private fun ComposeUiTest.waitFor(text: String) =
        waitUntilAtLeastOneExists(hasText(text), timeoutMillis = 10_000)

    @Test
    fun signUpVerifyThenLogOut() = runComposeUiTest {
        val app = container {
            when (it) {
                "/auth/verify-email" -> TOKENS to HttpStatusCode.OK
                "/me" -> USER to HttpStatusCode.OK
                else -> "" to HttpStatusCode.Accepted
            }
        }
        setContent { App(app) }

        waitFor("Forgot password?")
        press("Create account")
        waitFor("I already have an account")
        type("Name", "Sam")
        type("Email", "sam@example.com")
        type("Password", "a long password")
        press("Create account")

        waitFor("Check your email")
        type("Code", "12345678")
        press("Verify")

        waitFor("sam@example.com")
        press("Log out")
        waitFor("Forgot password?")
        assertEquals(
            listOf("POST /auth/register", "POST /auth/verify-email", "GET /me", "POST /auth/logout"),
            requests,
        )
    }

    @Test
    fun wrongPasswordShowsAnError() = runComposeUiTest {
        val app = container { "{}" to HttpStatusCode.Unauthorized }
        setContent { App(app) }

        waitFor("Forgot password?")
        type("Email", "sam@example.com")
        type("Password", "wrong")
        press("Log in")
        waitFor("Wrong email or password.")
        onNodeWithText("Forgot password?").assertExists()
    }
}
