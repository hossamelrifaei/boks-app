package com.hossamelrifaei.boks

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.hossamelrifaei.boks.data.TokenStore
import com.hossamelrifaei.boks.data.Tokens
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val KEYSTORE = "AndroidKeyStore"
private const val KEY_ALIAS = "boks_tokens"
private const val ENTRY = "tokens"
private const val IV_BYTES = 12

/** Encrypts the tokens with a key that never leaves the Android Keystore. */
class AndroidTokenStore(context: Context) : TokenStore {
    private val preferences = context.getSharedPreferences("boks_session", Context.MODE_PRIVATE)

    override fun load(): Tokens? {
        val saved = preferences.getString(ENTRY, null) ?: return null
        return try {
            val bytes = Base64.decode(saved, Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes, 0, IV_BYTES))
            val json = cipher.doFinal(bytes, IV_BYTES, bytes.size - IV_BYTES).decodeToString()
            Json.decodeFromString(Tokens.serializer(), json)
        } catch (_: Exception) {
            // The key is gone or the data is damaged. The user logs in again.
            clear()
            null
        }
    }

    override fun save(tokens: Tokens) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val json = Json.encodeToString(Tokens.serializer(), tokens)
        val bytes = cipher.iv + cipher.doFinal(json.encodeToByteArray())
        // Written at once: losing a renewed token would sign the user out.
        preferences.edit()
            .putString(ENTRY, Base64.encodeToString(bytes, Base64.NO_WRAP))
            .commit()
    }

    override fun clear() {
        preferences.edit().remove(ENTRY).commit()
    }

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as SecretKey?)?.let { return it }
        val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        val spec = KeyGenParameterSpec.Builder(KEY_ALIAS, purposes)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }
}

fun androidDeviceName(): String = "${Build.MANUFACTURER} ${Build.MODEL}"
