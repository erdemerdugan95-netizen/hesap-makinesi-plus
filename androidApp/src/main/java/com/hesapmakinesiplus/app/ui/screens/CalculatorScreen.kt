package com.hesapmakinesiplus.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.ui.CalculatorUiState
import com.hesapmakinesiplus.app.ui.components.BackspaceTagIcon
import com.hesapmakinesiplus.app.ui.components.CalculatorKey
import com.hesapmakinesiplus.app.ui.components.KeypadButtonStyle
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.strings.TurkishStrings
import com.hesapmakinesiplus.app.ui.theme.HesapMakinesiPlusTheme
import com.hesapmakinesiplus.app.ui.theme.LocalPlusPalette

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    language: AppLanguage,
    angleMode: AngleMode,
    hapticsEnabled: Boolean,
    strings: AppStrings,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onToggleScientific: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onToggleInverse: () -> Unit,
    onScientificToken: (String) -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val context = LocalContext.current
    val fontScale = LocalDensity.current.fontScale
    val decimalLabel = NumberFormatter.decimalSeparator(language).toString()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val isLandscapeCompact = maxHeight < 460.dp && maxWidth > maxHeight
        val maxContentWidth = if (isLandscapeCompact) 780.dp else 520.dp
        val effectiveW = minOf(maxWidth, maxContentWidth)
        val isNarrowPhone = effectiveW < 345.dp
        val outerPadH = if (isNarrowPhone) 12.dp else 18.dp
        val keyColGap = if (isNarrowPhone) 8.dp else 12.dp
        val sciColGap = if (isNarrowPhone) 5.dp else 8.dp

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = maxContentWidth)
        ) {
            val totalH = maxHeight

            if (isLandscapeCompact) {
                val rowGap = 6.dp
                val keyHeight = ((totalH - rowGap * 4 - 8.dp) / 5).coerceIn(36.dp, 58.dp)
                val keyRadius = if (keyHeight < 44.dp) 13.dp else 16.dp
                val sciKeyHeight = ((totalH * 0.34f - 8.dp) / 3).coerceIn(24.dp, 32.dp)
                val sciFontSp = (11.5f / fontScale.coerceAtLeast(1f) * fontScale.coerceAtMost(1.15f)).sp

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        CalculatorTopActionBar(
                            barHeight = 40.dp,
                            horizontalPadding = 0.dp,
                            strings = strings,
                            onHistoryClick = onHistoryClick,
                            onSettingsClick = onSettingsClick
                        )

                        CalculatorDisplayArea(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            state = state,
                            angleMode = angleMode,
                            strings = strings,
                            compactVertical = true,
                            horizontalPadding = 8.dp,
                            onToggleScientific = onToggleScientific,
                            onToggleAngleMode = onToggleAngleMode,
                            onCopyResult = {
                                copyResultToClipboard(context, state.displayResult, strings.copiedToClipboard)
                            }
                        )

                        AnimatedVisibility(
                            visible = state.isScientific,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            ScientificKeypadSection(
                                isInverse = state.isInverseTrig,
                                hapticsEnabled = hapticsEnabled,
                                keyHeight = sciKeyHeight,
                                rowGap = 4.dp,
                                colGap = 5.dp,
                                horizontalPadding = 0.dp,
                                bottomPadding = 2.dp,
                                labelSize = sciFontSp,
                                onToggleInverse = onToggleInverse,
                                onScientificToken = onScientificToken,
                                onOperator = onOperator
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.54f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        StandardKeypadGrid(
                            isCompact = true,
                            hapticsEnabled = hapticsEnabled,
                            decimalLabel = decimalLabel,
                            keyHeight = keyHeight,
                            keyRadius = keyRadius,
                            rowGap = rowGap,
                            colGap = 8.dp,
                            horizontalPadding = 0.dp,
                            fontScale = fontScale,
                            onDigit = onDigit,
                            onDecimal = onDecimal,
                            onOperator = onOperator,
                            onPercent = onPercent,
                            onBackspace = onBackspace,
                            onClear = onClear,
                            onEquals = onEquals
                        )
                    }
                }
            } else {
                val topBarH = 48.dp
                val minDisplayH = if (state.isScientific) 108.dp else 132.dp
                val keypadBudget = (totalH - topBarH - minDisplayH - 8.dp).coerceAtLeast(210.dp)
                val rowGap: Dp = if (state.isScientific) {
                    if (keypadBudget < 350.dp) 6.dp else 8.dp
                } else {
                    if (keypadBudget < 330.dp) 8.dp else 11.dp
                }
                val sciRowGap: Dp = if (keypadBudget < 350.dp) 5.dp else 7.dp
                val sciBottomPad: Dp = if (keypadBudget < 350.dp) 6.dp else 8.dp
                val keyHeight: Dp = if (state.isScientific) {
                    val stdBudget = keypadBudget * 0.68f
                    ((stdBudget - rowGap * 4) / 5).coerceIn(36.dp, 52.dp)
                } else {
                    ((keypadBudget - rowGap * 4) / 5).coerceIn(40.dp, 64.dp)
                }
                val sciKeyHeight: Dp = if (state.isScientific) {
                    val sciBudget = keypadBudget - (keyHeight * 5 + rowGap * 4)
                    ((sciBudget - sciRowGap * 2 - sciBottomPad) / 3).coerceIn(26.dp, 36.dp)
                } else {
                    36.dp
                }
                val keyRadius: Dp = if (state.isScientific) {
                    if (keyHeight < 44.dp) 14.dp else 18.dp
                } else {
                    if (keyHeight < 52.dp) 16.dp else 22.dp
                }
                val sciFontSize = when {
                    isNarrowPhone || fontScale > 1.25f -> 11.5.sp
                    else -> 13.sp
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    CalculatorTopActionBar(
                        barHeight = topBarH,
                        horizontalPadding = 12.dp,
                        strings = strings,
                        onHistoryClick = onHistoryClick,
                        onSettingsClick = onSettingsClick
                    )

                    CalculatorDisplayArea(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        state = state,
                        angleMode = angleMode,
                        strings = strings,
                        compactVertical = state.isScientific || totalH < 540.dp,
                        horizontalPadding = if (isNarrowPhone) 14.dp else 22.dp,
                        onToggleScientific = onToggleScientific,
                        onToggleAngleMode = onToggleAngleMode,
                        onCopyResult = {
                            copyResultToClipboard(context, state.displayResult, strings.copiedToClipboard)
                        }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    AnimatedVisibility(
                        visible = state.isScientific,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        ScientificKeypadSection(
                            isInverse = state.isInverseTrig,
                            hapticsEnabled = hapticsEnabled,
                            keyHeight = sciKeyHeight,
                            rowGap = sciRowGap,
                            colGap = sciColGap,
                            horizontalPadding = outerPadH,
                            bottomPadding = sciBottomPad,
                            labelSize = sciFontSize,
                            onToggleInverse = onToggleInverse,
                            onScientificToken = onScientificToken,
                            onOperator = onOperator
                        )
                    }

                    StandardKeypadGrid(
                        isCompact = state.isScientific,
                        hapticsEnabled = hapticsEnabled,
                        decimalLabel = decimalLabel,
                        keyHeight = keyHeight,
                        keyRadius = keyRadius,
                        rowGap = rowGap,
                        colGap = keyColGap,
                        horizontalPadding = outerPadH,
                        fontScale = fontScale,
                        onDigit = onDigit,
                        onDecimal = onDecimal,
                        onOperator = onOperator,
                        onPercent = onPercent,
                        onBackspace = onBackspace,
                        onClear = onClear,
                        onEquals = onEquals
                    )
                }
            }
        }
    }
}

private fun copyResultToClipboard(context: Context, value: String, toastMessage: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("result", value))
    Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
}

@Composable
private fun CalculatorTopActionBar(
    barHeight: Dp,
    horizontalPadding: Dp,
    strings: AppStrings,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val palette = LocalPlusPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeight)
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onHistoryClick,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = strings.navHistory,
                tint = palette.textPrimary,
                modifier = Modifier.size(25.dp)
            )
        }

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = strings.navSettings,
                tint = palette.textPrimary,
                modifier = Modifier.size(25.dp)
            )
        }
    }
}

@Composable
private fun CalculatorDisplayArea(
    modifier: Modifier,
    state: CalculatorUiState,
    angleMode: AngleMode,
    strings: AppStrings,
    compactVertical: Boolean,
    horizontalPadding: Dp,
    onToggleScientific: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onCopyResult: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val exprScroll = rememberScrollState()
    val resScroll = rememberScrollState()
    val previewScroll = rememberScrollState()

    LaunchedEffect(state.displayResult) {
        resScroll.animateScrollTo(resScroll.maxValue)
    }
    LaunchedEffect(state.lastExpression) {
        exprScroll.animateScrollTo(exprScroll.maxValue)
    }
    LaunchedEffect(state.previewResult) {
        previewScroll.animateScrollTo(previewScroll.maxValue)
    }

    Box(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onCopyResult
            )
            .padding(
                horizontal = horizontalPadding,
                vertical = if (compactVertical) 6.dp else 14.dp
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (state.isScientific) palette.accentPurple.copy(alpha = 0.14f)
                                else palette.funcButtonBottom.copy(alpha = 0.7f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (state.isScientific) palette.accentPurple.copy(alpha = 0.35f) else palette.displayBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(onClick = onToggleScientific)
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Functions,
                            contentDescription = strings.scientificMode,
                            tint = if (state.isScientific) palette.accentPurple else palette.expressionText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (state.isScientific) strings.standardMode else strings.scientificMode,
                            color = if (state.isScientific) palette.accentPurple else palette.expressionText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (state.isScientific) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.accentPurple)
                                .clickable(onClick = onToggleAngleMode)
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = angleMode.name,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                val topLineText = if (state.justEvaluated && state.lastExpression.isNotEmpty()) {
                    state.lastExpression
                } else {
                    ""
                }
                Text(
                    text = topLineText,
                    color = palette.expressionText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                        .horizontalScroll(exprScroll)
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 4.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                val availH = maxHeight
                val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
                val showPreviewLine = !state.justEvaluated && state.previewResult.isNotEmpty()
                val isError = state.errorType != null
                val desiredMaxSp = when {
                    isError -> 26f
                    state.displayResult.length > 13 -> 30f
                    state.displayResult.length > 9 -> 38f
                    showPreviewLine -> 44f
                    else -> 52f
                }
                val heightCapSp = ((availH.value * (if (showPreviewLine) 0.44f else 0.62f)) / fontScale)
                    .coerceAtLeast(18f)
                val fontSize = minOf(desiredMaxSp, heightCapSp).sp
                val previewSp = ((availH.value * 0.22f) / fontScale).coerceIn(13f, 20f).sp

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = state.displayResult,
                        color = if (isError) palette.errorRed else palette.resultText,
                        fontSize = fontSize,
                        lineHeight = fontSize * 1.1f,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.horizontalScroll(resScroll)
                    )
                    if (showPreviewLine) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "= ${state.previewResult}",
                            color = palette.expressionText,
                            fontSize = previewSp,
                            lineHeight = previewSp * 1.15f,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            textAlign = TextAlign.End,
                            modifier = Modifier.horizontalScroll(previewScroll)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StandardKeypadGrid(
    isCompact: Boolean,
    hapticsEnabled: Boolean,
    decimalLabel: String,
    keyHeight: Dp,
    keyRadius: Dp,
    rowGap: Dp,
    colGap: Dp,
    horizontalPadding: Dp,
    fontScale: Float,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val scaleFactor = if (fontScale > 1.2f && keyHeight < 52.dp) 0.85f else 1f
    val funcSize = ((if (isCompact) 20f else 25f) * scaleFactor).sp
    val digitSize = ((if (isCompact) 22f else 27f) * scaleFactor).sp
    val opSize = ((if (isCompact) 24f else 29f) * scaleFactor).sp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(rowGap)
    ) {
        // Row 1: C, Backspace, %, ÷
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(colGap)
        ) {
            CalculatorKey(
                style = KeypadButtonStyle.FUNCTION,
                hapticsEnabled = hapticsEnabled,
                height = keyHeight,
                cornerRadius = keyRadius,
                onClick = onClear
            ) {
                Text(
                    text = "C",
                    color = palette.funcText,
                    fontSize = funcSize,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
            CalculatorKey(
                style = KeypadButtonStyle.FUNCTION,
                hapticsEnabled = hapticsEnabled,
                height = keyHeight,
                cornerRadius = keyRadius,
                onClick = onBackspace
            ) {
                BackspaceTagIcon(
                    tint = palette.funcText,
                    size = if (isCompact) 22.dp else 27.dp
                )
            }
            CalculatorKey(
                style = KeypadButtonStyle.FUNCTION,
                hapticsEnabled = hapticsEnabled,
                height = keyHeight,
                cornerRadius = keyRadius,
                onClick = onPercent
            ) {
                Text(
                    text = "%",
                    color = palette.funcText,
                    fontSize = funcSize,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
            CalculatorKey(
                style = KeypadButtonStyle.OPERATOR,
                hapticsEnabled = hapticsEnabled,
                height = keyHeight,
                cornerRadius = keyRadius,
                onClick = { onOperator("÷") }
            ) {
                Text(
                    text = "÷",
                    color = palette.opText,
                    fontSize = opSize,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1
                )
            }
        }

        DigitOperatorRow(
            d1 = "7", d2 = "8", d3 = "9", op = "×",
            hapticsEnabled = hapticsEnabled,
            keyHeight = keyHeight,
            keyRadius = keyRadius,
            colGap = colGap,
            digitSize = digitSize,
            opSize = opSize,
            onDigit = onDigit,
            onOperator = onOperator
        )

        DigitOperatorRow(
            d1 = "4", d2 = "5", d3 = "6", op = "-",
            opLabel = "−",
            hapticsEnabled = hapticsEnabled,
            keyHeight = keyHeight,
            keyRadius = keyRadius,
            colGap = colGap,
            digitSize = digitSize,
            opSize = opSize,
            onDigit = onDigit,
            onOperator = onOperator
        )

        DigitOperatorRow(
            d1 = "1", d2 = "2", d3 = "3", op = "+",
            hapticsEnabled = hapticsEnabled,
            keyHeight = keyHeight,
            keyRadius = keyRadius,
            colGap = colGap,
            digitSize = digitSize,
            opSize = opSize,
            onDigit = onDigit,
            onOperator = onOperator
        )

        // Row 5: 0 (wide 1.85), decimal (0.75), = (1.40)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(colGap)
        ) {
            CalculatorKey(
                weight = 1.85f,
                style = KeypadButtonStyle.DIGIT,
                hapticsEnabled = hapticsEnabled,
                height = keyHeight,
                cornerRadius = keyRadius,
                onClick = { onDigit("0") }
            ) {
                Text(
                    text = "0",
                    color = palette.digitText,
                    fontSize = digitSize,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1
                )
            }
            CalculatorKey(
                weight = 0.75f,
                style = KeypadButtonStyle.DIGIT,
                hapticsEnabled = hapticsEnabled,
                height = keyHeight,
                cornerRadius = keyRadius,
                onClick = onDecimal
            ) {
                Text(
                    text = decimalLabel,
                    color = palette.digitText,
                    fontSize = digitSize,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
            CalculatorKey(
                weight = 1.40f,
                style = KeypadButtonStyle.OPERATOR,
                hapticsEnabled = hapticsEnabled,
                height = keyHeight,
                cornerRadius = keyRadius,
                onClick = onEquals
            ) {
                Text(
                    text = "=",
                    color = palette.opText,
                    fontSize = opSize,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DigitOperatorRow(
    d1: String,
    d2: String,
    d3: String,
    op: String,
    opLabel: String = op,
    hapticsEnabled: Boolean,
    keyHeight: Dp,
    keyRadius: Dp,
    colGap: Dp,
    digitSize: TextUnit,
    opSize: TextUnit,
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit
) {
    val palette = LocalPlusPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(colGap)
    ) {
        listOf(d1, d2, d3).forEach { digit ->
            CalculatorKey(
                style = KeypadButtonStyle.DIGIT,
                hapticsEnabled = hapticsEnabled,
                height = keyHeight,
                cornerRadius = keyRadius,
                onClick = { onDigit(digit) }
            ) {
                Text(
                    text = digit,
                    color = palette.digitText,
                    fontSize = digitSize,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
        CalculatorKey(
            style = KeypadButtonStyle.OPERATOR,
            hapticsEnabled = hapticsEnabled,
            height = keyHeight,
            cornerRadius = keyRadius,
            onClick = { onOperator(op) }
        ) {
            Text(
                text = opLabel,
                color = palette.opText,
                fontSize = opSize,
                fontWeight = FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ScientificKeypadSection(
    isInverse: Boolean,
    hapticsEnabled: Boolean,
    keyHeight: Dp,
    rowGap: Dp,
    colGap: Dp,
    horizontalPadding: Dp,
    bottomPadding: Dp,
    labelSize: TextUnit,
    onToggleInverse: () -> Unit,
    onScientificToken: (String) -> Unit,
    onOperator: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .padding(bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(rowGap)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(colGap)
        ) {
            SciKey(
                label = "2nd",
                active = isInverse,
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                labelSize = labelSize,
                onClick = onToggleInverse
            )
            SciKey(
                label = if (isInverse) "sin⁻¹" else "sin",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                labelSize = labelSize,
                onClick = { onScientificToken(if (isInverse) "asin(" else "sin(") }
            )
            SciKey(
                label = if (isInverse) "cos⁻¹" else "cos",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                labelSize = labelSize,
                onClick = { onScientificToken(if (isInverse) "acos(" else "cos(") }
            )
            SciKey(
                label = if (isInverse) "tan⁻¹" else "tan",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                labelSize = labelSize,
                onClick = { onScientificToken(if (isInverse) "atan(" else "tan(") }
            )
            SciKey(
                label = "1/x",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                labelSize = labelSize,
                onClick = { onScientificToken("1/x") }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(colGap)
        ) {
            SciKey(label = "√", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onScientificToken("sqrt(") }
            SciKey(label = "x²", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onScientificToken("x2") }
            SciKey(label = "xʸ", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onOperator("^") }
            SciKey(label = "log", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onScientificToken("log(") }
            SciKey(label = "ln", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onScientificToken("ln(") }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(colGap)
        ) {
            SciKey(label = "(", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onScientificToken("(") }
            SciKey(label = ")", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onScientificToken(")") }
            SciKey(label = "π", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onScientificToken("π") }
            SciKey(label = "e", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onScientificToken("e") }
            SciKey(label = "n!", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight, labelSize = labelSize) { onScientificToken("!") }
        }
    }
}

@Composable
private fun RowScope.SciKey(
    label: String,
    active: Boolean = false,
    hapticsEnabled: Boolean,
    keyHeight: Dp = 36.dp,
    labelSize: TextUnit = 13.sp,
    onClick: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .weight(1f)
            .height(keyHeight)
            .clip(shape)
            .background(if (active) palette.accentPurple else palette.scientificKeyBg)
            .border(1.dp, if (active) palette.accentPurple else palette.scientificKeyBorder, shape)
            .clickable {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) Color.White else palette.accentPurple,
            fontSize = labelSize,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(name = "Small 320dp", widthDp = 320, heightDp = 533, showBackground = true)
@Preview(name = "Standard 360dp", widthDp = 360, heightDp = 640, showBackground = true)
@Preview(name = "Large 393dp Font 1.3", widthDp = 393, heightDp = 851, fontScale = 1.3f, showBackground = true)
@Preview(name = "Small 320dp Font 1.5", widthDp = 320, heightDp = 568, fontScale = 1.5f, showBackground = true)
@Preview(name = "Landscape Phone", widthDp = 640, heightDp = 360, showBackground = true)
@Preview(name = "Tablet Portrait", widthDp = 800, heightDp = 1280, showBackground = true)
@Composable
private fun CalculatorScreenResponsivePreview() {
    HesapMakinesiPlusTheme(darkTheme = false) {
        CalculatorScreen(
            state = CalculatorUiState(
                rawExpression = "12+12",
                displayResult = "12 + 12",
                previewResult = "24",
                isScientific = true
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
