package ir.salehi.payam.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Telegram iOS night tokens: black chat list, iOS grouped surfaces,
 * Telegram blue accent, and classic incoming/outgoing bubbles.
 */
object PayamYarTokens {

    object Colors {
        val BgTop = Color(0xFF000000)
        val BgMid = Color(0xFF000000)
        val BgBottom = Color(0xFF0E1621)
        val ChatWallpaper = Color(0xFF0E1621)

        val SurfaceCard = Color(0xFF1C1C1E)
        val SurfaceCardAlt = Color(0xFF2C2C2E)
        val SurfaceElevated = Color(0xFF2C2C2E)
        val SurfacePill = Color(0xFF3A3A3C)
        val SurfaceFloatingBar = Color(0xF21C1C1E)
        val SearchField = Color(0xFF1C1C1E)

        val HairlineBorder = Color(0x33FFFFFF)
        val HairlineDivider = Color(0xFF38383A)
        val HairlineBorderStrong = Color(0x4DFFFFFF)

        val AccentBlue = Color(0xFF2AABEE)
        val AccentBlueBright = Color(0xFF64D2FF)
        val AccentBlueSoft = Color(0x332AABEE)

        val AccentPurple = Color(0xFFBF5AF2)
        val AccentViolet = Color(0xFFBF5AF2)
        val AccentTeal = Color(0xFF64D2FF)
        val AccentCyan = Color(0xFF64D2FF)
        val AccentAmber = Color(0xFFFFD60A)
        val AccentGreen = Color(0xFF30D158)
        val AccentEmerald = Color(0xFF30D158)
        val AccentRose = Color(0xFFFF453A)

        val TextPrimary = Color(0xFFFFFFFF)
        val TextSecondary = Color(0xFF8E8E93)
        val TextMuted = Color(0xFF8E8E93)
        val TextSectionHeader = Color(0xFF8E8E93)

        val SentBubble = Color(0xFF2B5278)
        val SentBubbleText = Color(0xFFFFFFFF)
        val ReceivedBubble = Color(0xFF212121)
        val ReceivedBubbleText = Color(0xFFFFFFFF)
        val UnreadBadge = Color(0xFF2AABEE)
        val TabBar = Color(0xF21C1C1E)
    }

    object Radii {
        val Card: Dp = 12.dp
        val CardLarge: Dp = 14.dp
        val Bubble: Dp = 18.dp
        val BubbleTail: Dp = 4.dp
        val Chip: Dp = 16.dp
        val Pill: Dp = 999.dp
        val FloatingBar: Dp = 0.dp
        val Sheet: Dp = 14.dp
        val Search: Dp = 10.dp
    }

    object Spacing {
        val Xxs: Dp = 4.dp
        val Xs: Dp = 8.dp
        val Sm: Dp = 12.dp
        val Md: Dp = 16.dp
        val Lg: Dp = 20.dp
        val Xl: Dp = 24.dp
        val SectionGap: Dp = 16.dp
        val TouchTargetMin: Dp = 44.dp
    }
}

val ObsidianBackground = PayamYarTokens.Colors.BgTop
val ObsidianSurface = PayamYarTokens.Colors.SurfaceCard
val ObsidianSurfaceElevated = PayamYarTokens.Colors.SurfaceElevated
val ObsidianSurfaceHighest = PayamYarTokens.Colors.SurfacePill
val ObsidianBorder = PayamYarTokens.Colors.HairlineBorder
val ObsidianBorderSubtle = PayamYarTokens.Colors.HairlineDivider

val TextPrimary = PayamYarTokens.Colors.TextPrimary
val TextSecondary = PayamYarTokens.Colors.TextSecondary
val TextMuted = PayamYarTokens.Colors.TextMuted

val BrandPrimary = PayamYarTokens.Colors.AccentBlue
val BrandPrimaryContainer = PayamYarTokens.Colors.AccentBlueSoft
val BrandOnPrimary = Color(0xFFFFFFFF)

val DiscountAmber = PayamYarTokens.Colors.AccentAmber
val DiscountAmberContainer = Color(0x24FFD60A)

val BankIndigo = PayamYarTokens.Colors.AccentBlueBright
val BankDepositEmerald = PayamYarTokens.Colors.AccentEmerald
val BankDepositContainer = Color(0x2230D158)
val BankWithdrawalRose = PayamYarTokens.Colors.AccentRose
val BankWithdrawalContainer = Color(0x22FF453A)

val OtpCyan = PayamYarTokens.Colors.AccentTeal
val OtpCyanContainer = Color(0x2264D2FF)

val OrderViolet = PayamYarTokens.Colors.AccentViolet
val OrderVioletContainer = Color(0x22BF5AF2)

val PersonalSky = PayamYarTokens.Colors.AccentBlueBright
val PersonalSkyContainer = Color(0x2264D2FF)

val SpamSlate = Color(0xFF8E8E93)
val SpamSlateContainer = Color(0x228E8E93)

val SelectionGreen = PayamYarTokens.Colors.AccentGreen
