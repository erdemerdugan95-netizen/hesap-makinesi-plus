package com.hesapmakinesiplus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.ui.AppViewModel
import com.hesapmakinesiplus.app.ui.ConverterSubScreen
import com.hesapmakinesiplus.app.ui.components.AmbientBackground
import com.hesapmakinesiplus.app.ui.components.MainTab
import com.hesapmakinesiplus.app.ui.screens.CalculatorScreen
import com.hesapmakinesiplus.app.ui.screens.ConvertersHubScreen
import com.hesapmakinesiplus.app.ui.screens.CurrencyConverterScreen
import com.hesapmakinesiplus.app.ui.screens.DiscountScreen
import com.hesapmakinesiplus.app.ui.screens.HistoryScreen
import com.hesapmakinesiplus.app.ui.screens.LoanScreen
import com.hesapmakinesiplus.app.ui.screens.PercentageScreen
import com.hesapmakinesiplus.app.ui.screens.SettingsScreen
import com.hesapmakinesiplus.app.ui.screens.UnitConverterScreen
import com.hesapmakinesiplus.app.ui.screens.VatScreen
import com.hesapmakinesiplus.app.ui.strings.stringsFor
import com.hesapmakinesiplus.app.ui.theme.HesapMakinesiPlusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel()
            val themeMode by vm.themeMode.collectAsState()
            val isDark = themeMode == AppThemeMode.DARK

            SideEffect {
                val transparent = Color.Transparent.toArgb()
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(transparent)
                    } else {
                        SystemBarStyle.light(transparent, transparent)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(transparent)
                    } else {
                        SystemBarStyle.light(transparent, transparent)
                    }
                )
            }

            HesapMakinesiPlusTheme(darkTheme = isDark) {
                HesapMakinesiRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun HesapMakinesiRoot(vm: AppViewModel) {
    val language by vm.language.collectAsState()
    val themeMode by vm.themeMode.collectAsState()
    val angleMode by vm.angleMode.collectAsState()
    val hapticsEnabled by vm.hapticsEnabled.collectAsState()
    val currentTab by vm.currentTab.collectAsState()
    val converterSubScreen by vm.converterSubScreen.collectAsState()
    val calcState by vm.calcState.collectAsState()
    val historyItems by vm.historyItems.collectAsState()
    val exchangeRates by vm.exchangeRates.collectAsState()

    val strings = stringsFor(language)
    var openPlusModalOnSettings by remember { mutableStateOf(false) }

    BackHandler(enabled = currentTab != MainTab.CALCULATOR || converterSubScreen != ConverterSubScreen.HUB) {
        if (currentTab == MainTab.CONVERTERS && converterSubScreen != ConverterSubScreen.HUB) {
            vm.backToConvertersHub()
        } else if (currentTab == MainTab.CONVERTERS) {
            vm.selectTab(MainTab.SETTINGS)
        } else if (currentTab != MainTab.CALCULATOR) {
            vm.selectTab(MainTab.CALCULATOR)
        }
    }

    val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        AmbientBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        MainTab.CALCULATOR -> CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            CalculatorScreen(
                                state = calcState,
                                language = language,
                                angleMode = angleMode,
                                hapticsEnabled = hapticsEnabled,
                                strings = strings,
                                onDigit = vm::onDigit,
                                onDecimal = vm::onDecimal,
                                onOperator = vm::onOperator,
                                onPercent = vm::onPercent,
                                onBackspace = vm::onBackspace,
                                onClear = vm::onClear,
                                onEquals = vm::onEquals,
                                onToggleScientific = vm::toggleScientificMode,
                                onToggleAngleMode = vm::toggleAngleMode,
                                onToggleInverse = vm::toggleInverseTrig,
                                onScientificToken = vm::onScientificToken,
                                onHistoryClick = { vm.selectTab(MainTab.HISTORY) },
                                onSettingsClick = { vm.selectTab(MainTab.SETTINGS) }
                            )
                        }
                    MainTab.HISTORY -> HistoryScreen(
                        items = historyItems,
                        strings = strings,
                        onSelectItem = vm::loadFromHistory,
                        onDeleteItem = vm::deleteHistoryItem,
                        onClearAll = vm::clearAllHistory,
                        onBack = { vm.selectTab(MainTab.CALCULATOR) }
                    )
                    MainTab.CONVERTERS -> when (converterSubScreen) {
                        ConverterSubScreen.HUB -> ConvertersHubScreen(
                            strings = strings,
                            onOpenTool = vm::openConverterTool,
                            onBack = { vm.selectTab(MainTab.SETTINGS) }
                        )
                        ConverterSubScreen.CURRENCY -> CurrencyConverterScreen(
                            ratesState = exchangeRates,
                            initialPair = vm.getLastCurrencyPair(),
                            language = language,
                            strings = strings,
                            convertFn = vm.currencyRepo::convert,
                            onPairChanged = vm::saveCurrencyPair,
                            onRefresh = vm::refreshCurrencies,
                            onBack = vm::backToConvertersHub
                        )
                        ConverterSubScreen.UNIT -> UnitConverterScreen(
                            language = language,
                            strings = strings,
                            onBack = vm::backToConvertersHub
                        )
                        ConverterSubScreen.PERCENTAGE -> PercentageScreen(
                            language = language,
                            strings = strings,
                            onBack = vm::backToConvertersHub
                        )
                        ConverterSubScreen.DISCOUNT -> DiscountScreen(
                            language = language,
                            strings = strings,
                            onBack = vm::backToConvertersHub
                        )
                        ConverterSubScreen.LOAN -> LoanScreen(
                            language = language,
                            strings = strings,
                            onBack = vm::backToConvertersHub
                        )
                        ConverterSubScreen.VAT -> VatScreen(
                            language = language,
                            strings = strings,
                            onBack = vm::backToConvertersHub
                        )
                    }
                    MainTab.SETTINGS -> SettingsScreen(
                        language = language,
                        themeMode = themeMode,
                        hapticsEnabled = hapticsEnabled,
                        strings = strings,
                        onSelectLanguage = vm::setLanguage,
                        onSelectTheme = vm::setThemeMode,
                        onToggleHaptics = vm::setHapticsEnabled,
                        onOpenConverters = {
                            vm.backToConvertersHub()
                            vm.selectTab(MainTab.CONVERTERS)
                        },
                        onBack = { vm.selectTab(MainTab.CALCULATOR) },
                        openPlusModalTrigger = openPlusModalOnSettings,
                        onConsumePlusModalTrigger = { openPlusModalOnSettings = false }
                    )
                }
            }
        }
    }
    }
}
