package com.hossamelrifaei.boks

import com.hossamelrifaei.boks.data.AccountRepository
import com.hossamelrifaei.boks.data.ApiClient
import com.hossamelrifaei.boks.data.ApiException
import com.hossamelrifaei.boks.data.NetworkException
import com.hossamelrifaei.boks.data.SessionState
import com.hossamelrifaei.boks.data.SignedOutException
import com.hossamelrifaei.boks.data.TokenStore
import com.hossamelrifaei.boks.data.Tokens
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeTokenStore(var tokens: Tokens? = null) : TokenStore {
    override fun load() = tokens
    override fun save(tokens: Tokens) {
        this.tokens = tokens
    }

    override fun clear() {
        tokens = null
    }
}

private val OLD = Tokens("old-access", "old-refresh")
private val NEW = Tokens("new-access", "new-refresh")
private const val NEW_JSON =
    """{"accessToken":"new-access","refreshToken":"new-refresh","expiresIn":900}"""
private const val USER_JSON =
    """{"id":"1","email":"a@b.co","createdAt":"x","profile":{"displayName":"Sam","phone":null,"photoUrl":null,"language":"en"}}"""

private fun MockRequestHandleScope.json(
    body: String,
    status: HttpStatusCode = HttpStatusCode.OK,
) = respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

private val HttpRequestData.path get() = url.encodedPath
private val HttpRequestData.bearer get() = headers[HttpHeaders.Authorization]

private fun repository(
    store: TokenStore,
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> io.ktor.client.request.HttpResponseData,
) = AccountRepository(
    ApiClient(HttpClient(MockEngine { handler(it) }), "http://test", store),
    deviceName = "Test phone",
)

class AccountRepositoryTest {
    @Test
    fun loginSavesTokensAndSignsIn() = runTest {
        val store = FakeTokenStore()
        var sent = ""
        val account = repository(store) {
            sent = it.body.toByteArray().decodeToString()
            json(NEW_JSON)
        }
        assertEquals(SessionState.SignedOut, account.session.value)
        account.login("a@b.co", "secret")
        assertEquals("""{"email":"a@b.co","password":"secret","deviceName":"Test phone"}""", sent)
        assertEquals(NEW, store.tokens)
        assertIs<SessionState.SignedIn>(account.session.value)
    }

    @Test
    fun unverifiedLoginReportsItsCode() = runTest {
        val account = repository(FakeTokenStore()) {
            json("""{"statusCode":403,"code":"EMAIL_NOT_VERIFIED"}""", HttpStatusCode.Forbidden)
        }
        val error = assertFailsWith<ApiException> { account.login("a@b.co", "secret") }
        assertEquals("EMAIL_NOT_VERIFIED", error.code)
    }

    @Test
    fun manyRequestsRenewAnExpiredTokenOnlyOnce() = runTest {
        val store = FakeTokenStore(OLD)
        var renewals = 0
        val account = repository(store) {
            when {
                it.path == "/auth/refresh" -> {
                    renewals++
                    delay(50)
                    json(NEW_JSON)
                }

                it.bearer == "Bearer new-access" -> json(USER_JSON)
                else -> json("{}", HttpStatusCode.Unauthorized)
            }
        }
        val users = List(5) { async { account.user() } }.awaitAll()
        assertTrue(users.all { it.profile.displayName == "Sam" })
        assertEquals(1, renewals)
        assertEquals(NEW, store.tokens)
    }

    @Test
    fun rejectedRenewalSignsOut() = runTest {
        val store = FakeTokenStore(OLD)
        val account = repository(store) { json("{}", HttpStatusCode.Unauthorized) }
        assertFailsWith<SignedOutException> { account.user() }
        assertNull(store.tokens)
        assertEquals(SessionState.SignedOut, account.session.value)
    }

    @Test
    fun lostConnectionDuringRenewalKeepsTheUserSignedIn() = runTest {
        val store = FakeTokenStore(OLD)
        val account = repository(store) {
            if (it.path == "/auth/refresh") throw IllegalStateException("offline")
            json("{}", HttpStatusCode.Unauthorized)
        }
        assertFailsWith<NetworkException> { account.user() }
        assertEquals(OLD, store.tokens)
        assertIs<SessionState.SignedIn>(account.session.value)
    }

    @Test
    fun emptyPhoneIsSentAsNull() = runTest {
        var sent = ""
        val account = repository(FakeTokenStore(OLD)) {
            sent = it.body.toByteArray().decodeToString()
            json(USER_JSON)
        }
        account.updateProfile("Sam", phone = null)
        assertEquals("""{"displayName":"Sam","phone":null}""", sent)
    }

    @Test
    fun wrongPasswordKeepsTheAccountSignedIn() = runTest {
        val store = FakeTokenStore(OLD)
        val account = repository(store) { json("{}", HttpStatusCode.Forbidden) }
        assertFailsWith<ApiException> { account.deleteAccount("wrong") }
        assertEquals(OLD, store.tokens)
    }

    @Test
    fun logoutWorksOffline() = runTest {
        val store = FakeTokenStore(OLD)
        val account = repository(store) { throw IllegalStateException("offline") }
        account.logout()
        assertNull(store.tokens)
        assertEquals(SessionState.SignedOut, account.session.value)
    }
}
