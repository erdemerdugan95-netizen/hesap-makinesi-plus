package com.hesapmakinesiplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hesapmakinesiplus.app.ui.ConverterSubScreen
import com.hesapmakinesiplus.app.ui.components.SubScreenTopBar
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.theme.LocalPlusPalette

private data class ConverterToolCardData(
    val target: ConverterSubScreen,
    val title: String,
    val description: String,
    val icon: ImageVector
)

@Composable
fun ConvertersHubScreen(
    strings: AppStrings,
    onOpenTool: (ConverterSubScreen) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPlusPalette.current
    val tools = listOf(
        ConverterToolCardData(
            target = ConverterSubScreen.CURRENCY,
            title = strings.toolCurrencyTitle,
            description = strings.toolCurrencyDesc,
            icon = Icons.Outlined.CurrencyExchange
        ),
        ConverterToolCardData(
            target = ConverterSubScreen.UNIT,
            title = strings.toolUnitTitle,
            description = strings.toolUnitDesc,
            icon = Icons.Outlined.Straighten
        ),
        ConverterToolCardData(
            target = ConverterSubScreen.PERCENTAGE,
            title = strings.toolPercentageTitle,
            description = strings.toolPercentageDesc,
            icon = Icons.Outlined.Percent
        ),
        ConverterToolCardData(
            target = ConverterSubScreen.DISCOUNT,
            title = strings.toolDiscountTitle,
            description = strings.toolDiscountDesc,
            icon = Icons.Outlined.LocalOffer
        ),
        ConverterToolCardData(
            target = ConverterSubScreen.LOAN,
            title = strings.toolLoanTitle,
            description = strings.toolLoanDesc,
            icon = Icons.Outlined.AccountBalance
        ),
        ConverterToolCardData(
            target = ConverterSubScreen.VAT,
            title = strings.toolVatTitle,
            description = strings.toolVatDesc,
            icon = Icons.AutoMirrored.Outlined.ReceiptLong
        )
    )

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
            title = strings.convertersTitle,
            onBack = onBack
        )

        Text(
            text = strings.convertersSubtitle,
            color = palette.textSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tools) { tool ->
                val shape = RoundedCornerShape(20.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, shape, ambientColor = palette.shadowColor, spotColor = palette.shadowColor)
                        .clip(shape)
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.displayBorder, shape)
                        .clickable { onOpenTool(tool.target) }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.operatorBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tool.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tool.title,
                            color = palette.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tool.description,
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
    }
}
