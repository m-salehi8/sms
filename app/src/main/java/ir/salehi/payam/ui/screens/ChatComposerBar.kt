package ir.salehi.payam.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.salehi.payam.sms.SimLine
import ir.salehi.payam.ui.screens.conversation.MessageComposerBar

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
    onAttachClick: (() -> Unit)? = null,
    availableSimLines: List<SimLine> = emptyList(),
    selectedSubscriptionId: Int? = null,
    onSelectSim: ((Int?) -> Unit)? = null,
    onScheduleClick: (() -> Unit)? = null
) {
    MessageComposerBar(
        text = text,
        onTextChange = onTextChange,
        isSending = isSending,
        canSend = canSend,
        onSendClick = onSendClick,
        inputTestTag = inputTestTag,
        sendTestTag = sendTestTag,
        modifier = modifier,
        onAttachClick = onAttachClick,
        availableSimLines = availableSimLines,
        selectedSubscriptionId = selectedSubscriptionId,
        onSelectSim = onSelectSim,
        onScheduleClick = onScheduleClick
    )
}