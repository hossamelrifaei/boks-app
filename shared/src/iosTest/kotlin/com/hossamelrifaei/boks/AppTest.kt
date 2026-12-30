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

private const val EMPTY_HOME =
    """{"displayName":"Sam Lee","portfolios":[],"insights":[],"actions":{"active":[],"history":[]}}"""
private const val FULL_HOME =
    """{"displayName":"Sam Lee","portfolios":[{"currency":"AED","propertyCount":7,"withoutValueCount":0,"totalValue":"59050000","totalPurchasePrice":"47300000","gain":"11750000","gainPercent":"24.8","annualRent":"2337960","averageYield":"4.0"}],"insights":[{"kind":"VACANT","propertyId":"p1","propertyName":"Marina flat","currency":"AED","amount":"90000","percent":null,"date":null}],"actions":{"active":[{"id":"a1","title":"Renew the lease","dueOn":"2020-01-15","completedAt":null}],"history":[]}}"""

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

    /** The bottom bar does not scroll, so there is nothing to scroll to. */
    private fun ComposeUiTest.pressTab(label: String) =
        onNode(hasText(label) and hasClickAction()).performClick()

    private fun ComposeUiTest.waitFor(text: String) =
        waitUntilAtLeastOneExists(hasText(text), timeoutMillis = 10_000)

    @Test
    fun signUpVerifyThenLogOut() = runComposeUiTest {
        val app = container {
            when (it) {
                "/auth/verify-email" -> TOKENS to HttpStatusCode.OK
                "/home" -> EMPTY_HOME to HttpStatusCode.OK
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
        onNodeWithContentDescription("Profile").performClick()
        waitFor("sam@example.com")
        press("Log out")
        waitFor("Forgot password?")
        assertEquals(
            listOf("POST /auth/register", "POST /auth/verify-email", "GET /home", "GET /me", "POST /auth/logout"),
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
                "/home" -> EMPTY_HOME to HttpStatusCode.OK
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
    fun homeShowsThePortfolioAndCompletesAnAction() = runComposeUiTest {
        val app = container { path ->
            when (path) {
                "/auth/login" -> TOKENS to HttpStatusCode.OK
                "/home" -> FULL_HOME to HttpStatusCode.OK
                else -> "{}" to HttpStatusCode.OK
            }
        }
        setContent { App(app) }

        waitFor("Forgot password?")
        type("Email", "sam@example.com")
        type("Password", "a long password")
        press("Log in")

        waitFor("Welcome, Sam.")
        listOf(
            "AED 59,050,000",
            "+AED 11,750,000",
            "+24.8%",
            "AED 2,337,960",
            "Marina flat is empty. At your estimate, it could earn AED 90,000 a year.",
            "Overdue since 15 Jan 2020",
        ).forEach { onNodeWithText(it).assertExists() }

        onNodeWithContentDescription("Renew the lease").performScrollTo().performClick()
        waitUntil(timeoutMillis = 10_000) {
            "PATCH /actions/a1" in requests && requests.count { it == "GET /home" } == 2
        }
        pressTab("News")
        waitFor("Coming soon.")
        pressTab("Home")
        waitFor("Welcome, Sam.")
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
