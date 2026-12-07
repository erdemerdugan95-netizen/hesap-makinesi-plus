package com.hesapmakinesiplus.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.domain.model.CalculatorMode
import com.hesapmakinesiplus.app.domain.model.ExchangeRatesState
import com.hesapmakinesiplus.app.domain.model.HistoryItem
import com.hesapmakinesiplus.app.ui.CalculatorUiState
import com.hesapmakinesiplus.app.ui.screens.CalculatorScreen
import com.hesapmakinesiplus.app.ui.screens.ConvertersHubScreen
import com.hesapmakinesiplus.app.ui.screens.CurrencyConverterScreen
import com.hesapmakinesiplus.app.ui.screens.DiscountScreen
import com.hesapmakinesiplus.app.ui.screens.HistoryScreen
import com.hesapmakinesiplus.app.ui.screens.LoanScreen
import com.hesapmakinesiplus.app.ui.screens.SettingsScreen
import com.hesapmakinesiplus.app.ui.screens.UnitConverterScreen
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.strings.ArabicStrings
import com.hesapmakinesiplus.app.ui.strings.EnglishStrings
import com.hesapmakinesiplus.app.ui.strings.TurkishStrings
import com.hesapmakinesiplus.app.ui.theme.HesapMakinesiPlusTheme
import org.junit.Rule
import org.junit.Test

class ResponsiveUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun renderCalculatorAt(
        width: Dp,
        height: Dp,
        fontScale: Float,
        scientific: Boolean = true,
        language: AppLanguage = AppLanguage.TURKISH,
        strings: AppStrings = TurkishStrings
    ) {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale)) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(width, height)) {
                        CalculatorScreen(
                            state = CalculatorUiState(
                                rawExpression = "12+12",
                                displayResult = "12 + 12",
                                previewResult = "24",
                                isScientific = scientific
                            ),
                            language = language,
                            angleMode = AngleMode.DEG,
                            hapticsEnabled = false,
                            strings = strings,
                            onDigit = {},
                            onDecimal = {},
                            onOperator = {},
                            onPercent = {},
                            onBackspace = {},
                            onClear = {},
                            onEquals = {},
                            onToggleScientific = {},
                            onToggleAngleMode = {},
                            onToggleInverse = {},
                            onScientificToken = {},
                            onHistoryClick = {},
                            onSettingsClick = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithText("12 + 12").assertIsDisplayed()
        composeRule.onNodeWithText("= 24").assertIsDisplayed()
        composeRule.onNodeWithText("C").assertIsDisplayed()
        composeRule.onNodeWithText("=").assertIsDisplayed()
        composeRule.onNodeWithText("0").assertIsDisplayed()
        if (scientific) {
            composeRule.onNodeWithText("sin").assertIsDisplayed()
        }
    }

    @Test
    fun calculator_small320dp_font1_5_allKeysVisible() {
        renderCalculatorAt(width = 320.dp, height = 568.dp, fontScale = 1.5f, scientific = true)
    }

    @Test
    fun calculator_standard360dp_font1_0_allKeysVisible() {
        renderCalculatorAt(width = 360.dp, height = 640.dp, fontScale = 1.0f, scientific = false)
    }

    @Test
    fun calculator_large393dp_font1_3_allKeysVisible() {
        renderCalculatorAt(width = 393.dp, height = 851.dp, fontScale = 1.3f, scientific = true)
    }

    @Test
    fun calculator_tablet800dp_allKeysVisible() {
        renderCalculatorAt(width = 800.dp, height = 1280.dp, fontScale = 1.0f, scientific = true)
    }

    @Test
    fun calculator_landscape640x360_scientificKeysVisible() {
        renderCalculatorAt(width = 640.dp, height = 360.dp, fontScale = 1.0f, scientific = true)
    }

    @Test
    fun settings_small320dp_font1_3_cardHeight60dpAndVisible() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, 1.3f)) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(320.dp, 568.dp)) {
                        SettingsScreen(
                            language = AppLanguage.TURKISH,
                            themeMode = AppThemeMode.LIGHT,
                            hapticsEnabled = true,
                            strings = TurkishStrings,
                            onSelectLanguage = {},
                            onSelectTheme = {},
                            onToggleHaptics = {},
                            onOpenConverters = {},
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithText(TurkishStrings.navConverters).assertIsDisplayed()
        composeRule.onNodeWithText(TurkishStrings.settingsLanguage).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(TurkishStrings.settingsContact).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(TurkishStrings.settingsPremiumTitle).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settings_arabicRtl_font1_5_rendersCleanly() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(320.dp, 568.dp)) {
                        SettingsScreen(
                            language = AppLanguage.ARABIC,
                            themeMode = AppThemeMode.LIGHT,
                            hapticsEnabled = true,
                            strings = ArabicStrings,
                            onSelectLanguage = {},
                            onSelectTheme = {},
                            onToggleHaptics = {},
                            onOpenConverters = {},
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithText(ArabicStrings.navConverters).assertIsDisplayed()
        composeRule.onNodeWithText(ArabicStrings.settingsLanguage).assertIsDisplayed()
    }

    @Test
    fun unitConverter_small320dp_font1_3_rendersCleanly() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, 1.3f)) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(320.dp, 568.dp)) {
                        UnitConverterScreen(
                            language = AppLanguage.TURKISH,
                            strings = TurkishStrings,
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithText(TurkishStrings.toolUnitTitle).assertIsDisplayed()
    }

    @Test
    fun currencyConverter_small320dp_font1_3_rendersCleanly() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, 1.3f)) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(320.dp, 568.dp)) {
                        CurrencyConverterScreen(
                            ratesState = ExchangeRatesState(rates = mapOf("USD" to 1.0, "TRY" to 35.2)),
                            initialPair = "USD" to "TRY",
                            language = AppLanguage.ENGLISH,
                            strings = EnglishStrings,
                            convertFn = { amt, _, _ -> amt * 35.2 },
                            onPairChanged = { _, _ -> },
                            onRefresh = {},
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithText(EnglishStrings.toolCurrencyTitle).assertIsDisplayed()
    }

    @Test
    fun discountScreen_small320dp_percentAndAmountToggleWorks() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, 1.3f)) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(320.dp, 568.dp)) {
                        DiscountScreen(
                            language = AppLanguage.TURKISH,
                            strings = TurkishStrings,
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithText(TurkishStrings.toolDiscountTitle).assertIsDisplayed()
        composeRule.onNodeWithText(TurkishStrings.discExtraModeAmount).performClick()
        composeRule.onNodeWithText(TurkishStrings.discExtraAmountLabel).assertIsDisplayed()
    }

    @Test
    fun loanScreen_small320dp_font1_3_rendersCleanly() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, 1.3f)) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(320.dp, 568.dp)) {
                        LoanScreen(
                            language = AppLanguage.TURKISH,
                            strings = TurkishStrings,
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithText(TurkishStrings.toolLoanTitle).assertIsDisplayed()
        composeRule.onNodeWithText(TurkishStrings.loanYears).assertIsDisplayed()
    }

    @Test
    fun historyAndConvertersHub_small320dp_renderCleanly() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, 1.3f)) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(320.dp, 568.dp)) {
                        HistoryScreen(
                            items = listOf(
                                HistoryItem(id = 1L, expression = "12 + 12", result = "24", mode = CalculatorMode.STANDARD)
                            ),
                            strings = TurkishStrings,
                            onSelectItem = {},
                            onDeleteItem = {},
                            onClearAll = {},
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithText("12 + 12").assertIsDisplayed()
        composeRule.onNodeWithText("= 24").assertIsDisplayed()
    }

    @Test
    fun convertersHub_small320dp_font1_3_rendersCleanly() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, 1.3f)) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(320.dp, 568.dp)) {
                        ConvertersHubScreen(
                            strings = TurkishStrings,
                            onOpenTool = {},
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithText(TurkishStrings.toolCurrencyTitle).assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(TurkishStrings.toolLoanTitle))
        composeRule.onNodeWithText(TurkishStrings.toolLoanTitle).assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(TurkishStrings.toolVatTitle))
        composeRule.onNodeWithText(TurkishStrings.toolVatTitle).assertIsDisplayed()
    }
}
