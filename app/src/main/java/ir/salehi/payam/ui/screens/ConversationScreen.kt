package ir.salehi.payam.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.sms.SimLine
import ir.salehi.payam.ui.ConversationThread
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.TypingWaveIndicator
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.screens.conversation.ChatMessageBubble
import ir.salehi.payam.ui.screens.conversation.ConversationTopBar
import ir.salehi.payam.ui.screens.conversation.DateSeparatorPill
import ir.salehi.payam.ui.screens.conversation.DeliveryStatus
import ir.salehi.payam.ui.screens.conversation.FailedOutgoingBubble
import ir.salehi.payam.ui.screens.inbox.senderAvatarColor
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.MidnightGradientBackdrop
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.util.PersianFormatters


private const val GROUP_WINDOW_MS = 5L * 60L * 1000L

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun FullScreenConversationView(
    thread: ConversationThread,
    draftText: String,
    isSending: Boolean,
    onDraftChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onBack: () -> Unit,
    onOpenMessageDetail: (Long) -> Unit,
    onMoveSenderToCategory: (SmsCategory) -> Unit,
    onCopiedFeedback: (String) -> Unit,
    modifier: Modifier = Modifier,
    isPinned: Boolean = false,
    isMuted: Boolean = false,
    failedDraftBody: String? = null,
    onRetrySend: ((String) -> Unit)? = null,
    onTogglePin: (() -> Unit)? = null,
    onToggleMute: (() -> Unit)? = null,
    availableSimLines: List<SimLine> = emptyList(),
    selectedSubscriptionId: Int? = null,
    onSelectSim: ((Int?) -> Unit)? = null,
    onMarkUnread: (() -> Unit)? = null,
    onAddToContacts: (() -> Unit)? = null,
    showAddToContacts: Boolean = false,
    onScheduleClick: (() -> Unit)? = null,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    BackHandler(onBack = onBack)
    val display = LocalDisplaySettings.current
    val isRtl = display.isRtl
    var showQuickAttach by remember { mutableStateOf(false) }

    val avatarAccent = senderAvatarColor(thread.senderAddress)
    val initial = thread.senderName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val listState = rememberLazyListState()

    LaunchedEffect(thread.senderAddress, thread.messages.size, isSending, failedDraftBody) {
        val extraItems = (if (isSending) 1 else 0) +
            (if (!failedDraftBody.isNullOrBlank() && onRetrySend != null && !isSending) 1 else 0)
        if (thread.messages.isNotEmpty() || extraItems > 0) {
            val targetIdx = (thread.messages.size - 1 + extraItems).coerceAtLeast(0)
            if (display.reduceMotion) {
                listState.scrollToItem(targetIdx)
            } else {
                listState.animateScrollToItem(targetIdx)
            }
        }
    }

    val avatarSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "avatar_${thread.senderAddress}"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else {
        Modifier
    }

    val titleSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "title_${thread.senderAddress}"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else {
        Modifier
    }

    MidnightGradientBackdrop(
        ambientAccent = avatarAccent,
        showTopGlow = false,
        chatWallpaper = true,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            ConversationTopBar(
                thread = thread,
                isPinned = isPinned,
                isMuted = isMuted,
                avatarAccent = avatarAccent,
                initial = initial,
                avatarSharedModifier = avatarSharedModifier,
                titleSharedModifier = titleSharedModifier,
                onBack = onBack,
                onMoveSenderToCategory = onMoveSenderToCategory,
                onTogglePin = onTogglePin,
                onToggleMute = onToggleMute,
                onMarkUnread = onMarkUnread,
                showAddToContacts = showAddToContacts,
                onAddToContacts = onAddToContacts
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
            ) {
                itemsIndexed(thread.messages, key = { _, msg -> "chat_msg_${msg.id}" }) { index, msg ->
                    val prev = thread.messages.getOrNull(index - 1)
                    val next = thread.messages.getOrNull(index + 1)

                    val showDatePill = prev == null || !PersianFormatters.isSameDay(prev.timestamp, msg.timestamp)
                    val isGroupedWithPrev = !showDatePill &&
                        prev != null &&
                        prev.isOutgoing == msg.isOutgoing &&
                        (msg.timestamp - prev.timestamp) in 0L..GROUP_WINDOW_MS
                    val isLastInGroup = next == null ||
                        !PersianFormatters.isSameDay(msg.timestamp, next.timestamp) ||
                        next.isOutgoing != msg.isOutgoing ||
                        (next.timestamp - msg.timestamp) !in 0L..GROUP_WINDOW_MS

                    if (showDatePill) {
                        DateSeparatorPill(
                            timestamp = msg.timestamp,
                            modifier = Modifier.padding(top = if (index == 0) 2.dp else 14.dp, bottom = 10.dp)
                        )
                    } else if (!isGroupedWithPrev) {
                        Spacer(modifier = Modifier.height(10.dp))
                    } else {
                        Spacer(modifier = Modifier.height(3.dp))
                    }

                    ChatMessageBubble(
                        msg = msg,
                        isLastInGroup = isLastInGroup,
                        showTimestamp = isLastInGroup,
                        deliveryStatus = DeliveryStatus.SENT,
                        animateEntrance = index >= (thread.messages.size - 2).coerceAtLeast(0),
                        onClick = { onOpenMessageDetail(msg.id) },
                        onCopiedFeedback = onCopiedFeedback
                    )
                }

                if (isSending) {
                    item(key = "chat_sending_indicator") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TypingWaveIndicator(
                                dotColor = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(PayamYarTokens.Radii.Pill))
                                    .background(PayamYarTokens.Colors.SentBubble.copy(alpha = 0.85f))
                            )
                        }
                    }
                }

                if (!failedDraftBody.isNullOrBlank() && onRetrySend != null && !isSending) {
                    item(key = "chat_failed_bubble") {
                        Spacer(modifier = Modifier.height(10.dp))
                        FailedOutgoingBubble(
                            body = failedDraftBody,
                            onRetry = { onRetrySend(failedDraftBody) }
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showQuickAttach,
                enter = fadeIn(MotionTokens.microTween(display.reduceMotion)),
                exit = fadeOut(MotionTokens.microTween(display.reduceMotion))
            ) {
                val quickReplies = if (isRtl) {
                    listOf("باشه، ممنون!", "الان تماس می‌گیرم", "رسیدم")
                } else {
                    listOf("Sounds good!", "I'll call you shortly", "On my way")
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickReplies.forEach { reply ->
                        val chipInt = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                onDraftChange(if (draftText.isBlank()) reply else "$draftText $reply")
                                showQuickAttach = false
                            },
                            interactionSource = chipInt,
                            shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
                            color = PayamYarTokens.Colors.SurfaceElevated,
                            border = BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .pressScale(chipInt)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = reply,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            ir.salehi.payam.ui.screens.conversation.MessageComposerBar(
                text = draftText,
                onTextChange = onDraftChange,
                isSending = isSending,
                canSend = draftText.isNotBlank() && !isSending,
                onSendClick = onSendClick,
                onAttachClick = { showQuickAttach = !showQuickAttach },
                availableSimLines = availableSimLines,
                selectedSubscriptionId = selectedSubscriptionId,
                onSelectSim = onSelectSim,
                onScheduleClick = onScheduleClick,
                inputTestTag = "chat_message_input",
                sendTestTag = "chat_send_button"
            )
        }
    }
}