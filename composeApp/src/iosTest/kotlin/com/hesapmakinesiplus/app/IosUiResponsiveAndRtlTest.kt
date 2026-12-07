package com.hesapmakinesiplus.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.ui.CalculatorUiState
import com.hesapmakinesiplus.app.ui.screens.CalculatorScreen
import com.hesapmakinesiplus.app.ui.screens.SettingsScreen
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.strings.ArabicStrings
import com.hesapmakinesiplus.app.ui.strings.EnglishStrings
import com.hesapmakinesiplus.app.ui.strings.TurkishStrings
import com.hesapmakinesiplus.app.ui.theme.HesapMakinesiPlusTheme
import kotlin.test.Test

/**
 * Compose Multiplatform UI tests executed directly on iOS Simulator (`iosSimulatorArm64Test`)
 * covering small iPhone, standard iPhone, Dynamic Island iPhone, iPad, Turkish/English/Arabic,
 * and Arabic RTL layout rendering.
 */
@OptIn(ExperimentalTestApi::class)
class IosUiResponsiveAndRtlTest {

    private fun verifyCalculatorLayout(
        width: Dp,
        height: Dp,
        fontScale: Float,
        language: AppLanguage,
        strings: AppStrings,
        darkTheme: Boolean = false
    ) = runComposeUiTest {
        setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale)) {
                HesapMakinesiPlusTheme(darkTheme = darkTheme) {
                    Box(modifier = Modifier.size(width, height)) {
                        CalculatorScreen(
                            state = CalculatorUiState(
                                rawExpression = "12+12",
                                displayResult = "12 + 12",
                                previewResult = "24",
                                isScientific = true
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
        onNodeWithText("12 + 12").assertIsDisplayed()
        onNodeWithText("= 24").assertIsDisplayed()
        onNodeWithText("C").assertIsDisplayed()
        onNodeWithText("=").assertIsDisplayed()
        onNodeWithText("sin").assertIsDisplayed()
    }

    @Test
    fun smallIphone_320x568_turkish_rendersAllKeys() {
        verifyCalculatorLayout(320.dp, 568.dp, 1.3f, AppLanguage.TURKISH, TurkishStrings)
    }

    @Test
    fun standardIphone_390x844_english_rendersAllKeys() {
        verifyCalculatorLayout(390.dp, 844.dp, 1.0f, AppLanguage.ENGLISH, EnglishStrings)
    }

    @Test
    fun dynamicIslandIphone_393x852_rendersDarkTheme() {
        verifyCalculatorLayout(393.dp, 852.dp, 1.3f, AppLanguage.TURKISH, TurkishStrings, darkTheme = true)
    }

    @Test
    fun ipad_820x1180_rendersAllKeys() {
        verifyCalculatorLayout(820.dp, 1180.dp, 1.0f, AppLanguage.ENGLISH, EnglishStrings)
    }

    @Test
    fun arabicRtl_settingsScreen_rendersCleanlyOnIos() = runComposeUiTest {
        setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, 1.3f),
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                HesapMakinesiPlusTheme(darkTheme = false) {
                    Box(modifier = Modifier.size(390.dp, 844.dp)) {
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
        onNodeWithText(ArabicStrings.navConverters).assertIsDisplayed()
        onNodeWithText(ArabicStrings.settingsLanguage).performScrollTo().assertIsDisplayed()
        onNodeWithText(ArabicStrings.settingsPremiumTitle).performScrollTo().assertIsDisplayed()
    }
}
