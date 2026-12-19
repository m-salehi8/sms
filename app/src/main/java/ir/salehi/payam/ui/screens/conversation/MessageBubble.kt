package ir.salehi.payam.ui.screens.conversation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.ui.ConversationThread
import ir.salehi.payam.ui.components.LtrMonoCodeText
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.TypingWaveIndicator
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.theme.BankDepositEmerald
import ir.salehi.payam.ui.theme.BankWithdrawalRose
import ir.salehi.payam.ui.theme.DiscountAmber
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.MidnightGradientBackdrop
import ir.salehi.payam.ui.theme.OtpCyan
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.SelectionGreen
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.DetectedMessageEntity
import ir.salehi.payam.ui.util.MessageEntityType
import ir.salehi.payam.sms.SimLine
import ir.salehi.payam.sms.SmsAddressUtils
import ir.salehi.payam.ui.util.PersianFormatters
import android.telephony.SubscriptionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class DeliveryStatus {
    SENDING,
    SENT,
    FAILED
}

@Composable
internal fun DateSeparatorPill(
    timestamp: Long,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    val label = remember(timestamp, display) {
        PersianFormatters.formatDateSeparator(
            timestamp = timestamp,
            isRtl = display.isRtl,
            useJalali = display.useJalaliCalendar,
            usePersianDigits = display.usePersianDigits
        )
    }
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
            color = Color(0x66212121)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChatMessageBubble(
    msg: ClassifiedSmsEntity,
    isLastInGroup: Boolean,
    showTimestamp: Boolean,
    deliveryStatus: DeliveryStatus,
    animateEntrance: Boolean,
    onClick: () -> Unit,
    onCopiedFeedback: (String) -> Unit
) {
    val display = LocalDisplaySettings.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isOutgoing = msg.isOutgoing

    // Spring-in animation from bottom (scale 0.9 -> 1, fade in) for newly arrived/sent bubbles
    val animScale = remember { Animatable(1f) }
    val animAlpha = remember { Animatable(1f) }
    val animOffsetY = remember { Animatable(0f) }

    val detectedEntities by produceState(
        initialValue = emptyList<DetectedMessageEntity>(),
        msg.id,
        msg.body,
        display.isRtl,
        display.usePersianDigits,
        isOutgoing
    ) {
        value = if (isOutgoing) {
            emptyList()
        } else {
            withContext(Dispatchers.Default) {
                PersianFormatters.extractMessageEntities(
                    sms = msg,
                    isRtl = display.isRtl,
                    usePersianDigits = display.usePersianDigits
                )
            }
        }
    }

    // Tail (6dp corner) ONLY on the last bubble of a consecutive group!
    // Uses start/end corners so Compose automatically mirrors tails in RTL mode.
    val bubbleShape = RoundedCornerShape(
        topStart = PayamYarTokens.Radii.Bubble,
        topEnd = PayamYarTokens.Radii.Bubble,
        bottomStart = if (!isOutgoing && isLastInGroup) PayamYarTokens.Radii.BubbleTail else PayamYarTokens.Radii.Bubble,
        bottomEnd = if (isOutgoing && isLastInGroup) PayamYarTokens.Radii.BubbleTail else PayamYarTokens.Radii.Bubble
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = animScale.value
                scaleY = animScale.value
                alpha = animAlpha.value
                translationY = animOffsetY.value
            },
        contentAlignment = if (isOutgoing) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Surface(
                shape = bubbleShape,
                color = if (isOutgoing) {
                    PayamYarTokens.Colors.SentBubble
                } else {
                    PayamYarTokens.Colors.ReceivedBubble
                },
                border = null,
                modifier = Modifier
                    .pressScale(interactionSource, pressedScale = 0.98f)
                    .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = msg.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isOutgoing) {
                            PayamYarTokens.Colors.SentBubbleText
                        } else {
                            PayamYarTokens.Colors.ReceivedBubbleText
                        }
                    )

                    if (showTimestamp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = PersianFormatters.formatClockTime(
                                        msg.timestamp,
                                        display.usePersianDigits
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isOutgoing) {
                                        Color.White.copy(alpha = 0.78f)
                                    } else {
                                        TextMuted
                                    }
                                )
                            }
                            if (isOutgoing) {
                                DeliveryStatusIcon(
                                    status = deliveryStatus,
                                    tint = Color.White.copy(alpha = 0.90f)
                                )
                            }
                        }
                    }
                }
            }

            // Tappable highlighted entity chips (OTP one-tap copy, links, phones, amounts)
            if (detectedEntities.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    detectedEntities.forEach { entity ->
                        SmartEntityChip(
                            entity = entity,
                            onTap = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                when (entity.type) {
                                    MessageEntityType.OTP -> {
                                        PersianFormatters.copyToClipboard(context, "OTP", entity.value)
                                        onCopiedFeedback(
                                            if (display.isRtl) "کپی شد: ${entity.value}" else "Copied ${entity.value}"
                                        )
                                    }
                                    MessageEntityType.AMOUNT -> {
                                        PersianFormatters.copyToClipboard(context, "Amount", entity.value)
                                        onCopiedFeedback(
                                            if (display.isRtl) "مبلغ کپی شد" else "Copied ${entity.displayText}"
                                        )
                                    }
                                    MessageEntityType.LINK -> {
                                        PersianFormatters.openUrl(context, entity.value)
                                    }
                                    MessageEntityType.PHONE -> {
                                        PersianFormatters.openDialer(context, entity.value)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SmartEntityChip(
    entity: DetectedMessageEntity,
    onTap: () -> Unit
) {
    val display = LocalDisplaySettings.current
    var justCopied by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1500L)
            justCopied = false
        }
    }

    val (accent, icon) = when (entity.type) {
        MessageEntityType.OTP -> OtpCyan to Icons.Rounded.ContentCopy
        MessageEntityType.LINK -> PayamYarTokens.Colors.AccentBlueBright to Icons.Rounded.Link
        MessageEntityType.PHONE -> SelectionGreen to Icons.Rounded.Call
        MessageEntityType.AMOUNT -> DiscountAmber to Icons.Rounded.Payments
    }

    val activeAccent by animateColorAsState(
        targetValue = if (justCopied) SelectionGreen else accent,
        animationSpec = MotionTokens.microTween(display.reduceMotion),
        label = "entityChipAccent"
    )

    Surface(
        onClick = {
            if (entity.type == MessageEntityType.OTP || entity.type == MessageEntityType.AMOUNT) {
                justCopied = true
            }
            onTap()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(12.dp),
        color = activeAccent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.36f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .pressScale(interactionSource)
            .testTag("entity_chip_${entity.type.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (justCopied) Icons.Rounded.Check else icon,
                contentDescription = entity.label,
                tint = activeAccent,
                modifier = Modifier.size(15.dp)
            )
            if (entity.type == MessageEntityType.OTP) {
                LtrMonoCodeText(
                    code = if (justCopied) {
                        if (display.isRtl) "کپی شد" else "Copied"
                    } else {
                        entity.displayText
                    },
                    color = TextPrimary,
                    fontSizeSp = 13,
                    letterSpacingSp = 1.2f
                )
            } else {
                val isolateNumeric = entity.type == MessageEntityType.PHONE ||
                    entity.type == MessageEntityType.AMOUNT
                if (isolateNumeric) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = if (justCopied) {
                                if (display.isRtl) "کپی شد" else "Copied"
                            } else {
                                entity.displayText
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = if (justCopied) {
                            if (display.isRtl) "کپی شد" else "Copied"
                        } else {
                            entity.displayText
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun DeliveryStatusIcon(
    status: DeliveryStatus,
    tint: Color
) {
    when (status) {
        DeliveryStatus.SENDING -> Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = "Sending",
            tint = tint.copy(alpha = 0.7f),
            modifier = Modifier.size(13.dp)
        )
        DeliveryStatus.SENT -> Icon(
            imageVector = Icons.Rounded.DoneAll,
            contentDescription = "Sent",
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        DeliveryStatus.FAILED -> Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = "Failed",
            tint = BankWithdrawalRose,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
internal fun FailedOutgoingBubble(
    body: String,
    onRetry: () -> Unit
) {
    val display = LocalDisplaySettings.current
    val retryInteraction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = PayamYarTokens.Radii.Bubble,
                topEnd = PayamYarTokens.Radii.Bubble,
                bottomStart = PayamYarTokens.Radii.Bubble,
                bottomEnd = PayamYarTokens.Radii.BubbleTail
            ),
            color = BankWithdrawalRose.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, BankWithdrawalRose.copy(alpha = 0.48f)),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DeliveryStatusIcon(status = DeliveryStatus.FAILED, tint = BankWithdrawalRose)
                    Text(
                        text = if (display.isRtl) "ارسال ناموفق" else "Failed to send",
                        style = MaterialTheme.typography.labelSmall,
                        color = BankWithdrawalRose
                    )
                }
            }
        }
        Surface(
            onClick = onRetry,
            interactionSource = retryInteraction,
            shape = RoundedCornerShape(PayamYarTokens.Radii.Pill),
            color = BankWithdrawalRose.copy(alpha = 0.20f),
            border = BorderStroke(1.dp, BankWithdrawalRose.copy(alpha = 0.48f)),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .pressScale(retryInteraction)
                .testTag("chat_retry_send_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Retry",
                    tint = BankWithdrawalRose,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (display.isRtl) "تلاش مجدد" else "Retry",
                    style = MaterialTheme.typography.labelMedium,
                    color = BankWithdrawalRose
                )
            }
        }
    }
}
