package ir.salehi.payam.ui.screens.conversation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.ui.ConversationThread
import ir.salehi.payam.ui.theme.BankDepositEmerald
import ir.salehi.payam.ui.theme.DiscountAmber
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun ConversationTopBar(
    thread: ConversationThread,
    isPinned: Boolean,
    isMuted: Boolean,
    avatarAccent: androidx.compose.ui.graphics.Color,
    initial: String,
    avatarSharedModifier: Modifier,
    titleSharedModifier: Modifier,
    onBack: () -> Unit,
    onMoveSenderToCategory: (SmsCategory) -> Unit,
    onTogglePin: (() -> Unit)?,
    onToggleMute: (() -> Unit)?,
    onMarkUnread: (() -> Unit)?,
    showAddToContacts: Boolean,
    onAddToContacts: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    val isRtl = display.isRtl
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        color = PayamYarTokens.Colors.SurfaceCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isRtl) "بازگشت" else "Back",
                        tint = TextPrimary
                    )
                }

                Box(
                    modifier = avatarSharedModifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(avatarAccent.copy(alpha = 0.18f))
                        .border(1.dp, avatarAccent.copy(alpha = 0.42f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = avatarAccent
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (
                                thread.senderName.any { it.isDigit() }
                            ) {
                                LayoutDirection.Ltr
                            } else {
                                LocalLayoutDirection.current
                            }
                        ) {
                            Text(
                                text = thread.senderName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = titleSharedModifier.weight(1f, fill = false)
                            )
                        }
                        if (isPinned) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pinned",
                                tint = PayamYarTokens.Colors.AccentBlueBright,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        if (isMuted) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsOff,
                                contentDescription = "Muted",
                                tint = TextMuted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    if (thread.senderAddress != thread.senderName) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = PersianFormatters.formatDigits(
                                    thread.senderAddress,
                                    display.usePersianDigits
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.testTag("chat_more_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Conversation options",
                            tint = TextSecondary
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        containerColor = PayamYarTokens.Colors.SurfaceElevated
                    ) {
                        if (onTogglePin != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (isPinned) "Unpin conversation" else "Pin conversation",
                                        color = TextPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.PushPin,
                                        contentDescription = null,
                                        tint = PayamYarTokens.Colors.AccentBlueBright
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onTogglePin()
                                }
                            )
                        }
                        if (onToggleMute != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (isMuted) "Unmute notifications" else "Mute notifications",
                                        color = TextPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.NotificationsOff,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onToggleMute()
                                }
                            )
                        }
                        if (onMarkUnread != null) {
                            DropdownMenuItem(
                                text = { Text("Mark as unread", color = TextPrimary) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.MarkChatRead,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onMarkUnread()
                                }
                            )
                        }
                        if (showAddToContacts && onAddToContacts != null) {
                            DropdownMenuItem(
                                text = { Text("Add to Contacts", color = TextPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = TextSecondary)
                                },
                                onClick = {
                                    showMenu = false
                                    onAddToContacts()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Move sender to Spam", color = TextPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Block, contentDescription = null, tint = TextSecondary)
                            },
                            onClick = {
                                showMenu = false
                                onMoveSenderToCategory(SmsCategory.SPAM)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Move sender to Coupons", color = DiscountAmber) },
                            onClick = {
                                showMenu = false
                                onMoveSenderToCategory(SmsCategory.DISCOUNT)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Move sender to Banking", color = BankDepositEmerald) },
                            onClick = {
                                showMenu = false
                                onMoveSenderToCategory(SmsCategory.BANKING)
                            }
                        )
                    }
                }
            }
            HorizontalDivider(color = PayamYarTokens.Colors.HairlineDivider, thickness = 0.8.dp)
        }
    }
}

