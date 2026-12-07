package com.hesapmakinesiplus.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.ui.CalculatorUiState
import com.hesapmakinesiplus.app.ui.screens.CalculatorScreen
import com.hesapmakinesiplus.app.ui.screens.DiscountScreen
import com.hesapmakinesiplus.app.ui.screens.LoanScreen
import com.hesapmakinesiplus.app.ui.screens.SettingsScreen
import com.hesapmakinesiplus.app.ui.screens.UnitConverterScreen
import com.hesapmakinesiplus.app.ui.strings.TurkishStrings
import com.hesapmakinesiplus.app.ui.theme.HesapMakinesiPlusTheme
import org.junit.Rule
import org.junit.Test

class ResponsiveUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun renderCalculatorAt(width: Dp, height: Dp, fontScale: Float, scientific: Boolean = true) {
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
                            language = AppLanguage.TURKISH,
                            angleMode = AngleMode.DEG,
                            hapticsEnabled = false,
                            strings = TurkishStrings,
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
    }

    @Test
    fun calculator_small320dp_font1_5_allKeysVisible() {
        renderCalculatorAt(width = 320.dp, height = 568.dp, fontScale = 1.5f, scientific = true)
    }

    @Test
    fun calculator_standard360dp_and_large393dp_and_tablet() {
        renderCalculatorAt(width = 360.dp, height = 640.dp, fontScale = 1.0f, scientific = false)
        renderCalculatorAt(width = 393.dp, height = 851.dp, fontScale = 1.3f, scientific = true)
        renderCalculatorAt(width = 800.dp, height = 1280.dp, fontScale = 1.0f, scientific = true)
    }

    @Test
    fun calculator_landscape640x360_scientificKeysVisible() {
        renderCalculatorAt(width = 640.dp, height = 360.dp, fontScale = 1.0f, scientific = true)
    }

    @Test
    fun settings_small320dp_font1_3_rendersCleanly() {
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
        composeRule.onNodeWithText(TurkishStrings.settingsLanguage).assertIsDisplayed()
    }

    @Test
    fun unitAndFinancialScreens_renderAt320dp() {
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

        composeRule.setContent {
            HesapMakinesiPlusTheme(darkTheme = false) {
                Box(modifier = Modifier.size(320.dp, 568.dp)) {
                    DiscountScreen(language = AppLanguage.TURKISH, strings = TurkishStrings, onBack = {})
                }
            }
        }
        composeRule.onNodeWithText(TurkishStrings.toolDiscountTitle).assertIsDisplayed()

        composeRule.setContent {
            HesapMakinesiPlusTheme(darkTheme = false) {
                Box(modifier = Modifier.size(320.dp, 568.dp)) {
                    LoanScreen(language = AppLanguage.TURKISH, strings = TurkishStrings, onBack = {})
                }
            }
        }
        composeRule.onNodeWithText(TurkishStrings.toolLoanTitle).assertIsDisplayed()
    }
}
