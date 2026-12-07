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
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import com.hesapmakinesiplus.app.domain.engine.UnitConverterEngine
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.UnitCategory
import com.hesapmakinesiplus.app.domain.model.UnitDef
import com.hesapmakinesiplus.app.platform.rememberPlatformServices
import com.hesapmakinesiplus.app.ui.components.SubScreenTopBar
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.theme.LocalPlusPalette

@Composable
fun UnitConverterScreen(
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val platformServices = rememberPlatformServices()
    val focusManager = LocalFocusManager.current

    var selectedCategory by rememberSaveable { mutableStateOf(UnitCategory.LENGTH) }
    val units = remember(selectedCategory) { UnitConverterEngine.unitsForCategory(selectedCategory) }
    var fromUnitId by rememberSaveable(selectedCategory) { mutableStateOf(units.getOrElse(2) { units.first() }.id) }
    var toUnitId by rememberSaveable(selectedCategory) { mutableStateOf(units.getOrElse(3) { units.last() }.id) }
    val fromUnit = units.firstOrNull { it.id == fromUnitId } ?: units.first()
    val toUnit = units.firstOrNull { it.id == toUnitId } ?: units.last()
    var inputText by rememberSaveable { mutableStateOf("") }

    val parsedInput = NumberFormatter.parseInput(inputText) ?: 0.0
    val converted = remember(parsedInput, fromUnit, toUnit) {
        UnitConverterEngine.convert(parsedInput, fromUnit, toUnit)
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
        SubScreenTopBar(title = strings.toolUnitTitle, onBack = onBack)

        // Category pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitCategory.entries.forEach { cat ->
                val selected = cat == selectedCategory
                val shape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .clip(shape)
                        .background(if (selected) palette.operatorBrush else palette.digitBrush)
                        .border(1.dp, if (selected) Color.Transparent else palette.displayBorder, shape)
                        .clickable {
                            selectedCategory = cat
                            val nextUnits = UnitConverterEngine.unitsForCategory(cat)
                            fromUnitId = nextUnits.first().id
                            toUnitId = nextUnits.getOrElse(1) { nextUnits.first() }.id
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = strings.categoryName(cat),
                        color = if (selected) Color.White else palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                            UnitDropdownPill(
                                selected = fromUnit,
                                units = units,
                                language = language,
                                onSelect = { fromUnitId = it.id }
                            )
                        }
                        Text(strings.unitInputLabel, color = palette.textSecondary, fontSize = 12.sp, maxLines = 1)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    BasicTextField(
                        value = inputText,
                        onValueChange = { next ->
                            if (next.length <= 16 && next.all { it.isDigit() || it == '.' || it == ',' || it == '-' }) {
                                inputText = next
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
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        ),
                        cursorBrush = SolidColor(palette.accentPurple),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .shadow(8.dp, CircleShape, ambientColor = palette.purpleShadowColor, spotColor = palette.purpleShadowColor)
                            .clip(CircleShape)
                            .background(palette.operatorBrush)
                            .clickable {
                                val old = fromUnitId
                                fromUnitId = toUnitId
                                toUnitId = old
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = strings.unitSwap,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            item {
                val cardShape = RoundedCornerShape(22.dp)
                val formatted = NumberFormatter.formatNumber(converted, language, 8)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, cardShape, ambientColor = palette.shadowColor, spotColor = palette.shadowColor)
                        .clip(cardShape)
                        .background(palette.displayBrush)
                        .border(1.dp, palette.displayBorder, cardShape)
                        .clickable {
                            platformServices.copyToClipboard("unit", formatted, strings.copiedToClipboard)
                        }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            UnitDropdownPill(
                                selected = toUnit,
                                units = units,
                                language = language,
                                onSelect = { toUnitId = it.id }
                            )
                        }
                        Text(strings.unitOutputLabel, color = palette.textSecondary, fontSize = 12.sp, maxLines = 1)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "$formatted ${toUnit.symbol}",
                        color = palette.resultText,
                        fontSize = if (formatted.length > 14) 24.sp else 30.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    )
                }
            }

            // All-units quick comparison list
            items(units.filter { it.id != fromUnit.id }) { target ->
                val v = UnitConverterEngine.convert(parsedInput, fromUnit, target)
                val shape = RoundedCornerShape(16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.displayBorder, shape)
                        .clickable { toUnitId = target.id }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = target.localizedName(language),
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Text(
                        text = "${NumberFormatter.formatNumber(v, language, 6)} ${target.symbol}",
                        color = palette.accentPurple,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 170.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
        }
    }
}

@Composable
private fun UnitDropdownPill(
    selected: UnitDef,
    units: List<UnitDef>,
    language: AppLanguage,
    onSelect: (UnitDef) -> Unit
) {
    val palette = LocalPlusPalette.current
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(palette.accentPurpleLight)
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${selected.localizedName(language)} (${selected.symbol})",
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = palette.accentPurple,
                modifier = Modifier.size(18.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(palette.surfaceCard)
        ) {
            units.forEach { u ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${u.localizedName(language)} (${u.symbol})",
                            color = palette.textPrimary
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(u)
                    }
                )
            }
        }
    }
}
