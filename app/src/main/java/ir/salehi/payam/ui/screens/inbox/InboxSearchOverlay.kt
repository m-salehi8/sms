package ir.salehi.payam.ui.screens.inbox

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.sms.SmsAddressUtils
import ir.salehi.payam.ui.PayamYarUiState
import ir.salehi.payam.ui.components.EmptyCategoryCard
import ir.salehi.payam.ui.components.HairlineCard
import ir.salehi.payam.ui.components.HighlightedSearchText
import ir.salehi.payam.ui.components.MotionTokens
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
    isRtl: Boolean,
    onOpenDetail: (Long) -> Unit,
    onSelectSearchCategory: (SmsCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "search_category_chips") {
            LazyRow(
                contentPadding = PaddingValues(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "search_cat_all") {
                    SearchCategoryChip(
                        label = if (isRtl) "همه" else "All",
                        selected = uiState.searchCategoryFilter == null,
                        accent = PayamYarTokens.Colors.AccentBlue,
                        onClick = { onSelectSearchCategory(null) }
                    )
                }
                items(
                    listOf(
                        SmsCategory.PERSONAL to (if (isRtl) "شخصی" else "Personal"),
                        SmsCategory.BANKING to (if (isRtl) "بانک" else "Bank"),
                        SmsCategory.OTP to (if (isRtl) "OTP" else "OTP"),
                        SmsCategory.DISCOUNT to (if (isRtl) "تخفیف" else "Promo"),
                        SmsCategory.ORDER to (if (isRtl) "سفارش" else "Order"),
                        SmsCategory.SPAM to (if (isRtl) "اسپم" else "Spam")
                    ),
                    key = { (cat, _) -> "search_cat_${cat.name}" }
                ) { (cat, label) ->
                    SearchCategoryChip(
                        label = label,
                        selected = uiState.searchCategoryFilter == cat,
                        accent = categoryAccentColor(cat),
                        onClick = { onSelectSearchCategory(cat) }
                    )
                }
            }
        }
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
            items(
                items = uiState.allMessages,
                key = { sms -> "search_msg_${sms.id}" }
            ) { sms ->
                HairlineCard {
                    SearchMatchRow(
                        sms = sms,
                        highlightQuery = uiState.debouncedSearchQuery,
                        onClick = { onOpenDetail(sms.id) }
                    )
                }
            }
        }
    }
}

@Composable
internal fun SearchCategoryChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val display = LocalDisplaySettings.current
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.20f) else PayamYarTokens.Colors.SurfaceCard,
        animationSpec = MotionTokens.microTween(display.reduceMotion),
        label = "searchChipBg"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
        color = bgColor,
        border = BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.55f) else PayamYarTokens.Colors.HairlineBorder),
        modifier = Modifier
            .heightIn(min = 44.dp)
            .pressScale(interactionSource)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) TextPrimary else TextSecondary
        )
    }
}

@Composable
internal fun SearchMatchRow(
    sms: ClassifiedSmsEntity,
    highlightQuery: String,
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
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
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
                    val searchSender = sms.senderName.ifBlank { sms.senderAddress }
                    if (SmsAddressUtils.looksLikePhoneNumber(searchSender)) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = PersianFormatters.formatDigits(searchSender, display.usePersianDigits),
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = searchSender,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
            HighlightedSearchText(
                text = sms.body,
                query = highlightQuery,
                maxLines = 2
            )
        }
    }
}
