package ir.salehi.payam.ui.screens.banking

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.banking.BankAccountSnapshot
import ir.salehi.payam.ui.components.LtrMonoCodeText
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters

@Composable
fun BankingAccountCardsRow(
    accounts: List<BankAccountSnapshot>,
    modifier: Modifier = Modifier
) {
    if (accounts.isEmpty()) return
    val display = LocalDisplaySettings.current
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(accounts, key = { "${it.bankName}_${it.cardLast4.orEmpty()}" }) { account ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PayamYarTokens.Colors.SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorder),
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = account.bankName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!account.cardLast4.isNullOrBlank()) {
                        androidx.compose.foundation.layout.Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CreditCard,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            LtrMonoCodeText(
                                code = "••${account.cardLast4}",
                                color = TextSecondary,
                                fontSizeSp = 12,
                                letterSpacingSp = 0.4f
                            )
                        }
                    }
                    Text(
                        text = account.balanceText?.let {
                            if (display.isRtl) "موجودی: ${PersianFormatters.formatDigits(it, display.usePersianDigits)}"
                            else "Bal: ${PersianFormatters.formatDigits(it, display.usePersianDigits)}"
                        } ?: (if (display.isRtl) "موجودی نامشخص" else "Balance unknown"),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}