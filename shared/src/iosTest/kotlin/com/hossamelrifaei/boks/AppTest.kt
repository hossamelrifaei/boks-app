package com.hossamelrifaei.boks

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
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

        waitFor("My properties")
        press("Profile")
        waitFor("sam@example.com")
        press("Log out")
        waitFor("Forgot password?")
        assertEquals(
            listOf("POST /auth/register", "POST /auth/verify-email", "GET /me", "POST /auth/logout"),
            requests,
        )
    }

    @Test
    fun addsAPropertyAndOpensIt() = runComposeUiTest {
        var saved = false
        val property =
            """{"id":"p1","name":"Marina flat","type":"APARTMENT","status":"RENTED","countryCode":"AE","city":"Dubai","area":"Dubai Marina","address":null,"unitNumber":null,"sizeSqm":"85.47","currency":"AED","purchasePrice":"1250000","purchaseDate":"2021-03-15","currentValue":{"id":"v1","amount":"1600000","valuedOn":"2026-12-28"}}"""
        val app = container { path ->
            when (path) {
                "/auth/login" -> TOKENS to HttpStatusCode.OK
                "/properties" -> (if (saved) "[$property]" else "[]") to HttpStatusCode.OK
                "/properties/p1" -> property to HttpStatusCode.OK
                "/properties/p1/valuations" -> "[]" to HttpStatusCode.OK
                else -> "{}" to HttpStatusCode.NotFound
            }
        }
        setContent { App(app) }

        waitFor("Forgot password?")
        type("Email", "sam@example.com")
        type("Password", "a long password")
        press("Log in")
        waitFor("My properties")
        press("My properties")
        waitFor("No properties yet. Press + to add your first one.")
        onNodeWithContentDescription("Add property").performClick()

        waitFor("Location: Dubai")
        press("Save")
        waitFor("Enter a name of up to 100 characters.")
        type("Name", "Marina flat")
        press("Rented")
        type("Purchase price in AED (optional)", "1,250,000")
        saved = true
        press("Save")

        waitFor("AED 1,600,000")
        assertEquals(1, requests.count { it == "POST /properties" })
        press("Marina flat")
        waitFor("+AED 350,000 (+28.0%)")
        onNodeWithText("15 Mar 2021").assertExists()
        press("Edit")
        waitFor("Edit property")
        waitFor("1,250,000")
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
