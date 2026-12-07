package com.hesapmakinesiplus.app.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.ui.components.AppLogoIcon
import com.hesapmakinesiplus.app.ui.components.CrownIcon
import com.hesapmakinesiplus.app.ui.components.SubScreenTopBar
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.strings.TurkishStrings
import com.hesapmakinesiplus.app.ui.theme.HesapMakinesiPlusTheme
import com.hesapmakinesiplus.app.ui.theme.LocalPlusPalette

private enum class SettingsDialog {
    LANGUAGE,
    THEME,
    ABOUT,
    PRIVACY,
    TERMS,
    CONTACT,
    PREMIUM
}

/**
 * Settings screen matching the right-hand screen in the reference image 1:1.
 */
@Composable
fun SettingsScreen(
    language: AppLanguage,
    themeMode: AppThemeMode,
    hapticsEnabled: Boolean,
    strings: AppStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onOpenConverters: () -> Unit,
    onBack: () -> Unit,
    openPlusModalTrigger: Boolean = false,
    onConsumePlusModalTrigger: () -> Unit = {}
) {
    val palette = LocalPlusPalette.current
    val context = LocalContext.current
    var activeDialog by rememberSaveable(openPlusModalTrigger) {
        mutableStateOf(if (openPlusModalTrigger) SettingsDialog.PREMIUM else null)
    }
    if (openPlusModalTrigger) {
        onConsumePlusModalTrigger()
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            SubScreenTopBar(
                title = strings.navSettings,
                onBack = onBack
            )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Purple Gradient "Premium Üyelik" Banner Card (Top)
            val bannerShape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = bannerShape,
                        ambientColor = palette.purpleShadowColor,
                        spotColor = palette.purpleShadowColor
                    )
                    .clip(bannerShape)
                    .background(palette.operatorBrush)
                    .clickable { activeDialog = SettingsDialog.PREMIUM }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CrownIcon(color = Color.White, size = 28.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.settingsPremiumTitle,
                        color = Color.White,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.settingsPremiumSubtitle,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.82f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = palette.opGradientBottom,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Converters & Finance entry inside Settings
            SettingsRowCard(
                icon = Icons.Outlined.Calculate,
                title = strings.navConverters,
                onClick = onOpenConverters
            )

            // Settings cards in fixed top-to-bottom order
            SettingsRowCard(
                icon = Icons.Outlined.StarOutline,
                title = strings.settingsRateApp,
                onClick = {
                    val pkg = context.packageName
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
                        )
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, strings.rateAppFeedback, Toast.LENGTH_SHORT).show()
                    }
                }
            )
            SettingsRowCard(
                icon = Icons.Outlined.Share,
                title = strings.settingsShareApp,
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "${strings.appTitleMain} ${strings.appTitleBadge}")
                        putExtra(Intent.EXTRA_TEXT, strings.shareMessage)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, strings.settingsShareApp))
                }
            )
            SettingsRowCard(
                icon = Icons.Outlined.Language,
                title = strings.settingsLanguage,
                trailingValue = when (language) {
                    AppLanguage.TURKISH -> strings.langTurkish
                    AppLanguage.ENGLISH -> strings.langEnglish
                    AppLanguage.ARABIC -> strings.langArabic
                },
                onClick = { activeDialog = SettingsDialog.LANGUAGE }
            )
            SettingsRowCard(
                icon = Icons.Outlined.WbSunny,
                title = strings.settingsTheme,
                trailingValue = if (themeMode == AppThemeMode.LIGHT) strings.themeLight else strings.themeDark,
                onClick = { activeDialog = SettingsDialog.THEME }
            )
            SettingsRowCard(
                icon = Icons.Outlined.Info,
                title = strings.settingsAbout,
                onClick = { activeDialog = SettingsDialog.ABOUT }
            )
            SettingsRowCard(
                icon = Icons.Outlined.VerifiedUser,
                title = strings.settingsPrivacy,
                onClick = { activeDialog = SettingsDialog.PRIVACY }
            )
            SettingsRowCard(
                icon = Icons.Outlined.Description,
                title = strings.settingsTerms,
                onClick = { activeDialog = SettingsDialog.TERMS }
            )
            SettingsRowCard(
                icon = Icons.Outlined.MailOutline,
                title = strings.settingsContact,
                onClick = { activeDialog = SettingsDialog.CONTACT }
            )

            // Brand Header + Tagline + Swoosh (Bottom)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    AppLogoIcon(size = 54.dp, cornerRadius = 14.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = strings.appTitleMain,
                            color = palette.textPrimary,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.plusBadgeBrush)
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = strings.appTitleBadge,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.tagline,
                    color = palette.textSecondary,
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Curved purple gradient swoosh underneath tagline
                Canvas(
                    modifier = Modifier
                        .width(190.dp)
                        .height(12.dp)
                        .padding(top = 3.dp)
                ) {
                    val path = Path().apply {
                        moveTo(0f, size.height * 0.85f)
                        quadraticTo(
                            size.width * 0.50f,
                            0f,
                            size.width,
                            size.height * 0.65f
                        )
                    }
                    drawPath(
                        path = path,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                palette.accentPurple.copy(alpha = 0.08f),
                                palette.accentPurple,
                                palette.accentPurple.copy(alpha = 0.25f)
                            )
                        ),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            // Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = strings.settingsVersionFooter,
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.settingsCopyrightFooter,
                    color = palette.textSecondary.copy(alpha = 0.85f),
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        }
    }

    // Interactive Dialogs
    when (activeDialog) {
        SettingsDialog.LANGUAGE -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = palette.surfaceCard,
                title = { Text(strings.settingsLanguage, color = palette.textPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LanguageOptionRow(
                            label = strings.langTurkish,
                            selected = language == AppLanguage.TURKISH,
                            onClick = {
                                onSelectLanguage(AppLanguage.TURKISH)
                                activeDialog = null
                            }
                        )
                        LanguageOptionRow(
                            label = strings.langEnglish,
                            selected = language == AppLanguage.ENGLISH,
                            onClick = {
                                onSelectLanguage(AppLanguage.ENGLISH)
                                activeDialog = null
                            }
                        )
                        LanguageOptionRow(
                            label = strings.langArabic,
                            selected = language == AppLanguage.ARABIC,
                            onClick = {
                                onSelectLanguage(AppLanguage.ARABIC)
                                activeDialog = null
                            }
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text(strings.close, color = palette.accentPurple)
                    }
                }
            )
        }
        SettingsDialog.THEME -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = palette.surfaceCard,
                title = { Text(strings.settingsTheme, color = palette.textPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LanguageOptionRow(
                            label = strings.themeLight,
                            selected = themeMode == AppThemeMode.LIGHT,
                            onClick = {
                                onSelectTheme(AppThemeMode.LIGHT)
                                activeDialog = null
                            }
                        )
                        LanguageOptionRow(
                            label = strings.themeDark,
                            selected = themeMode == AppThemeMode.DARK,
                            onClick = {
                                onSelectTheme(AppThemeMode.DARK)
                                activeDialog = null
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.background)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.settingsHaptics, color = palette.textPrimary, fontSize = 14.sp)
                            Switch(
                                checked = hapticsEnabled,
                                onCheckedChange = onToggleHaptics,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = palette.accentPurple
                                )
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text(strings.close, color = palette.accentPurple)
                    }
                }
            )
        }
        SettingsDialog.ABOUT -> InfoModal(strings.settingsAbout, strings.aboutBody, strings.close) { activeDialog = null }
        SettingsDialog.PRIVACY -> InfoModal(strings.settingsPrivacy, strings.privacyBody, strings.close) { activeDialog = null }
        SettingsDialog.TERMS -> InfoModal(strings.settingsTerms, strings.termsBody, strings.close) { activeDialog = null }
        SettingsDialog.CONTACT -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = palette.surfaceCard,
                title = { Text(strings.settingsContact, color = palette.textPrimary, fontWeight = FontWeight.Bold) },
                text = { Text(strings.contactBody, color = palette.textSecondary, fontSize = 14.sp) },
                confirmButton = {
                    TextButton(onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:destekhesapmakinesiplus@gmail.com")
                            putExtra(Intent.EXTRA_SUBJECT, "${strings.appTitleMain} ${strings.appTitleBadge}")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "destekhesapmakinesiplus@gmail.com", Toast.LENGTH_SHORT).show()
                        }
                        activeDialog = null
                    }) {
                        Text(strings.contactSendEmail, color = palette.accentPurple, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text(strings.close, color = palette.textSecondary)
                    }
                }
            )
        }
        SettingsDialog.PREMIUM -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = palette.surfaceCard,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CrownIcon(color = palette.crownGold, size = 24.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.plusInfoTitle, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.plusInfoSubtitle, color = palette.textSecondary, fontSize = 13.5.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        strings.plusFeaturesList.forEach { feat ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = palette.accentPurple,
                                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(feat, color = palette.textPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text(strings.close, color = palette.accentPurple, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
        null -> Unit
    }
}

@Composable
private fun SettingsRowCard(
    icon: ImageVector,
    title: String,
    trailingValue: String? = null,
    onClick: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .shadow(4.dp, shape, ambientColor = palette.shadowColor, spotColor = palette.shadowColor)
            .clip(shape)
            .background(palette.surfaceCard)
            .border(1.dp, palette.displayBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accentPurple,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            color = palette.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailingValue != null) {
            Text(
                text = trailingValue,
                color = palette.textSecondary,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .widthIn(max = 110.dp)
                    .padding(start = 8.dp, end = 6.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun LanguageOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) palette.accentPurpleLight else palette.background)
            .border(1.dp, if (selected) palette.accentPurple else palette.displayBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = palette.textPrimary,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = palette.accentPurple,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun InfoModal(
    title: String,
    body: String,
    closeText: String,
    onDismiss: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val formatted = remember(body, palette) {
        buildAnnotatedString {
            val lines = body.lines()
            lines.forEachIndexed { idx, rawLine ->
                when {
                    rawLine.startsWith("# ") -> {
                        withStyle(
                            SpanStyle(
                                color = palette.textPrimary,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(rawLine.removePrefix("# "))
                        }
                    }
                    rawLine.trim() == "---" -> {
                        withStyle(SpanStyle(color = palette.displayBorder)) {
                            append("────────────────────────")
                        }
                    }
                    rawLine.startsWith("### ") -> {
                        withStyle(
                            SpanStyle(
                                color = palette.accentPurple,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(rawLine.removePrefix("### "))
                        }
                    }
                    else -> {
                        val line = if (rawLine.startsWith("- ")) "• " + rawLine.removePrefix("- ") else rawLine
                        var cursor = 0
                        while (cursor < line.length) {
                            val startBold = line.indexOf("**", cursor)
                            if (startBold == -1) {
                                append(line.substring(cursor))
                                break
                            }
                            val endBold = line.indexOf("**", startBold + 2)
                            if (endBold == -1) {
                                append(line.substring(cursor))
                                break
                            }
                            if (startBold > cursor) {
                                append(line.substring(cursor, startBold))
                            }
                            withStyle(
                                SpanStyle(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append(line.substring(startBold + 2, endBold))
                            }
                            cursor = endBold + 2
                        }
                    }
                }
                if (idx < lines.lastIndex) append("\n")
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceCard,
        title = { Text(title, color = palette.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Box(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = formatted,
                    color = palette.textSecondary,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(closeText, color = palette.accentPurple, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Preview(name = "Small 320dp", widthDp = 320, heightDp = 533, showBackground = true)
@Preview(name = "Standard 360dp", widthDp = 360, heightDp = 640, showBackground = true)
@Preview(name = "Large 393dp Font 1.3", widthDp = 393, heightDp = 851, fontScale = 1.3f, showBackground = true)
@Preview(name = "Small 320dp Font 1.5", widthDp = 320, heightDp = 568, fontScale = 1.5f, showBackground = true)
@Preview(name = "Landscape", widthDp = 640, heightDp = 360, showBackground = true)
@Preview(name = "Tablet", widthDp = 800, heightDp = 1280, showBackground = true)
@Composable
private fun SettingsScreenResponsivePreview() {
    HesapMakinesiPlusTheme(darkTheme = false) {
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
