package com.hesapmakinesiplus.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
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
import com.hesapmakinesiplus.app.ui.theme.LocalPlusPalette
import kotlinx.coroutines.delay

/**
 * Shared Compose Multiplatform root UI rendering all screens with identical light/dark purple styling,
 * RTL handling for Arabic, Dynamic Island / safe-area insets, IME keyboard avoidance, and optional
 * multiplatform toast capsule overlay.
 */
@Composable
fun HesapMakinesiAppContent(
    controller: SharedAppController,
    toastMessage: String? = null,
    onToastShown: () -> Unit = {}
) {
    val language by controller.language.collectAsState()
    val themeMode by controller.themeMode.collectAsState()
    val angleMode by controller.angleMode.collectAsState()
    val hapticsEnabled by controller.hapticsEnabled.collectAsState()
    val currentTab by controller.currentTab.collectAsState()
    val converterSubScreen by controller.converterSubScreen.collectAsState()
    val calcState by controller.calcState.collectAsState()
    val historyItems by controller.historyItems.collectAsState()
    val exchangeRates by controller.exchangeRates.collectAsState()

    val isDark = themeMode == AppThemeMode.DARK
    val strings = stringsFor(language)
    var openPlusModalOnSettings by remember { mutableStateOf(false) }

    HesapMakinesiPlusTheme(darkTheme = isDark) {
        val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
        val focusManager = LocalFocusManager.current
        val palette = LocalPlusPalette.current

        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            AmbientBackground {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { focusManager.clearFocus() }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .imePadding()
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
                                        onDigit = controller::onDigit,
                                        onDecimal = controller::onDecimal,
                                        onOperator = controller::onOperator,
                                        onPercent = controller::onPercent,
                                        onBackspace = controller::onBackspace,
                                        onClear = controller::onClear,
                                        onEquals = controller::onEquals,
                                        onToggleScientific = controller::toggleScientificMode,
                                        onToggleAngleMode = controller::toggleAngleMode,
                                        onToggleInverse = controller::toggleInverseTrig,
                                        onScientificToken = controller::onScientificToken,
                                        onHistoryClick = { controller.selectTab(MainTab.HISTORY) },
                                        onSettingsClick = { controller.selectTab(MainTab.SETTINGS) }
                                    )
                                }
                                MainTab.HISTORY -> HistoryScreen(
                                    items = historyItems,
                                    strings = strings,
                                    onSelectItem = controller::loadFromHistory,
                                    onDeleteItem = controller::deleteHistoryItem,
                                    onClearAll = controller::clearAllHistory,
                                    onBack = { controller.selectTab(MainTab.CALCULATOR) }
                                )
                                MainTab.CONVERTERS -> when (converterSubScreen) {
                                    ConverterSubScreen.HUB -> ConvertersHubScreen(
                                        strings = strings,
                                        onOpenTool = controller::openConverterTool,
                                        onBack = { controller.selectTab(MainTab.SETTINGS) }
                                    )
                                    ConverterSubScreen.CURRENCY -> CurrencyConverterScreen(
                                        ratesState = exchangeRates,
                                        initialPair = controller.getLastCurrencyPair(),
                                        language = language,
                                        strings = strings,
                                        convertFn = controller::convertCurrency,
                                        onPairChanged = controller::saveCurrencyPair,
                                        onRefresh = controller::refreshCurrencies,
                                        onBack = controller::backToConvertersHub
                                    )
                                    ConverterSubScreen.UNIT -> UnitConverterScreen(
                                        language = language,
                                        strings = strings,
                                        onBack = controller::backToConvertersHub
                                    )
                                    ConverterSubScreen.PERCENTAGE -> PercentageScreen(
                                        language = language,
                                        strings = strings,
                                        onBack = controller::backToConvertersHub
                                    )
                                    ConverterSubScreen.DISCOUNT -> DiscountScreen(
                                        language = language,
                                        strings = strings,
                                        onBack = controller::backToConvertersHub
                                    )
                                    ConverterSubScreen.LOAN -> LoanScreen(
                                        language = language,
                                        strings = strings,
                                        onBack = controller::backToConvertersHub
                                    )
                                    ConverterSubScreen.VAT -> VatScreen(
                                        language = language,
                                        strings = strings,
                                        onBack = controller::backToConvertersHub
                                    )
                                }
                                MainTab.SETTINGS -> SettingsScreen(
                                    language = language,
                                    themeMode = themeMode,
                                    hapticsEnabled = hapticsEnabled,
                                    strings = strings,
                                    onSelectLanguage = controller::setLanguage,
                                    onSelectTheme = controller::setThemeMode,
                                    onToggleHaptics = controller::setHapticsEnabled,
                                    onOpenConverters = {
                                        controller.backToConvertersHub()
                                        controller.selectTab(MainTab.CONVERTERS)
                                    },
                                    onBack = { controller.selectTab(MainTab.CALCULATOR) },
                                    openPlusModalTrigger = openPlusModalOnSettings,
                                    onConsumePlusModalTrigger = { openPlusModalOnSettings = false }
                                )
                            }
                        }
                    }

                    LaunchedEffect(toastMessage) {
                        if (toastMessage != null) {
                            delay(2200)
                            onToastShown()
                        }
                    }

                    AnimatedVisibility(
                        visible = toastMessage != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .safeDrawingPadding()
                            .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .shadow(8.dp, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .background(palette.accentPurple)
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = toastMessage.orEmpty(),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
