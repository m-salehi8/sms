package ir.salehi.payam.ui.screens.conversation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import ir.salehi.payam.ui.components.MotionTokens
import ir.salehi.payam.ui.components.pressScale
import ir.salehi.payam.ui.screens.inbox.smsPartSummaryEn
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextMuted
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary
import ir.salehi.payam.ui.util.PersianFormatters
import androidx.compose.material3.MaterialTheme

/**
 * Showcase bottom composer pill:
 * - Attach / quick-snippet icon
 * - Rounded dark input pill with 1px white@8% hairline border
 * - Send button that smoothly morphs from mic/plus icon into vivid electric blue send arrow when text is entered
 */
@Composable
fun MessageComposerBar(
    text: String,
    onTextChange: (String) -> Unit,
    isSending: Boolean,
    canSend: Boolean,
    onSendClick: () -> Unit,
    inputTestTag: String,
    sendTestTag: String,
    modifier: Modifier = Modifier,
    onAttachClick: (() -> Unit)? = null
) {
    val display = LocalDisplaySettings.current
    val smsPartHint = smsPartSummaryEn(text)
    val hasText = text.isNotBlank()

    val sendBg by animateColorAsState(
        targetValue = if (canSend) {
            PayamYarTokens.Colors.AccentBlue
        } else {
            PayamYarTokens.Colors.SurfaceElevated
        },
        animationSpec = MotionTokens.standardSpring(display.reduceMotion),
        label = "sendBtnBg"
    )
    val sendInteraction = remember { MutableInteractionSource() }

    Surface(
        color = PayamYarTokens.Colors.SurfaceCard.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, PayamYarTokens.Colors.HairlineDivider),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (smsPartHint != null) {
                Text(
                    text = PersianFormatters.formatDigits(smsPartHint, display.usePersianDigits),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onAttachClick != null) {
                    val attachInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onAttachClick,
                        interactionSource = attachInteraction,
                        shape = CircleShape,
                        color = PayamYarTokens.Colors.SurfaceElevated,
                        border = BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .pressScale(attachInteraction)
                            .testTag("chat_attach_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AttachFile,
                                contentDescription = if (display.isRtl) "پاسخ سریع" else "Quick replies",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                TextField(
                    value = text,
                    onValueChange = onTextChange,
                    placeholder = {
                        Text(
                            text = if (display.isRtl) "پیامی بنویسید..." else "Message...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    },
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = PayamYarTokens.Colors.SurfaceElevated,
                        unfocusedContainerColor = PayamYarTokens.Colors.SurfaceElevated,
                        disabledContainerColor = PayamYarTokens.Colors.SurfaceElevated,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = PayamYarTokens.Colors.AccentBlueBright
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            width = 1.dp,
                            color = if (hasText) {
                                PayamYarTokens.Colors.AccentBlue.copy(alpha = 0.42f)
                            } else {
                                PayamYarTokens.Colors.HairlineBorder
                            },
                            shape = RoundedCornerShape(24.dp)
                        )
                        .testTag(inputTestTag)
                )

                // Morphing Send / Mic-Plus Action Button
                Surface(
                    onClick = {
                        if (canSend) {
                            onSendClick()
                        } else {
                            onAttachClick?.invoke()
                        }
                    },
                    interactionSource = sendInteraction,
                    shape = CircleShape,
                    color = sendBg,
                    border = if (canSend) null else BorderStroke(1.dp, PayamYarTokens.Colors.HairlineBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .pressScale(sendInteraction)
                        .testTag(sendTestTag)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isSending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            AnimatedContent(
                                targetState = hasText,
                                transitionSpec = {
                                    (scaleIn(
                                        initialScale = 0.65f,
                                        animationSpec = MotionTokens.standardSpring(display.reduceMotion)
                                    ) + fadeIn(MotionTokens.microTween(display.reduceMotion)))
                                        .togetherWith(
                                            scaleOut(
                                                targetScale = 0.65f,
                                                animationSpec = MotionTokens.microTween(display.reduceMotion)
                                            ) + fadeOut(MotionTokens.microTween(display.reduceMotion))
                                        )
                                },
                                label = "composerSendMorph"
                            ) { readyToSend ->
                                if (readyToSend) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = if (display.isRtl) "ارسال پیام" else "Send SMS",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (onAttachClick != null) Icons.Rounded.Mic else Icons.Rounded.Add,
                                        contentDescription = if (display.isRtl) "گزینه‌ها" else "More",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatComposerBar(
    text: String,
    onTextChange: (String) -> Unit,
    isSending: Boolean,
    canSend: Boolean,
    onSendClick: () -> Unit,
    inputTestTag: String,
    sendTestTag: String,
    modifier: Modifier = Modifier,
    onAttachClick: (() -> Unit)? = null
) = MessageComposerBar(
    text = text,
    onTextChange = onTextChange,
    isSending = isSending,
    canSend = canSend,
    onSendClick = onSendClick,
    inputTestTag = inputTestTag,
    sendTestTag = sendTestTag,
    modifier = modifier,
    onAttachClick = onAttachClick
)
