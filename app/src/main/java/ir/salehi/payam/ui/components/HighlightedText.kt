package ir.salehi.payam.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import ir.salehi.payam.data.search.SmsSearchHelper
import ir.salehi.payam.ui.theme.PayamYarTokens
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary

@Composable
fun HighlightedSearchText(
    text: String,
    query: String,
    modifier: Modifier = Modifier,
    baseColor: Color = TextSecondary,
    highlightColor: Color = PayamYarTokens.Colors.AccentBlueBright,
    maxLines: Int = Int.MAX_VALUE,
    fontWeight: FontWeight = FontWeight.Normal
) {
    val ranges = remember(text, query) { SmsSearchHelper.highlightRanges(text, query) }
    if (ranges.isEmpty() || query.isBlank()) {
        Text(
            text = text,
            modifier = modifier,
            style = MaterialTheme.typography.bodySmall,
            color = baseColor,
            fontWeight = fontWeight,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
        return
    }

    val annotated = remember(text, ranges, highlightColor, baseColor) {
        buildAnnotatedString {
            append(text)
            ranges.forEach { (start, end) ->
                addStyle(
                    SpanStyle(
                        color = highlightColor,
                        fontWeight = FontWeight.SemiBold,
                        background = highlightColor.copy(alpha = 0.18f)
                    ),
                    start,
                    end
                )
            }
        }
    }

    Text(
        text = annotated,
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = fontWeight),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}