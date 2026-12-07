package com.hesapmakinesiplus.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class PlusPalette(
    val isDark: Boolean,
    val background: Color,
    val waveBlobPrimary: Color,
    val waveBlobSecondary: Color,
    val surfaceCard: Color,
    val surfaceDisplayTop: Color,
    val surfaceDisplayBottom: Color,
    val displayBorder: Color,
    val digitButtonTop: Color,
    val digitButtonBottom: Color,
    val digitButtonBorder: Color,
    val digitText: Color,
    val funcButtonTop: Color,
    val funcButtonBottom: Color,
    val funcButtonBorder: Color,
    val funcText: Color,
    val opGradientTop: Color,
    val opGradientBottom: Color,
    val opText: Color,
    val accentPurple: Color,
    val accentPurpleLight: Color,
    val crownGold: Color,
    val expressionText: Color,
    val resultText: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val navBarBackground: Color,
    val navBarDivider: Color,
    val navInactive: Color,
    val shadowColor: Color,
    val purpleShadowColor: Color,
    val badgeBgStart: Color,
    val badgeBgEnd: Color,
    val scientificKeyBg: Color,
    val scientificKeyBorder: Color,
    val successGreen: Color,
    val errorRed: Color
) {
    val operatorBrush: Brush
        get() = Brush.linearGradient(listOf(opGradientTop, opGradientBottom))

    val logoBrush: Brush
        get() = Brush.linearGradient(listOf(Color(0xFF7D2BE8), Color(0xFF5D13D8), Color(0xFF4703BE)))

    val plusBadgeBrush: Brush
        get() = Brush.horizontalGradient(listOf(badgeBgStart, badgeBgEnd))

    val displayBrush: Brush
        get() = Brush.verticalGradient(listOf(surfaceDisplayTop, surfaceDisplayBottom))

    val digitBrush: Brush
        get() = Brush.verticalGradient(listOf(digitButtonTop, digitButtonBottom))

    val funcBrush: Brush
        get() = Brush.verticalGradient(listOf(funcButtonTop, funcButtonBottom))
}

/**
 * Exact Light Palette matching the reference design image 1:1.
 */
val LightPlusPalette = PlusPalette(
    isDark = false,
    background = Color(0xFFFAF9FE),
    waveBlobPrimary = Color(0xFFD5BEFA),
    waveBlobSecondary = Color(0xFFEBE2FC),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceDisplayTop = Color(0xFFF6F4FC),
    surfaceDisplayBottom = Color(0xFFEDEAF7),
    displayBorder = Color(0xFFE7E2F4),
    digitButtonTop = Color(0xFFFFFFFF),
    digitButtonBottom = Color(0xFFF7F5FC),
    digitButtonBorder = Color(0xFFEBE8F5),
    digitText = Color(0xFF0E0E14),
    funcButtonTop = Color(0xFFF2EEFA),
    funcButtonBottom = Color(0xFFE7E1F6),
    funcButtonBorder = Color(0xFFE2DAF3),
    funcText = Color(0xFF101018),
    opGradientTop = Color(0xFF7522E6),
    opGradientBottom = Color(0xFF4C05C2),
    opText = Color(0xFFFFFFFF),
    accentPurple = Color(0xFF5B10D8),
    accentPurpleLight = Color(0xFFEDE5FC),
    crownGold = Color(0xFFE8A608),
    expressionText = Color(0xFF5D5A6E),
    resultText = Color(0xFF0A0A10),
    textPrimary = Color(0xFF12121A),
    textSecondary = Color(0xFF5C5A6B),
    navBarBackground = Color(0xFFFCFBFF),
    navBarDivider = Color(0xFFEDEAF6),
    navInactive = Color(0xFF4B4A58),
    shadowColor = Color(0x18251050),
    purpleShadowColor = Color(0x385B10D8),
    badgeBgStart = Color(0xFF7220E6),
    badgeBgEnd = Color(0xFF540AC8),
    scientificKeyBg = Color(0xFFF0ECFA),
    scientificKeyBorder = Color(0xFFE0D7F4),
    successGreen = Color(0xFF16A34A),
    errorRed = Color(0xFFDC2626)
)

/**
 * Ergonomic Dark Palette preserving the same purple-violet brand identity.
 */
val DarkPlusPalette = PlusPalette(
    isDark = true,
    background = Color(0xFF0F0D16),
    waveBlobPrimary = Color(0xFF2B1B4D),
    waveBlobSecondary = Color(0xFF1D1333),
    surfaceCard = Color(0xFF1B1726),
    surfaceDisplayTop = Color(0xFF1E1A2B),
    surfaceDisplayBottom = Color(0xFF171322),
    displayBorder = Color(0xFF2E2742),
    digitButtonTop = Color(0xFF252033),
    digitButtonBottom = Color(0xFF1D1929),
    digitButtonBorder = Color(0xFF322B47),
    digitText = Color(0xFFF6F4FC),
    funcButtonTop = Color(0xFF31284A),
    funcButtonBottom = Color(0xFF271F3C),
    funcButtonBorder = Color(0xFF3E335C),
    funcText = Color(0xFFF4F1FC),
    opGradientTop = Color(0xFF7B28EC),
    opGradientBottom = Color(0xFF520AC9),
    opText = Color(0xFFFFFFFF),
    accentPurple = Color(0xFF9E6BFF),
    accentPurpleLight = Color(0xFF2E214D),
    crownGold = Color(0xFFF5B718),
    expressionText = Color(0xFFA9A2BF),
    resultText = Color(0xFFFFFFFF),
    textPrimary = Color(0xFFF5F3FC),
    textSecondary = Color(0xFFA69FBC),
    navBarBackground = Color(0xFF15121F),
    navBarDivider = Color(0xFF28223A),
    navInactive = Color(0xFF8F89A3),
    shadowColor = Color(0x45000000),
    purpleShadowColor = Color(0x4D6E1CE2),
    badgeBgStart = Color(0xFF7A26EB),
    badgeBgEnd = Color(0xFF580DCF),
    scientificKeyBg = Color(0xFF261E3B),
    scientificKeyBorder = Color(0xFF3A2E57),
    successGreen = Color(0xFF22C55E),
    errorRed = Color(0xFFEF4444)
)

val LocalPlusPalette = staticCompositionLocalOf { LightPlusPalette }

@Composable
fun HesapMakinesiPlusTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPlusPalette else LightPlusPalette
    CompositionLocalProvider(LocalPlusPalette provides palette) {
        content()
    }
}
