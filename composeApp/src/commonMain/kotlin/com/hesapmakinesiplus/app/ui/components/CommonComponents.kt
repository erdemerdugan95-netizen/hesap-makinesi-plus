package com.hesapmakinesiplus.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.theme.LocalPlusPalette

enum class MainTab {
    CALCULATOR,
    HISTORY,
    CONVERTERS,
    SETTINGS
}

/**
 * Soft organic lavender-purple corner waves matching the reference design 1:1.
 */
@Composable
fun AmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalPlusPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-left soft lavender glow (smooth multi-stop falloff with no hard edges)
            val topLeftRadius = maxOf(w, h) * 0.42f
            val topLeftCenter = Offset(w * 0.08f, h * 0.03f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to palette.waveBlobPrimary.copy(alpha = if (palette.isDark) 0.42f else 0.50f),
                    0.40f to palette.waveBlobSecondary.copy(alpha = if (palette.isDark) 0.20f else 0.28f),
                    0.75f to palette.waveBlobSecondary.copy(alpha = if (palette.isDark) 0.06f else 0.08f),
                    1.0f to Color.Transparent,
                    center = topLeftCenter,
                    radius = topLeftRadius
                ),
                radius = topLeftRadius,
                center = topLeftCenter
            )

            // Bottom-right soft lavender glow
            val bottomRightRadius = maxOf(w, h) * 0.40f
            val bottomRightCenter = Offset(w * 0.94f, h * 0.85f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to palette.waveBlobPrimary.copy(alpha = if (palette.isDark) 0.36f else 0.44f),
                    0.45f to palette.waveBlobSecondary.copy(alpha = if (palette.isDark) 0.14f else 0.22f),
                    1.0f to Color.Transparent,
                    center = bottomRightCenter,
                    radius = bottomRightRadius
                ),
                radius = bottomRightRadius,
                center = bottomRightCenter
            )
        }
        content()
    }
}

/**
 * Oval-rounded dark backdrop with sweeping purple crescent waves and centered rounded
 * purple calculator card (+, -, ×, =) matching the app launcher icon 1:1.
 */
@Composable
fun AppLogoIcon(
    size: Dp = 46.dp,
    cornerRadius: Dp = 15.dp
) {
    val palette = LocalPlusPalette.current
    val outerCorner = maxOf(cornerRadius, size * 0.30f)
    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(outerCorner),
                ambientColor = palette.purpleShadowColor,
                spotColor = palette.purpleShadowColor
            )
            .clip(RoundedCornerShape(outerCorner))
            .background(Color(0xFF05020A)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Subtle central deep-violet aura
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF240948), Color(0xFF0E041C), Color(0xFF05020A)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.65f
                )
            )

            // Top-left sweeping purple wave
            val topWave = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.62f, 0f)
                cubicTo(w * 0.36f, h * 0.14f, w * 0.14f, h * 0.36f, 0f, h * 0.62f)
                close()
            }
            drawPath(
                path = topWave,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFB14DFF), Color(0xFF891DF8), Color(0xFF5104BF)),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.45f, h * 0.45f)
                )
            )

            // Bottom-right sweeping purple wave
            val bottomWave = Path().apply {
                moveTo(w, h)
                lineTo(w * 0.38f, h)
                cubicTo(w * 0.64f, h * 0.86f, w * 0.86f, h * 0.64f, w, h * 0.38f)
                close()
            }
            drawPath(
                path = bottomWave,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFB556FF), Color(0xFF8B1FFA), Color(0xFF5004BD)),
                    start = Offset(w, h),
                    end = Offset(w * 0.55f, h * 0.55f)
                )
            )

            // Centered oval-rounded purple calculator card
            val cardPad = w * 0.175f
            val cardSize = w - cardPad * 2f
            val cardCorner = CornerRadius(cardSize * 0.20f, cardSize * 0.20f)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFB556FF), Color(0xFF8619F9), Color(0xFF5900D6)),
                    start = Offset(cardPad, cardPad),
                    end = Offset(cardPad + cardSize, cardPad + cardSize)
                ),
                topLeft = Offset(cardPad, cardPad),
                size = Size(cardSize, cardSize),
                cornerRadius = cardCorner
            )

            // Inner display + 2x2 grid inside the calculator card
            val innerPad = cardSize * 0.11f
            val ix = cardPad + innerPad
            val iy = cardPad + innerPad
            val iw = cardSize - innerPad * 2f
            val ih = cardSize - innerPad * 2f
            val gap = iw * 0.07f
            val keyDark = Color(0xFF09080E)
            val keyCorner = CornerRadius(iw * 0.14f, iw * 0.14f)

            val displayH = ih * 0.27f
            drawRoundRect(
                color = keyDark,
                topLeft = Offset(ix, iy),
                size = Size(iw, displayH),
                cornerRadius = keyCorner
            )

            val gridTop = iy + displayH + gap
            val btnW = (iw - gap) / 2f
            val btnH = (ih - displayH - gap * 2f) / 2f
            val row2Top = gridTop + btnH + gap
            val col2Left = ix + btnW + gap

            drawRoundRect(color = keyDark, topLeft = Offset(ix, gridTop), size = Size(btnW, btnH), cornerRadius = keyCorner)
            drawRoundRect(color = keyDark, topLeft = Offset(col2Left, gridTop), size = Size(btnW, btnH), cornerRadius = keyCorner)
            drawRoundRect(color = keyDark, topLeft = Offset(ix, row2Top), size = Size(btnW, btnH), cornerRadius = keyCorner)

            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFD89CFF), Color(0xFF9C30FF), Color(0xFF6D07EB)),
                    start = Offset(col2Left + btnW, row2Top),
                    end = Offset(col2Left, row2Top + btnH)
                ),
                topLeft = Offset(col2Left, row2Top),
                size = Size(btnW, btnH),
                cornerRadius = keyCorner
            )

            val strokeW = minOf(btnW, btnH) * 0.17f
            val r = minOf(btnW, btnH) * 0.25f
            val c1x = ix + btnW * 0.5f
            val c2x = col2Left + btnW * 0.5f
            val r1y = gridTop + btnH * 0.5f
            val r2y = row2Top + btnH * 0.5f

            drawLine(Color.White, Offset(c1x - r, r1y), Offset(c1x + r, r1y), strokeW, StrokeCap.Round)
            drawLine(Color.White, Offset(c1x, r1y - r), Offset(c1x, r1y + r), strokeW, StrokeCap.Round)
            drawLine(Color.White, Offset(c2x - r, r1y), Offset(c2x + r, r1y), strokeW, StrokeCap.Round)

            val xr = r * 0.85f
            drawLine(Color.White, Offset(c1x - xr, r2y - xr), Offset(c1x + xr, r2y + xr), strokeW, StrokeCap.Round)
            drawLine(Color.White, Offset(c1x + xr, r2y - xr), Offset(c1x - xr, r2y + xr), strokeW, StrokeCap.Round)

            val eqGap = r * 0.48f
            drawLine(Color.White, Offset(c2x - r, r2y - eqGap), Offset(c2x + r, r2y - eqGap), strokeW, StrokeCap.Round)
            drawLine(Color.White, Offset(c2x - r, r2y + eqGap), Offset(c2x + r, r2y + eqGap), strokeW, StrokeCap.Round)
        }
    }
}

/**
 * Exact brand header: [Logo] Hesap Makinesi + [Plus] pill badge + optional Crown button.
 */
@Composable
fun AppBrandHeader(
    strings: AppStrings,
    showCrown: Boolean = true,
    onCrownClick: () -> Unit = {},
    trailingContent: (@Composable () -> Unit)? = null
) {
    val palette = LocalPlusPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLogoIcon(size = 46.dp, cornerRadius = 13.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = strings.appTitleMain,
                color = palette.textPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(palette.plusBadgeBrush)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = strings.appTitleBadge,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 14.sp
                )
            }
        }
        if (trailingContent != null) {
            trailingContent()
        } else if (showCrown) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCrownClick),
                contentAlignment = Alignment.Center
            ) {
                CrownIcon(color = palette.crownGold, size = 25.dp)
            }
        }
    }
}

@Composable
fun CrownIcon(
    color: Color,
    size: Dp = 24.dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.12f, h * 0.78f)
            lineTo(w * 0.08f, h * 0.30f)
            lineTo(w * 0.32f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.68f, h * 0.52f)
            lineTo(w * 0.92f, h * 0.30f)
            lineTo(w * 0.88f, h * 0.78f)
            close()
        }
        drawPath(path = path, color = color, style = Fill)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.12f, h * 0.82f),
            size = Size(w * 0.76f, h * 0.09f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
    }
}

/**
 * Exact rounded-left pentagon backspace tag with X inside matching the reference image.
 */
@Composable
fun BackspaceTagIcon(
    tint: Color,
    size: Dp = 26.dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.085f
        val path = Path().apply {
            moveTo(w * 0.34f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.22f)
            quadraticTo(w * 0.92f, h * 0.22f, w * 0.92f, h * 0.32f)
            lineTo(w * 0.92f, h * 0.68f)
            quadraticTo(w * 0.92f, h * 0.78f, w * 0.84f, h * 0.78f)
            lineTo(w * 0.34f, h * 0.78f)
            quadraticTo(w * 0.28f, h * 0.78f, w * 0.24f, h * 0.73f)
            lineTo(w * 0.09f, h * 0.54f)
            quadraticTo(w * 0.06f, h * 0.50f, w * 0.09f, h * 0.46f)
            lineTo(w * 0.24f, h * 0.27f)
            quadraticTo(w * 0.28f, h * 0.22f, w * 0.34f, h * 0.22f)
            close()
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = stroke, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )
        val cx = w * 0.59f
        val cy = h * 0.50f
        val xr = w * 0.115f
        drawLine(
            color = tint,
            start = Offset(cx - xr, cy - xr),
            end = Offset(cx + xr, cy + xr),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(cx + xr, cy - xr),
            end = Offset(cx - xr, cy + xr),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Pillowy squircle calculator key matching the reference design.
 */
enum class KeypadButtonStyle {
    DIGIT,
    FUNCTION,
    OPERATOR
}

@Composable
fun RowScope.CalculatorKey(
    weight: Float = 1f,
    style: KeypadButtonStyle,
    hapticsEnabled: Boolean,
    height: Dp = 64.dp,
    cornerRadius: Dp = 22.dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val palette = LocalPlusPalette.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "keyScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val brush = when (style) {
        KeypadButtonStyle.DIGIT -> palette.digitBrush
        KeypadButtonStyle.FUNCTION -> palette.funcBrush
        KeypadButtonStyle.OPERATOR -> palette.operatorBrush
    }
    val borderColor = when (style) {
        KeypadButtonStyle.DIGIT -> palette.digitButtonBorder
        KeypadButtonStyle.FUNCTION -> palette.funcButtonBorder
        KeypadButtonStyle.OPERATOR -> Color.Transparent
    }
    val shadowCol = if (style == KeypadButtonStyle.OPERATOR) {
        palette.purpleShadowColor
    } else {
        palette.shadowColor
    }
    val elevation = if (style == KeypadButtonStyle.OPERATOR) 10.dp else 6.dp

    Box(
        modifier = Modifier
            .weight(weight)
            .height(height)
            .scale(scale)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowCol,
                spotColor = shadowCol
            )
            .clip(shape)
            .background(brush)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(1.dp, borderColor, shape)
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                if (hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Exact 4-tab Bottom Navigation Bar matching the reference screenshot.
 */
@Composable
fun BottomNavBar(
    currentTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit
) {
    val palette = LocalPlusPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.navBarBackground)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = palette.navBarDivider, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem(
                label = strings.navCalculator,
                selected = currentTab == MainTab.CALCULATOR,
                onClick = { onSelectTab(MainTab.CALCULATOR) }
            ) { color, selected ->
                NavHomeIcon(color = color, filled = selected)
            }
            NavTabItem(
                label = strings.navHistory,
                selected = currentTab == MainTab.HISTORY,
                onClick = { onSelectTab(MainTab.HISTORY) }
            ) { color, _ ->
                NavClockIcon(color = color)
            }
            NavTabItem(
                label = strings.navConverters,
                selected = currentTab == MainTab.CONVERTERS,
                onClick = { onSelectTab(MainTab.CONVERTERS) }
            ) { color, _ ->
                NavConvertersGridIcon(color = color)
            }
            NavTabItem(
                label = strings.navSettings,
                selected = currentTab == MainTab.SETTINGS,
                onClick = { onSelectTab(MainTab.SETTINGS) }
            ) { color, _ ->
                NavSettingsGearIcon(color = color)
            }
        }
    }
}

@Composable
private fun RowScope.NavTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable (Color, Boolean) -> Unit
) {
    val palette = LocalPlusPalette.current
    val tint by animateColorAsState(
        targetValue = if (selected) palette.accentPurple else palette.navInactive,
        label = "navTint"
    )
    Column(
        modifier = Modifier
            .weight(1f)
            .height(62.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon(tint, selected)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 56.dp else 0.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) palette.accentPurple else Color.Transparent)
        )
    }
}

@Composable
private fun NavHomeIcon(color: Color, filled: Boolean) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.44f)
            lineTo(w * 0.88f, h * 0.86f)
            quadraticTo(w * 0.88f, h * 0.90f, w * 0.82f, h * 0.90f)
            lineTo(w * 0.62f, h * 0.90f)
            lineTo(w * 0.62f, h * 0.64f)
            lineTo(w * 0.38f, h * 0.64f)
            lineTo(w * 0.38f, h * 0.90f)
            lineTo(w * 0.18f, h * 0.90f)
            quadraticTo(w * 0.12f, h * 0.90f, w * 0.12f, h * 0.86f)
            lineTo(w * 0.12f, h * 0.44f)
            close()
        }
        if (filled) {
            drawPath(path = path, color = color, style = Fill)
        } else {
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = w * 0.085f, join = StrokeJoin.Round, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun NavClockIcon(color: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val stroke = w * 0.085f
        drawCircle(
            color = color,
            radius = w * 0.40f,
            style = Stroke(width = stroke)
        )
        drawLine(
            color = color,
            start = Offset(w * 0.50f, w * 0.50f),
            end = Offset(w * 0.50f, w * 0.28f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.50f, w * 0.50f),
            end = Offset(w * 0.67f, w * 0.60f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun NavConvertersGridIcon(color: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val stroke = w * 0.08f
        val boxSize = w * 0.29f
        val r = CornerRadius(w * 0.06f, w * 0.06f)

        // Top-left square
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.14f, w * 0.14f),
            size = Size(boxSize, boxSize),
            cornerRadius = r,
            style = Stroke(width = stroke)
        )
        // Bottom-left square
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.14f, w * 0.57f),
            size = Size(boxSize, boxSize),
            cornerRadius = r,
            style = Stroke(width = stroke)
        )
        // Bottom-right square
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.57f, w * 0.57f),
            size = Size(boxSize, boxSize),
            cornerRadius = r,
            style = Stroke(width = stroke)
        )
        // Top-right tilted diamond square matching the exact icon in reference image
        rotate(degrees = 45f, pivot = Offset(w * 0.715f, w * 0.285f)) {
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.57f, w * 0.14f),
                size = Size(boxSize, boxSize),
                cornerRadius = r,
                style = Stroke(width = stroke)
            )
        }
    }
}

@Composable
private fun NavSettingsGearIcon(color: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val c = Offset(w / 2f, w / 2f)
        val stroke = w * 0.085f
        val outerR = w * 0.36f
        val toothLen = w * 0.10f
        for (i in 0 until 8) {
            val angle = i * 45.0
            val rad = angle * kotlin.math.PI / 180.0
            val cosA = kotlin.math.cos(rad).toFloat()
            val sinA = kotlin.math.sin(rad).toFloat()
            drawLine(
                color = color,
                start = Offset(c.x + (outerR - w * 0.05f) * cosA, c.y + (outerR - w * 0.05f) * sinA),
                end = Offset(c.x + (outerR + toothLen) * cosA, c.y + (outerR + toothLen) * sinA),
                strokeWidth = w * 0.11f,
                cap = StrokeCap.Round
            )
        }
        drawCircle(
            color = color,
            radius = outerR * 0.85f,
            center = c,
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = color,
            radius = outerR * 0.36f,
            center = c,
            style = Stroke(width = stroke)
        )
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = LocalPlusPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(42.dp)
                .shadow(4.dp, CircleShape, ambientColor = palette.shadowColor, spotColor = palette.shadowColor)
                .clip(CircleShape)
                .background(palette.surfaceCard)
                .border(1.dp, palette.displayBorder, CircleShape)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = palette.textPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            color = palette.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailing != null) {
            trailing()
        }
    }
}
