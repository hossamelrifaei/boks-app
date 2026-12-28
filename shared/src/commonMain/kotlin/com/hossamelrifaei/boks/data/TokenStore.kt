package com.hossamelrifaei.boks.data

/** Keeps the login tokens in the phone's secure storage. */
interface TokenStore {
    fun load(): Tokens?
    fun save(tokens: Tokens)
    fun clear()
}
