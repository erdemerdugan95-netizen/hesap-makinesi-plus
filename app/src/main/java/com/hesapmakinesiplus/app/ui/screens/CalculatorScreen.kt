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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
    val decimalLabel = NumberFormatter.decimalSeparator(language).toString()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(bottom = 12.dp)
    ) {
        val totalH = maxHeight
        val topBarH = 48.dp
        val minDisplayH = if (state.isScientific) 112.dp else 136.dp
        val keypadBudget = (totalH - topBarH - minDisplayH - 12.dp).coerceAtLeast(220.dp)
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
            ((keypadBudget - rowGap * 4) / 5).coerceIn(42.dp, 64.dp)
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

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ) {
            // 1. Minimal Top Bar: History icon on top-left, vertical 3-dots menu on top-right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topBarH)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onHistoryClick,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = strings.navHistory,
                        tint = palette.textPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = strings.navSettings,
                        tint = palette.textPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // 2. Open Display Area (no box, border, or card background)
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
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("result", state.displayResult))
                        Toast.makeText(context, strings.copiedToClipboard, Toast.LENGTH_SHORT).show()
                    }
                    .padding(
                        horizontal = 22.dp,
                        vertical = if (state.isScientific || totalH < 540.dp) 10.dp else 14.dp
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top row inside display: subtle scientific toggle pill on left + previous expression on right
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
                                    fontWeight = FontWeight.SemiBold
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
                                        fontWeight = FontWeight.Bold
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
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                                .horizontalScroll(exprScroll)
                        )
                    }

                    // Bottom-right main expression / result readout + live preview underneath
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 4.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        val availH = maxHeight
                        val showPreviewLine = !state.justEvaluated && state.previewResult.isNotEmpty()
                        val isError = state.errorType != null
                        val desiredMaxSp = when {
                            isError -> 26f
                            state.displayResult.length > 13 -> 30f
                            state.displayResult.length > 9 -> 38f
                            showPreviewLine -> 44f
                            else -> 52f
                        }
                        val heightCapSp = (availH.value * (if (showPreviewLine) 0.44f else 0.62f)).coerceAtLeast(20f)
                        val fontSize = minOf(desiredMaxSp, heightCapSp).sp
                        val previewSp = (availH.value * 0.22f).coerceIn(14f, 20f).sp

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

            Spacer(modifier = Modifier.height(4.dp))

            // 3. Expandable Scientific Keypad Panel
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
                    bottomPadding = sciBottomPad,
                    onToggleInverse = onToggleInverse,
                    onScientificToken = onScientificToken,
                    onOperator = onOperator
                )
            }

            // 4. Standard 5-row Keypad matching reference image layout & proportions 1:1
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(rowGap)
            ) {
            // Row 1: C, Backspace, %, ÷
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                        fontSize = if (state.isScientific) 22.sp else 26.sp,
                        fontWeight = FontWeight.Medium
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
                        size = if (state.isScientific) 24.dp else 28.dp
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
                        fontSize = if (state.isScientific) 22.sp else 26.sp,
                        fontWeight = FontWeight.Medium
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
                        fontSize = if (state.isScientific) 26.sp else 30.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            // Row 2: 7, 8, 9, ×
            DigitOperatorRow(
                d1 = "7", d2 = "8", d3 = "9", op = "×",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                keyRadius = keyRadius,
                compact = state.isScientific,
                onDigit = onDigit,
                onOperator = onOperator
            )

            // Row 3: 4, 5, 6, -
            DigitOperatorRow(
                d1 = "4", d2 = "5", d3 = "6", op = "-",
                opLabel = "−",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                keyRadius = keyRadius,
                compact = state.isScientific,
                onDigit = onDigit,
                onOperator = onOperator
            )

            // Row 4: 1, 2, 3, +
            DigitOperatorRow(
                d1 = "1", d2 = "2", d3 = "3", op = "+",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                keyRadius = keyRadius,
                compact = state.isScientific,
                onDigit = onDigit,
                onOperator = onOperator
            )

            // Row 5: 0 (wide 1.85), decimal (0.75), = (1.40) — matching exact widths from reference image
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                        fontSize = if (state.isScientific) 24.sp else 28.sp,
                        fontWeight = FontWeight.Normal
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
                        fontSize = if (state.isScientific) 24.sp else 28.sp,
                        fontWeight = FontWeight.Medium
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
                        fontSize = if (state.isScientific) 26.sp else 30.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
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
    compact: Boolean,
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit
) {
    val palette = LocalPlusPalette.current
    val digitSize = if (compact) 24.sp else 28.sp
    val opSize = if (compact) 26.sp else 30.sp

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                    fontWeight = FontWeight.Normal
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
                fontWeight = FontWeight.Normal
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
    bottomPadding: Dp,
    onToggleInverse: () -> Unit,
    onScientificToken: (String) -> Unit,
    onOperator: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(rowGap)
    ) {
        // Row A: 2nd, sin/asin, cos/acos, tan/atan, 1/x
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SciKey(
                label = "2nd",
                active = isInverse,
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                onClick = onToggleInverse
            )
            SciKey(
                label = if (isInverse) "sin⁻¹" else "sin",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                onClick = { onScientificToken(if (isInverse) "asin(" else "sin(") }
            )
            SciKey(
                label = if (isInverse) "cos⁻¹" else "cos",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                onClick = { onScientificToken(if (isInverse) "acos(" else "cos(") }
            )
            SciKey(
                label = if (isInverse) "tan⁻¹" else "tan",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                onClick = { onScientificToken(if (isInverse) "atan(" else "tan(") }
            )
            SciKey(
                label = "1/x",
                hapticsEnabled = hapticsEnabled,
                keyHeight = keyHeight,
                onClick = { onScientificToken("1/x") }
            )
        }
        // Row B: √, x², xʸ, log, ln
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SciKey(label = "√", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onScientificToken("sqrt(") }
            SciKey(label = "x²", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onScientificToken("x2") }
            SciKey(label = "xʸ", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onOperator("^") }
            SciKey(label = "log", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onScientificToken("log(") }
            SciKey(label = "ln", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onScientificToken("ln(") }
        }
        // Row C: (, ), π, e, n!
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SciKey(label = "(", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onScientificToken("(") }
            SciKey(label = ")", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onScientificToken(")") }
            SciKey(label = "π", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onScientificToken("π") }
            SciKey(label = "e", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onScientificToken("e") }
            SciKey(label = "n!", hapticsEnabled = hapticsEnabled, keyHeight = keyHeight) { onScientificToken("!") }
        }
    }
}

@Composable
private fun RowScope.SciKey(
    label: String,
    active: Boolean = false,
    hapticsEnabled: Boolean,
    keyHeight: Dp = 36.dp,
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
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
