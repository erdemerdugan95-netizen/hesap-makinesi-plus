package com.hesapmakinesiplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.CurrencyCatalog
import com.hesapmakinesiplus.app.domain.model.CurrencyInfo
import com.hesapmakinesiplus.app.domain.model.ExchangeRatesState
import com.hesapmakinesiplus.app.platform.rememberPlatformServices
import com.hesapmakinesiplus.app.ui.components.SubScreenTopBar
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.theme.LocalPlusPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterScreen(
    ratesState: ExchangeRatesState,
    initialPair: Pair<String, String>,
    language: AppLanguage,
    strings: AppStrings,
    convertFn: (Double, String, String) -> Double,
    onPairChanged: (String, String) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val platformServices = rememberPlatformServices()
    val focusManager = LocalFocusManager.current

    var amountText by rememberSaveable { mutableStateOf("") }
    var fromCode by rememberSaveable { mutableStateOf(initialPair.first) }
    var toCode by rememberSaveable { mutableStateOf(initialPair.second) }
    var pickingForSource by rememberSaveable { mutableStateOf<Boolean?>(null) }

    val currencies = CurrencyCatalog.SUPPORTED_CURRENCIES
    val fromInfo = currencies.firstOrNull { it.code == fromCode } ?: currencies.first()
    val toInfo = currencies.firstOrNull { it.code == toCode } ?: currencies[1]

    val parsedAmount = NumberFormatter.parseInput(amountText) ?: 0.0
    val convertedAmount = remember(parsedAmount, fromCode, toCode, ratesState.rates) {
        convertFn(parsedAmount, fromCode, toCode)
    }
    val oneUnitRate = remember(fromCode, toCode, ratesState.rates) {
        convertFn(1.0, fromCode, toCode)
    }

    val statusTime = remember(ratesState.lastUpdatedMillis) {
        if (ratesState.lastUpdatedMillis > 0L) {
            platformServices.formatMonthDayHourMinute(ratesState.lastUpdatedMillis)
        } else {
            "—"
        }
    }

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
            title = strings.toolCurrencyTitle,
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = onRefresh,
                    enabled = !ratesState.isLoading,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(palette.accentPurpleLight)
                ) {
                    if (ratesState.isLoading) {
                        CircularProgressIndicator(
                            color = palette.accentPurple,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = strings.currencyRefresh,
                            tint = palette.accentPurple
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Status chip
            item {
                val isLive = !ratesState.isOfflineCache && ratesState.lastUpdatedMillis > 0L
                val statusLabel = if (ratesState.isLoading) {
                    strings.currencyUpdating
                } else if (isLive) {
                    "${strings.currencyLiveLabel} • ${strings.currencyUpdatedAt}: $statusTime"
                } else {
                    "${strings.currencyOfflineLabel} • ${strings.currencyUpdatedAt}: $statusTime"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accentPurpleLight.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isLive) palette.successGreen else palette.crownGold)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusLabel,
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // From Card
            item {
                val cardShape = RoundedCornerShape(22.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, cardShape, ambientColor = palette.shadowColor, spotColor = palette.shadowColor)
                        .clip(cardShape)
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.displayBorder, cardShape)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            CurrencyPickerPill(
                                info = fromInfo,
                                language = language,
                                onClick = { pickingForSource = true }
                            )
                        }
                        Text(
                            text = strings.currencyAmountLabel,
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    BasicTextField(
                        value = amountText,
                        onValueChange = { next ->
                            if (next.length <= 16 && next.all { it.isDigit() || it == '.' || it == ',' }) {
                                amountText = next
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        textStyle = TextStyle(
                            color = palette.resultText,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        ),
                        cursorBrush = SolidColor(palette.accentPurple),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Swap Button
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(8.dp, CircleShape, ambientColor = palette.purpleShadowColor, spotColor = palette.purpleShadowColor)
                            .clip(CircleShape)
                            .background(palette.operatorBrush)
                            .clickable {
                                val oldFrom = fromCode
                                fromCode = toCode
                                toCode = oldFrom
                                onPairChanged(fromCode, toCode)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // To Result Card
            item {
                val cardShape = RoundedCornerShape(22.dp)
                val formattedOut = NumberFormatter.formatCurrency(convertedAmount, language, 2)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, cardShape, ambientColor = palette.shadowColor, spotColor = palette.shadowColor)
                        .clip(cardShape)
                        .background(palette.displayBrush)
                        .border(1.dp, palette.displayBorder, cardShape)
                        .clickable {
                            platformServices.copyToClipboard("currency", formattedOut, strings.copiedToClipboard)
                        }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            CurrencyPickerPill(
                                info = toInfo,
                                language = language,
                                onClick = { pickingForSource = false }
                            )
                        }
                        Text(
                            text = "1 $fromCode = ${NumberFormatter.formatNumber(oneUnitRate, language, 4)} $toCode",
                            color = palette.accentPurple,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 150.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "${toInfo.symbol} $formattedOut",
                        color = palette.resultText,
                        fontSize = if (formattedOut.length > 13) 26.sp else 34.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    )
                }
            }

            // Popular quick rates relative to selected source currency
            item {
                Text(
                    text = "${strings.currencyPopularRates} (1 $fromCode)",
                    color = palette.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            val popular = listOf("TRY", "USD", "EUR", "GBP", "CHF", "JPY", "SAR", "AED")
                .filter { it != fromCode }
                .mapNotNull { code -> currencies.firstOrNull { it.code == code } }

            items(popular) { info ->
                val rateVal = convertFn(1.0, fromCode, info.code)
                val shape = RoundedCornerShape(16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.displayBorder, shape)
                        .clickable {
                            toCode = info.code
                            onPairChanged(fromCode, toCode)
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = info.flag, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = info.code,
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = info.localizedName(language),
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = "${NumberFormatter.formatNumber(rateVal, language, 4)} ${info.symbol}",
                        color = palette.accentPurple,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
    }

    if (pickingForSource != null) {
        var query by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { pickingForSource = null },
            containerColor = palette.surfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = strings.currencySelectTitle,
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.background)
                        .border(1.dp, palette.displayBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.accentPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(strings.currencySearchHint, color = palette.textSecondary, fontSize = 13.5.sp)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = palette.textPrimary, fontSize = 14.sp),
                            cursorBrush = SolidColor(palette.accentPurple),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                val matching = currencies.filter {
                    val q = query.trim().lowercase()
                    q.isEmpty() || it.code.lowercase().contains(q) ||
                        it.nameTr.lowercase().contains(q) ||
                        it.nameEn.lowercase().contains(q) ||
                        it.nameAr.lowercase().contains(q)
                }
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(matching, key = { it.code }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.background)
                                .clickable {
                                    if (pickingForSource == true) {
                                        fromCode = item.code
                                    } else {
                                        toCode = item.code
                                    }
                                    onPairChanged(fromCode, toCode)
                                    pickingForSource = null
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item.flag, fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.code, color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = item.localizedName(language),
                                    color = palette.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Text(item.symbol, color = palette.accentPurple, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyPickerPill(
    info: CurrencyInfo,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val palette = LocalPlusPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.accentPurpleLight)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = info.flag, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = info.code,
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = info.localizedName(language),
                color = palette.textSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = palette.accentPurple,
            modifier = Modifier.size(18.dp)
        )
    }
}
