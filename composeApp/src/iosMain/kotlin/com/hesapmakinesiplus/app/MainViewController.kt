package com.hesapmakinesiplus.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.ComposeUIViewController
import com.hesapmakinesiplus.app.data.local.IosHistoryDataSource
import com.hesapmakinesiplus.app.data.local.IosPreferencesDataSource
import com.hesapmakinesiplus.app.data.remote.IosCurrencyHttpClient
import com.hesapmakinesiplus.app.data.remote.MultiplatformCurrencyRepository
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.platform.IosPlatformDecimalFactory
import com.hesapmakinesiplus.app.platform.LocalIosToastNotifier
import com.hesapmakinesiplus.app.ui.HesapMakinesiAppContent
import com.hesapmakinesiplus.app.ui.SharedAppController
import platform.UIKit.UIViewController

/**
 * iOS UIKit entry point returning a Compose Multiplatform `UIViewController`.
 * Invoked by `iosApp/iosApp/ContentView.swift` via `ComposeApp.framework`.
 */
@Suppress("unused", "FunctionName")
fun MainViewController(
    onThemeChanged: (String) -> Unit = {}
): UIViewController = ComposeUIViewController {
    val scope = rememberCoroutineScope()
    val prefs = remember { IosPreferencesDataSource() }
    val history = remember { IosHistoryDataSource() }
    val httpClient = remember { IosCurrencyHttpClient() }
    val currencyRepo = remember {
        MultiplatformCurrencyRepository(
            preferences = prefs,
            fetchUrl = { url -> httpClient.fetchText(url) }
        )
    }
    val controller = remember {
        SharedAppController(
            prefs = prefs,
            historyDb = history,
            currencyRepo = currencyRepo,
            scope = scope,
            decimalFactory = IosPlatformDecimalFactory
        )
    }

    var activeToast by remember { mutableStateOf<String?>(null) }
    val themeMode by controller.themeMode.collectAsState()
    val isDark = themeMode == AppThemeMode.DARK

    SideEffect {
        onThemeChanged(if (isDark) "dark" else "light")
    }

    CompositionLocalProvider(LocalIosToastNotifier provides { msg -> activeToast = msg }) {
        HesapMakinesiAppContent(
            controller = controller,
            toastMessage = activeToast,
            onToastShown = { activeToast = null }
        )
    }
}
