package com.hossamelrifaei.boks

import com.hossamelrifaei.boks.data.AccountRepository
import com.hossamelrifaei.boks.data.ApiClient
import com.hossamelrifaei.boks.data.HomeRepository
import com.hossamelrifaei.boks.data.PropertyRepository
import com.hossamelrifaei.boks.data.TokenStore
import io.ktor.client.HttpClient

/** Creates the objects that live as long as the app does. */
class AppContainer(
    apiUrl: String,
    tokenStore: TokenStore,
    deviceName: String,
    client: HttpClient = HttpClient(),
) {
    private val api = ApiClient(client, apiUrl, tokenStore)

    val home = HomeRepository(api)
    val properties = PropertyRepository(api)
    val account = AccountRepository(
        api = api,
        deviceName = deviceName.take(100),
    )
}
