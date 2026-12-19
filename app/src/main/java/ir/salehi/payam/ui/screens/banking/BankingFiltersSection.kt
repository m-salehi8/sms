package ir.salehi.payam.ui.screens.banking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.banking.BankingTxFilter
import ir.salehi.payam.data.banking.JalaliYearMonth
import ir.salehi.payam.ui.theme.BankDepositEmerald
import ir.salehi.payam.ui.theme.BankWithdrawalRose
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary

@Composable
fun BankingMonthSelector(
    month: JalaliYearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious) {
            Icon(
                imageVector = if (display.isRtl) Icons.AutoMirrored.Rounded.KeyboardArrowRight
                else Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Previous month",
                tint = TextSecondary
            )
        }
        Text(
            text = month.label(display.isRtl),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary
        )
        IconButton(onClick = onNext) {
            Icon(
                imageVector = if (display.isRtl) Icons.AutoMirrored.Rounded.KeyboardArrowLeft
                else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Next month",
                tint = TextSecondary
            )
        }
    }
}

@Composable
fun BankingTxTypeChips(
    selected: BankingTxFilter,
    onSelect: (BankingTxFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(BankingTxFilter.entries) { filter ->
            val accent = when (filter) {
                BankingTxFilter.ALL -> PayamYarTokens.Colors.AccentBlue
                BankingTxFilter.INCOME -> BankDepositEmerald
                BankingTxFilter.EXPENSE -> BankWithdrawalRose
            }
            FilterChip(
                selected = selected == filter,
                onClick = { onSelect(filter) },
                label = { Text(filter.labelFa(display.isRtl)) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = PayamYarTokens.Colors.SurfaceCard,
                    selectedContainerColor = accent.copy(alpha = 0.18f),
                    labelColor = TextSecondary,
                    selectedLabelColor = TextPrimary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected == filter,
                    borderColor = PayamYarTokens.Colors.HairlineBorder,
                    selectedBorderColor = accent.copy(alpha = 0.5f)
                ),
                modifier = Modifier.heightIn(min = 44.dp)
            )
        }
    }
}