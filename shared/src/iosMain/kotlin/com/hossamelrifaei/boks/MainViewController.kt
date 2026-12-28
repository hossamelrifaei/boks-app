package com.hossamelrifaei.boks

import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSBundle
import platform.UIKit.UIDevice
import platform.UIKit.UIViewController

private val container by lazy {
    AppContainer(
        // Set in iosApp/Configuration/Config.xcconfig.
        apiUrl = NSBundle.mainBundle.objectForInfoDictionaryKey("API_URL") as String,
        tokenStore = IosTokenStore(),
        deviceName = UIDevice.currentDevice.model,
    )
}

fun MainViewController(): UIViewController = ComposeUIViewController { App(container) }
