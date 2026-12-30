package com.hossamelrifaei.boks.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/** The server answered with an error. */
class ApiException(val status: Int, val code: String?) : Exception("HTTP $status")

/** The server could not be reached. */
class NetworkException(cause: Throwable) : Exception(cause)

/** The user has to log in again. */
class SignedOutException : Exception()

sealed interface SessionState {
    data object SignedOut : SessionState

    /** The number changes with each login, so screens never show old data. */
    data class SignedIn(val number: Int) : SessionState
}

class ApiClient(
    client: HttpClient,
    private val baseUrl: String,
    private val store: TokenStore,
) {
    private val http = client.config {
        expectSuccess = false
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            requestTimeoutMillis = 20_000
        }
    }
    private val refreshing = Mutex()
    private var logins = 0

    private val _session = MutableStateFlow(
        if (store.load() == null) SessionState.SignedOut else SessionState.SignedIn(logins),
    )
    val session: StateFlow<SessionState> = _session.asStateFlow()

    fun signIn(tokens: Tokens) {
        store.save(tokens)
        _session.value = SessionState.SignedIn(++logins)
    }

    fun signOut() {
        store.clear()
        _session.value = SessionState.SignedOut
    }

    fun refreshToken(): String? = store.load()?.refreshToken

    /** A request that needs no login. */
    suspend fun send(method: HttpMethod, path: String, body: Any? = null): HttpResponse =
        execute(method, path, body, accessToken = null).orThrow()

    /** A request as the signed-in user. Renews an expired access token once. */
    suspend fun sendSignedIn(method: HttpMethod, path: String, body: Any? = null): HttpResponse {
        val tokens = store.load() ?: throw SignedOutException()
        val response = execute(method, path, body, tokens.accessToken)
        if (response.status.value != 401) return response.orThrow()

        val renewed = renew(expired = tokens)
        val retry = execute(method, path, body, renewed.accessToken)
        if (retry.status.value == 401) {
            signOut()
            throw SignedOutException()
        }
        return retry.orThrow()
    }

    /**
     * The server accepts each refresh token once and ends the session if it sees
     * one twice. So only one request renews at a time, and it is never
     * cancelled halfway, such as when the user leaves the screen.
     */
    private suspend fun renew(expired: Tokens): Tokens = withContext(NonCancellable) {
        refreshing.withLock {
            val current = store.load() ?: throw SignedOutException()
            if (current != expired) return@withLock current

            val response = execute(
                HttpMethod.Post,
                "/auth/refresh",
                RefreshTokenRequest(current.refreshToken),
                accessToken = null,
            )
            if (response.status.value == 401) {
                signOut()
                throw SignedOutException()
            }
            val renewed = response.orThrow().body<Tokens>()
            // The user may have logged out while this was running.
            if (store.load() != current) throw SignedOutException()
            store.save(renewed)
            renewed
        }
    }

    private suspend fun execute(
        method: HttpMethod,
        path: String,
        body: Any?,
        accessToken: String?,
    ): HttpResponse = try {
        http.request {
            url(baseUrl + path)
            this.method = method
            if (accessToken != null) bearerAuth(accessToken)
            if (body != null) jsonBody(body)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw NetworkException(e)
    }

    private fun HttpRequestBuilder.jsonBody(body: Any) {
        contentType(ContentType.Application.Json)
        // Each type is named, because iOS cannot look them up at run time.
        when (body) {
            is RegisterRequest -> setBody(body)
            is LoginRequest -> setBody(body)
            is VerifyEmailRequest -> setBody(body)
            is EmailRequest -> setBody(body)
            is ResetPasswordRequest -> setBody(body)
            is RefreshTokenRequest -> setBody(body)
            is UpdateProfileRequest -> setBody(body)
            is PasswordRequest -> setBody(body)
            is CreatePropertyRequest -> setBody(body)
            is UpdatePropertyRequest -> setBody(body)
            is SaveValuationRequest -> setBody(body)
            is CreateActionRequest -> setBody(body)
            is CompleteActionRequest -> setBody(body)
            else -> error("Add ${body::class.simpleName} to jsonBody")
        }
    }

    private suspend fun HttpResponse.orThrow(): HttpResponse {
        if (status.isSuccess()) return this
        val code = try {
            body<ErrorResponse>().code
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        throw ApiException(status.value, code)
    }
}
