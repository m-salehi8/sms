package ir.salehi.payam.ui.screens.inbox

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.ui.PayamYarUiState
import ir.salehi.payam.ui.components.EmptyCategoryCard
import ir.salehi.payam.ui.components.HairlineCard
import ir.salehi.payam.ui.components.SectionLabelHeader
import ir.salehi.payam.ui.components.categoryAccentColor
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters

@Composable
internal fun InboxSearchOverlay(
    uiState: PayamYarUiState,
    onOpenDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    val isRtl = display.isRtl
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "search_count") {
            SectionLabelHeader(
                title = if (isRtl) {
                    "${PersianFormatters.formatIntFa(uiState.allMessages.size, display.usePersianDigits)} نتیجه یافت شد"
                } else {
                    "${PersianFormatters.formatIntFa(uiState.allMessages.size, display.usePersianDigits)} results found"
                }
            )
        }
        if (uiState.allMessages.isEmpty()) {
            item(key = "search_empty") {
                EmptyCategoryCard(
                    icon = Icons.Rounded.Search,
                    accent = PayamYarTokens.Colors.AccentBlue,
                    title = if (isRtl) "پیامی یافت نشد" else "No messages found",
                    subtitle = if (isRtl) {
                        "کلمه کلیدی، کد یا نام فرستنده دیگری را امتحان کنید."
                    } else {
                        "Try searching with a different keyword, code, or sender."
                    }
                )
            }
        } else {
            item(key = "search_results_card") {
                HairlineCard {
                    uiState.allMessages.forEachIndexed { idx, sms ->
                        SearchMatchRow(sms = sms, onClick = { onOpenDetail(sms.id) })
                        if (idx < uiState.allMessages.lastIndex) {
                            HorizontalDivider(
                                color = PayamYarTokens.Colors.HairlineDivider,
                                thickness = 0.7.dp,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchMatchRow(
    sms: ClassifiedSmsEntity,
    onClick: () -> Unit
) {
    val display = LocalDisplaySettings.current
    val cat = sms.categoryEnum
    val accent = categoryAccentColor(cat)
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.985f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(cat.shortLabelFa, style = MaterialTheme.typography.labelSmall, color = accent)
                    }
                    Text(
                        text = sms.senderName.ifBlank { sms.senderAddress },
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = PersianFormatters.formatRowTime(
                        timestamp = sms.timestamp,
                        isRtl = display.isRtl,
                        useJalali = display.useJalaliCalendar,
                        usePersianDigits = display.usePersianDigits
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Text(
                text = sms.body,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
