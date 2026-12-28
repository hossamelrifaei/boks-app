package com.hossamelrifaei.boks

import com.hossamelrifaei.boks.data.TokenStore
import com.hossamelrifaei.boks.data.Tokens
import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val ENTRY = "tokens"

/** Keeps the tokens in the iOS Keychain. */
@OptIn(ExperimentalSettingsImplementation::class)
class IosTokenStore : TokenStore {
    private val keychain = KeychainSettings(service = "com.hossamelrifaei.boks.session")

    override fun load(): Tokens? {
        val saved = keychain.getStringOrNull(ENTRY) ?: return null
        return try {
            Json.decodeFromString(Tokens.serializer(), saved)
        } catch (_: SerializationException) {
            clear()
            null
        }
    }

    override fun save(tokens: Tokens) =
        keychain.putString(ENTRY, Json.encodeToString(Tokens.serializer(), tokens))

    override fun clear() = keychain.remove(ENTRY)
}
