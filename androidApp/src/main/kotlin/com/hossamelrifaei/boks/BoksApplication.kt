package com.hossamelrifaei.boks

import android.app.Application

class BoksApplication : Application() {
    val container by lazy {
        AppContainer(
            apiUrl = BuildConfig.API_URL,
            tokenStore = AndroidTokenStore(this),
            deviceName = androidDeviceName(),
        )
    }
}
