package com.hossamelrifaei.boks

import com.hossamelrifaei.boks.data.AccountRepository
import com.hossamelrifaei.boks.data.ApiClient
import com.hossamelrifaei.boks.data.TokenStore
import io.ktor.client.HttpClient

/** Creates the objects that live as long as the app does. */
class AppContainer(
    apiUrl: String,
    tokenStore: TokenStore,
    deviceName: String,
    client: HttpClient = HttpClient(),
) {
    val account = AccountRepository(
        api = ApiClient(client, apiUrl, tokenStore),
        deviceName = deviceName.take(100),
    )
}
