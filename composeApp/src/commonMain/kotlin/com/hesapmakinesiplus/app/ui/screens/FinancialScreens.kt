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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.hesapmakinesiplus.app.domain.engine.FinancialCalculator
import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.PercentageMode
import com.hesapmakinesiplus.app.domain.model.VatDirection
import com.hesapmakinesiplus.app.ui.components.SubScreenTopBar
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.theme.LocalPlusPalette

@Composable
private fun FinanceInputCard(
    label: String,
    value: String,
    suffix: String = "",
    allowDecimal: Boolean = true,
    headerAction: (@Composable () -> Unit)? = null,
    onValueChange: (String) -> Unit
) {
    val palette = LocalPlusPalette.current
    val focusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(5.dp, shape, ambientColor = palette.shadowColor, spotColor = palette.shadowColor)
            .clip(shape)
            .background(palette.surfaceCard)
            .border(1.dp, palette.displayBorder, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = palette.textSecondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            if (headerAction != null) {
                headerAction()
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value,
                onValueChange = { next ->
                    val validChars = if (allowDecimal) {
                        next.all { it.isDigit() || it == '.' || it == ',' }
                    } else {
                        next.all { it.isDigit() }
                    }
                    if (next.length <= 16 && validChars) {
                        onValueChange(next)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                textStyle = TextStyle(
                    color = palette.textPrimary,
                    fontSize = if (value.length > 10) 19.sp else 24.sp,
                    fontWeight = FontWeight.Bold
                ),
                cursorBrush = SolidColor(palette.accentPurple),
                modifier = Modifier.weight(1f)
            )
            if (suffix.isNotEmpty()) {
                Text(
                    text = suffix,
                    color = palette.accentPurple,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FinanceResultCard(
    primaryLabel: String,
    primaryValue: String,
    rows: List<Pair<String, String>> = emptyList()
) {
    val palette = LocalPlusPalette.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, shape, ambientColor = palette.purpleShadowColor, spotColor = palette.purpleShadowColor)
            .clip(shape)
            .background(palette.operatorBrush)
            .padding(20.dp)
    ) {
        Text(
            text = primaryLabel,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = primaryValue,
            color = Color.White,
            fontSize = if (primaryValue.length > 14) 26.sp else 34.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        )
        if (rows.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.22f))
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { (k, v) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = k,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            text = v,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PillChipRow(
    items: List<Pair<String, Boolean>>,
    onClickIndex: (Int) -> Unit
) {
    val palette = LocalPlusPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEachIndexed { idx, (label, selected) ->
            val shape = RoundedCornerShape(13.dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (selected) palette.operatorBrush else palette.digitBrush)
                    .border(1.dp, if (selected) Color.Transparent else palette.displayBorder, shape)
                    .clickable { onClickIndex(idx) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    text = label,
                    color = if (selected) Color.White else palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 1. PERCENTAGE SCREEN
// ---------------------------------------------------------------------------
@Composable
fun PercentageScreen(
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit
) {
    var mode by rememberSaveable { mutableStateOf(PercentageMode.PERCENT_OF) }
    var firstText by rememberSaveable { mutableStateOf("") }
    var secondText by rememberSaveable { mutableStateOf("") }

    val modes = listOf(
        PercentageMode.PERCENT_OF to strings.pctModePercentOf,
        PercentageMode.WHAT_PERCENT to strings.pctModeWhatPercent,
        PercentageMode.PERCENT_CHANGE to strings.pctModeChange,
        PercentageMode.ADD_SUB_PERCENT to strings.pctModeAddSub
    )

    val firstVal = NumberFormatter.parseInput(firstText) ?: 0.0
    val secondVal = NumberFormatter.parseInput(secondText) ?: 0.0
    val result = FinancialCalculator.calculatePercentage(mode, firstVal, secondVal)

    val (label1, label2) = when (mode) {
        PercentageMode.PERCENT_OF -> strings.pctRateLabel to strings.pctBaseValueLabel
        PercentageMode.WHAT_PERCENT -> strings.pctPartValueLabel to strings.pctWholeValueLabel
        PercentageMode.PERCENT_CHANGE -> strings.pctInitialValueLabel to strings.pctFinalValueLabel
        PercentageMode.ADD_SUB_PERCENT -> strings.pctBaseValueLabel to strings.pctRateLabel
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
        SubScreenTopBar(title = strings.toolPercentageTitle, onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PillChipRow(
                    items = modes.map { it.second to (it.first == mode) },
                    onClickIndex = { idx -> mode = modes[idx].first }
                )
            }
            item {
                FinanceInputCard(
                    label = label1,
                    value = firstText,
                    suffix = if (mode == PercentageMode.PERCENT_OF) "%" else "",
                    onValueChange = { firstText = it }
                )
            }
            item {
                FinanceInputCard(
                    label = label2,
                    value = secondText,
                    suffix = if (mode == PercentageMode.ADD_SUB_PERCENT) "%" else "",
                    onValueChange = { secondText = it }
                )
            }
            item {
                when (mode) {
                    PercentageMode.PERCENT_OF -> {
                        FinanceResultCard(
                            primaryLabel = strings.pctResultLabel,
                            primaryValue = NumberFormatter.formatNumber(result?.primaryValue ?: 0.0, language, 4)
                        )
                    }
                    PercentageMode.WHAT_PERCENT -> {
                        val v = result?.primaryValue?.let { "${NumberFormatter.formatNumber(it, language, 2)}%" } ?: "—"
                        FinanceResultCard(
                            primaryLabel = strings.pctResultLabel,
                            primaryValue = v
                        )
                    }
                    PercentageMode.PERCENT_CHANGE -> {
                        val pct = result?.primaryValue
                        val diff = result?.secondaryValue
                        val sign = if ((pct ?: 0.0) > 0) "+" else ""
                        FinanceResultCard(
                            primaryLabel = strings.pctModeChange,
                            primaryValue = if (pct != null) "$sign${NumberFormatter.formatNumber(pct, language, 2)}%" else "—",
                            rows = if (diff != null) {
                                listOf(strings.pctDifferenceLabel to NumberFormatter.formatNumber(diff, language, 2))
                            } else emptyList()
                        )
                    }
                    PercentageMode.ADD_SUB_PERCENT -> {
                        FinanceResultCard(
                            primaryLabel = strings.pctIncreaseResult,
                            primaryValue = NumberFormatter.formatNumber(result?.primaryValue ?: 0.0, language, 2),
                            rows = listOf(
                                strings.pctDecreaseResult to NumberFormatter.formatNumber(result?.secondaryValue ?: 0.0, language, 2)
                            )
                        )
                    }
                }
            }
        }
    }
    }
}

// ---------------------------------------------------------------------------
// 2. DISCOUNT SCREEN
// ---------------------------------------------------------------------------
@Composable
fun DiscountScreen(
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit
) {
    var priceText by rememberSaveable { mutableStateOf("") }
    var discText by rememberSaveable { mutableStateOf("") }
    var extraDiscText by rememberSaveable { mutableStateOf("") }
    var extraIsAmount by rememberSaveable { mutableStateOf(false) }
    var vatText by rememberSaveable { mutableStateOf("") }

    val price = NumberFormatter.parseInput(priceText) ?: 0.0
    val disc = NumberFormatter.parseInput(discText) ?: 0.0
    val extra = NumberFormatter.parseInput(extraDiscText) ?: 0.0
    val vat = NumberFormatter.parseInput(vatText) ?: 0.0
    val res = FinancialCalculator.calculateDiscount(
        originalPrice = price,
        discountPercent = disc,
        extraDiscountPercent = extra,
        vatPercent = vat,
        extraDiscountAsAmount = extraIsAmount
    )
    val presets = listOf("10", "20", "25", "30", "50", "70")
    val palette = LocalPlusPalette.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
        SubScreenTopBar(title = strings.toolDiscountTitle, onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FinanceInputCard(
                    label = strings.discOriginalPrice,
                    value = priceText,
                    onValueChange = { priceText = it }
                )
            }
            item {
                PillChipRow(
                    items = presets.map { "%$it" to (discText == it) },
                    onClickIndex = { idx -> discText = presets[idx] }
                )
            }
            item {
                FinanceInputCard(
                    label = strings.discRatePercent,
                    value = discText,
                    suffix = "%",
                    onValueChange = { discText = it }
                )
            }
            item {
                FinanceInputCard(
                    label = if (extraIsAmount) strings.discExtraAmountLabel else strings.discExtraRatePercent,
                    value = extraDiscText,
                    suffix = if (extraIsAmount) "" else "%",
                    headerAction = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("%" to false, strings.discExtraModeAmount to true).forEach { (title, isAmt) ->
                                val selected = extraIsAmount == isAmt
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) palette.accentPurple else palette.accentPurpleLight)
                                        .clickable { extraIsAmount = isAmt }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = title,
                                        color = if (selected) Color.White else palette.accentPurple,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    },
                    onValueChange = { extraDiscText = it }
                )
            }
            item {
                FinanceInputCard(
                    label = strings.discVatOptional,
                    value = vatText,
                    suffix = "%",
                    onValueChange = { vatText = it }
                )
            }
            item {
                val rows = buildList {
                    add(strings.discYouSave to NumberFormatter.formatCurrency(res.totalSavings, language))
                    add(strings.discEffectiveRate to "${NumberFormatter.formatNumber(res.effectiveDiscountPercent, language, 2)}%")
                    if (res.vatAmount > 0.0) {
                        add(strings.discVatAmount to NumberFormatter.formatCurrency(res.vatAmount, language))
                    }
                }
                FinanceResultCard(
                    primaryLabel = strings.discFinalPrice,
                    primaryValue = NumberFormatter.formatCurrency(res.finalPrice, language),
                    rows = rows
                )
            }
        }
    }
    }
}

// ---------------------------------------------------------------------------
// 3. VAT / KDV SCREEN
// ---------------------------------------------------------------------------
@Composable
fun VatScreen(
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit
) {
    var direction by rememberSaveable { mutableStateOf(VatDirection.EXCLUDED_TO_INCLUDED) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var rateText by rememberSaveable { mutableStateOf("") }

    val amount = NumberFormatter.parseInput(amountText) ?: 0.0
    val rate = NumberFormatter.parseInput(rateText) ?: 0.0
    val res = FinancialCalculator.calculateVat(amount, rate, direction)
    val ratePresets = listOf("1", "10", "20")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
        SubScreenTopBar(title = strings.toolVatTitle, onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PillChipRow(
                    items = listOf(
                        strings.vatExcludedToIncluded to (direction == VatDirection.EXCLUDED_TO_INCLUDED),
                        strings.vatIncludedToExcluded to (direction == VatDirection.INCLUDED_TO_EXCLUDED)
                    ),
                    onClickIndex = { idx ->
                        direction = if (idx == 0) VatDirection.EXCLUDED_TO_INCLUDED else VatDirection.INCLUDED_TO_EXCLUDED
                    }
                )
            }
            item {
                FinanceInputCard(
                    label = strings.vatAmountInput,
                    value = amountText,
                    onValueChange = { amountText = it }
                )
            }
            item {
                PillChipRow(
                    items = ratePresets.map { "%$it" to (rateText == it) },
                    onClickIndex = { idx -> rateText = ratePresets[idx] }
                )
            }
            item {
                FinanceInputCard(
                    label = strings.vatRateInput,
                    value = rateText,
                    suffix = "%",
                    onValueChange = { rateText = it }
                )
            }
            item {
                FinanceResultCard(
                    primaryLabel = if (direction == VatDirection.EXCLUDED_TO_INCLUDED) strings.vatGrossAmount else strings.vatNetAmount,
                    primaryValue = NumberFormatter.formatCurrency(
                        if (direction == VatDirection.EXCLUDED_TO_INCLUDED) res.grossAmount else res.netAmount,
                        language
                    ),
                    rows = listOf(
                        strings.vatNetAmount to NumberFormatter.formatCurrency(res.netAmount, language),
                        "${strings.vatTaxAmount} (%${NumberFormatter.formatNumber(res.ratePercent, language, 2)})" to
                            NumberFormatter.formatCurrency(res.vatAmount, language),
                        strings.vatGrossAmount to NumberFormatter.formatCurrency(res.grossAmount, language)
                    )
                )
            }
        }
    }
    }
}

// ---------------------------------------------------------------------------
// 4. LOAN SCREEN
// ---------------------------------------------------------------------------
@Composable
fun LoanScreen(
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit
) {
    val palette = LocalPlusPalette.current
    var amountText by rememberSaveable { mutableStateOf("") }
    var rateText by rememberSaveable { mutableStateOf("") }
    var isAnnual by rememberSaveable { mutableStateOf(false) }
    var termText by rememberSaveable { mutableStateOf("") }
    var isYears by rememberSaveable { mutableStateOf(false) }
    var termLimitWarning by rememberSaveable { mutableStateOf(false) }
    var includeTrTax by rememberSaveable { mutableStateOf(false) }
    var showSchedule by rememberSaveable { mutableStateOf(false) }

    val maxTerm = if (isYears) FinancialCalculator.MAX_LOAN_YEARS else FinancialCalculator.MAX_LOAN_MONTHS
    val principal = NumberFormatter.parseInput(amountText) ?: 0.0
    val rate = NumberFormatter.parseInput(rateText) ?: 0.0
    val rawTerm = termText.toIntOrNull() ?: 0
    val isTermValid = rawTerm in 1..maxTerm
    val months = if (isTermValid) (if (isYears) rawTerm * 12 else rawTerm) else 0
    val loan = FinancialCalculator.calculateLoan(
        principal = principal,
        ratePercent = rate,
        isAnnualRate = isAnnual,
        termMonths = months,
        includeTurkeyConsumerTax = includeTrTax
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
        SubScreenTopBar(title = strings.toolLoanTitle, onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FinanceInputCard(
                    label = strings.loanAmount,
                    value = amountText,
                    onValueChange = { amountText = it }
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChipRow(
                        items = listOf(
                            strings.loanMonthlyRate to !isAnnual,
                            strings.loanAnnualRate to isAnnual
                        ),
                        onClickIndex = { idx -> isAnnual = (idx == 1) }
                    )
                    FinanceInputCard(
                        label = strings.loanRate,
                        value = rateText,
                        suffix = "%",
                        onValueChange = { rateText = it }
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChipRow(
                        items = listOf(
                            strings.loanMonths to !isYears,
                            strings.loanYears to isYears
                        ),
                        onClickIndex = { idx ->
                            val nextIsYears = (idx == 1)
                            if (nextIsYears != isYears) {
                                isYears = nextIsYears
                                val currentVal = termText.toIntOrNull()
                                if (currentVal != null) {
                                    if (nextIsYears && currentVal > FinancialCalculator.MAX_LOAN_YEARS) {
                                        val convertedYears = (currentVal / 12).coerceIn(1, FinancialCalculator.MAX_LOAN_YEARS)
                                        termText = convertedYears.toString()
                                        termLimitWarning = false
                                    } else if (!nextIsYears && currentVal <= FinancialCalculator.MAX_LOAN_YEARS) {
                                        termLimitWarning = false
                                    }
                                }
                            }
                        }
                    )
                    FinanceInputCard(
                        label = strings.loanTerm,
                        value = termText,
                        suffix = if (isYears) strings.loanYears else strings.loanMonths,
                        allowDecimal = false,
                        onValueChange = { next ->
                            if (next.isEmpty()) {
                                termText = ""
                                termLimitWarning = false
                            } else {
                                val parsed = next.toIntOrNull()
                                if (parsed != null) {
                                    if (parsed > maxTerm) {
                                        termLimitWarning = true
                                    } else {
                                        termText = next
                                        termLimitWarning = false
                                    }
                                }
                            }
                        }
                    )
                    if (termLimitWarning) {
                        Text(
                            text = strings.loanMaxTermWarning,
                            color = palette.errorRed,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
            item {
                val shape = RoundedCornerShape(18.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.displayBorder, shape)
                        .clickable { includeTrTax = !includeTrTax }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(strings.loanIncludeTrTax, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(strings.loanIncludeTrTaxSub, color = palette.textSecondary, fontSize = 12.sp)
                    }
                    Switch(
                        checked = includeTrTax,
                        onCheckedChange = { includeTrTax = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = palette.accentPurple)
                    )
                }
            }
            if (loan != null) {
                item {
                    val rows = buildList {
                        add(strings.loanTotalPayment to NumberFormatter.formatCurrency(loan.totalPayment, language))
                        add(strings.loanTotalInterest to NumberFormatter.formatCurrency(loan.totalInterest, language))
                        if (includeTrTax) {
                            add(strings.loanTotalTax to NumberFormatter.formatCurrency(loan.totalTax, language))
                        }
                    }
                    FinanceResultCard(
                        primaryLabel = strings.loanMonthlyPayment,
                        primaryValue = NumberFormatter.formatCurrency(loan.monthlyPayment, language),
                        rows = rows
                    )
                }
                item {
                    val btnShape = RoundedCornerShape(14.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(btnShape)
                            .background(palette.accentPurpleLight)
                            .clickable { showSchedule = !showSchedule }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (showSchedule) strings.loanHideSchedule else strings.loanShowSchedule,
                            color = palette.accentPurple,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (showSchedule) {
                    item(key = "schedule_header") {
                        val headerShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(headerShape)
                                .background(palette.surfaceCard)
                                .border(1.dp, palette.displayBorder, headerShape)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = strings.loanScheduleMonth,
                                    modifier = Modifier.weight(0.48f),
                                    color = palette.accentPurple,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.loanScheduleInstallment,
                                    modifier = Modifier.weight(1.18f),
                                    color = palette.accentPurple,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.loanSchedulePrincipal,
                                    modifier = Modifier.weight(1.15f),
                                    color = palette.accentPurple,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.loanScheduleBalance,
                                    modifier = Modifier.weight(1.19f),
                                    color = palette.accentPurple,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    items(loan.schedule, key = { it.month }) { row ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.surfaceCard)
                                .padding(horizontal = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${row.month}",
                                    modifier = Modifier.weight(0.48f),
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = NumberFormatter.formatCurrency(row.payment, language),
                                    modifier = Modifier.weight(1.18f),
                                    color = palette.textPrimary,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = NumberFormatter.formatCurrency(row.principalPart, language),
                                    modifier = Modifier.weight(1.15f),
                                    color = palette.textPrimary,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = NumberFormatter.formatCurrency(row.remainingBalance, language),
                                    modifier = Modifier.weight(1.19f),
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            HorizontalDivider(color = palette.displayBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
    }
}
