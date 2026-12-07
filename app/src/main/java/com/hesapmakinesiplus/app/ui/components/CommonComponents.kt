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

            // Top-left sweeping lavender waves
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.waveBlobPrimary.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
                        palette.waveBlobSecondary.copy(alpha = if (palette.isDark) 0.25f else 0.42f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.10f, h * 0.04f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.10f, h * 0.04f)
            )

            // Secondary subtle curved ribbon top-left
            val topRibbon = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.42f, 0f)
                cubicTo(w * 0.30f, h * 0.09f, w * 0.15f, h * 0.10f, 0f, h * 0.16f)
                close()
            }
            drawPath(
                path = topRibbon,
                brush = Brush.linearGradient(
                    colors = listOf(
                        palette.waveBlobPrimary.copy(alpha = if (palette.isDark) 0.30f else 0.38f),
                        Color.Transparent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.38f, h * 0.16f)
                )
            )

            // Bottom-right soft lavender glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.waveBlobPrimary.copy(alpha = if (palette.isDark) 0.42f else 0.52f),
                        palette.waveBlobSecondary.copy(alpha = if (palette.isDark) 0.18f else 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.94f, h * 0.85f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.94f, h * 0.85f)
            )
        }
        content()
    }
}

/**
 * Exact rounded-square purple gradient app icon with 2x2 (+, -, ×, =) symbols.
 */
@Composable
fun AppLogoIcon(
    size: Dp = 46.dp,
    cornerRadius: Dp = 13.dp
) {
    val palette = LocalPlusPalette.current
    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = palette.purpleShadowColor,
                spotColor = palette.purpleShadowColor
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(palette.logoBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.24f)) {
            val s = this.size.minDimension
            val strokeW = s * 0.135f
            val c1 = s * 0.24f
            val c2 = s * 0.76f
            val r = s * 0.145f

            // Top-left: +
            drawLine(
                color = Color.White,
                start = Offset(c1 - r, c1),
                end = Offset(c1 + r, c1),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(c1, c1 - r),
                end = Offset(c1, c1 + r),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Top-right: -
            drawLine(
                color = Color.White,
                start = Offset(c2 - r, c1),
                end = Offset(c2 + r, c1),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Bottom-left: ×
            val xr = r * 0.85f
            drawLine(
                color = Color.White,
                start = Offset(c1 - xr, c2 - xr),
                end = Offset(c1 + xr, c2 + xr),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(c1 + xr, c2 - xr),
                end = Offset(c1 - xr, c2 + xr),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Bottom-right: =
            val eqGap = r * 0.48f
            drawLine(
                color = Color.White,
                start = Offset(c2 - r, c2 - eqGap),
                end = Offset(c2 + r, c2 - eqGap),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(c2 - r, c2 + eqGap),
                end = Offset(c2 + r, c2 + eqGap),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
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
            val rad = Math.toRadians(angle)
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
