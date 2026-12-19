package ir.salehi.payam

import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.data.model.TransactionType
import ir.salehi.payam.data.parser.LocalPersianSmsParser
import ir.salehi.payam.ui.util.PersianFormatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPersianSmsParserTest {

    private val ts = 1_700_000_000_000L

    @Test
    fun normalizeDigits_convertsPersianAndArabic() {
        assertEquals("1234567890", LocalPersianSmsParser.normalizeDigits("۱۲۳۴۵۶۷۸۹۰"))
        assertEquals("1234567890", LocalPersianSmsParser.normalizeDigits("١٢٣٤٥٦٧٨٩٠"))
    }

    @Test
    fun parsesDiscountPromoCodeAndValue() {
        val parsed = LocalPersianSmsParser.parse(
            id = 1L,
            senderAddress = "SnappFood",
            senderName = "SnappFood",
            body = "مشتری عزیز، ۴۰٪ تخفیف ویژه سفارش بعدی تا امشب! کد تخفیف: FOOD40N",
            timestamp = ts
        )
        assertEquals(SmsCategory.DISCOUNT, parsed.categoryEnum)
        assertEquals("FOOD40N", parsed.promoCode)
        assertEquals("اسنپ‌فود", parsed.brandName)
        assertEquals("40٪ تخفیف", parsed.discountValue)
        assertEquals("تا امشب", parsed.expiryText)
    }

    @Test
    fun parsesBankWithdrawalBluBank() {
        val parsed = LocalPersianSmsParser.parse(
            id = 2L,
            senderAddress = "BluBank",
            senderName = "BluBank",
            body = "بلوبانک\nبرداشت از حساب: 485,000 تومان\nکارت: ****7291\nمانده: 12,450,000 تومان",
            timestamp = ts
        )
        assertEquals(SmsCategory.BANKING, parsed.categoryEnum)
        assertEquals("بلوبانک", parsed.bankName)
        assertEquals(TransactionType.WITHDRAWAL, parsed.transactionTypeEnum)
        assertEquals(485000L, parsed.amount)
        assertEquals("تومان", parsed.currencyLabel)
        assertEquals("7291", parsed.cardLast4)
        assertEquals("12,450,000 تومان", parsed.balanceText)
    }

    @Test
    fun parsesMellatDepositWithBastankar() {
        val parsed = LocalPersianSmsParser.parse(
            id = 20L,
            senderAddress = "BankMellat",
            senderName = "بانک ملت",
            body = "بانک ملت\nواریز بستانکار\n+ 2,500,000 ریال\nکارت **1234\nمانده: 15,000,000 ریال",
            timestamp = ts
        )
        assertEquals(SmsCategory.BANKING, parsed.categoryEnum)
        assertEquals(TransactionType.DEPOSIT, parsed.transactionTypeEnum)
        assertEquals(2500000L, parsed.amount)
        assertEquals("1234", parsed.cardLast4)
    }

    @Test
    fun parsesMelliBedehkarPurchase() {
        val parsed = LocalPersianSmsParser.parse(
            id = 21L,
            senderAddress = "BankMelli",
            senderName = "بانک ملی",
            body = "بانک ملی\nخرید بدهکار از پایانه\nمبلغ: ۳۵۰,۰۰۰ ریال\nمانده: ۸,۲۰۰,۰۰۰ ریال",
            timestamp = ts
        )
        assertEquals(SmsCategory.BANKING, parsed.categoryEnum)
        assertEquals(TransactionType.WITHDRAWAL, parsed.transactionTypeEnum)
        assertEquals(350000L, parsed.amount)
    }

    @Test
    fun parsesSaderatWithPersianDigits() {
        val parsed = LocalPersianSmsParser.parse(
            id = 22L,
            senderAddress = "Saderat",
            senderName = "صادرات",
            body = "بانک صادرات\nبرداشت ۱,۲۰۰,۰۰۰ ریال\nموجودی: ۵,۰۰۰,۰۰۰ ریال",
            timestamp = ts
        )
        assertEquals(SmsCategory.BANKING, parsed.categoryEnum)
        assertEquals(1200000L, parsed.amount)
        assertTrue(parsed.balanceText!!.contains("5,000,000"))
    }

    @Test
    fun parsesTejaratSamamPasargadNames() {
        listOf("بانک تجارت واریز 100,000 ریال", "بانک سامان برداشت 50,000 تومان", "پاسارگاد واریز ۲۰,۰۰۰ تومان").forEachIndexed { i, body ->
            val parsed = LocalPersianSmsParser.parse(i.toLong(), "bank", "bank", body, ts)
            assertEquals(SmsCategory.BANKING, parsed.categoryEnum)
        }
    }

    @Test
    fun parsesOtpWithPersianDigits() {
        val parsed = LocalPersianSmsParser.parse(
            id = 3L,
            senderAddress = "Digikala",
            senderName = "Digikala",
            body = "دیجی‌کالا: کد تایید ورود شما ۶۴۹۲۸۱ می‌باشد.",
            timestamp = ts
        )
        assertEquals(SmsCategory.OTP, parsed.categoryEnum)
        assertEquals("649281", parsed.otpCode)
        assertEquals("دیجی‌کالا", parsed.serviceName)
    }

    @Test
    fun parsesOtpLabeledEnglish() {
        val parsed = LocalPersianSmsParser.parse(
            id = 31L,
            senderAddress = "Service",
            senderName = "Service",
            body = "Your verification code: 847291",
            timestamp = ts
        )
        assertEquals(SmsCategory.OTP, parsed.categoryEnum)
        assertEquals("847291", parsed.otpCode)
    }

    @Test
    fun doesNotTreatJalaliDateAsOtp() {
        val body = "جلسه شما ۱۴۰۳/۰۹/۲۸ ساعت ۱۰ برگزار می‌شود."
        assertNull(LocalPersianSmsParser.extractOtpCode(LocalPersianSmsParser.normalizeDigits(body)))
    }

    @Test
    fun doesNotTreatAmountAsOtp() {
        val body = "کد تایید پرداخت مبلغ 1,250,000 ریال — کد: 4587"
        val normalized = LocalPersianSmsParser.normalizeDigits(body)
        assertEquals("4587", LocalPersianSmsParser.extractOtpCode(normalized))
        assertFalse(LocalPersianSmsParser.isLikelyOtpToken(normalized, "1250000"))
    }

    @Test
    fun parsesOrderTrackingTipax() {
        val parsed = LocalPersianSmsParser.parse(
            id = 4L,
            senderAddress = "Tipax",
            senderName = "Tipax",
            body = "مرسوله شما تحویل مامور پخش تیپاکس شد. کد تحویل: TPX-84920",
            timestamp = ts
        )
        assertEquals(SmsCategory.ORDER, parsed.categoryEnum)
        assertEquals("TPX-84920", parsed.trackingCode)
        assertEquals("تیپاکس", parsed.courierName)
        assertEquals("آماده تحویل", parsed.orderStatus)
    }

    @Test
    fun extractTracking_postBarcode() {
        val code = "123456789012345678901234"
        assertEquals(code, LocalPersianSmsParser.extractTrackingCode("بارکد پستی $code"))
    }

    @Test
    fun extractTracking_digikala() {
        assertEquals("DK-ABC12345", LocalPersianSmsParser.extractTrackingCode("کد رهگیری: dk-abc12345")?.uppercase())
    }

    @Test
    fun parsesUtilityBillIds() {
        val parsed = LocalPersianSmsParser.parse(
            id = 5L,
            senderAddress = "9810001234",
            senderName = "قبض",
            body = "شناسه قبض: 1234567890123\nشناسه پرداخت: 9876543210987",
            timestamp = ts
        )
        assertEquals(SmsCategory.ORDER, parsed.categoryEnum)
        assertEquals("1234567890123", parsed.utilityBillId)
        assertEquals("9876543210987", parsed.utilityPaymentId)
    }

    @Test
    fun flagsSpamBulkSender981000() {
        val parsed = LocalPersianSmsParser.parse(
            id = 6L,
            senderAddress = "9810004321",
            senderName = "Ad",
            body = "پیشنهاد ویژه خرید اقساطی تا پایان هفته",
            timestamp = ts
        )
        assertEquals(SmsCategory.SPAM, parsed.categoryEnum)
    }

    @Test
    fun flagsSpamLaghv11() {
        val parsed = LocalPersianSmsParser.parse(
            id = 7L,
            senderAddress = "98981234",
            senderName = "Promo",
            body = "تخفیف ۵۰٪ محصولات — لغو 11",
            timestamp = ts
        )
        assertEquals(SmsCategory.SPAM, parsed.categoryEnum)
    }

    @Test
    fun flagsSpam9898Prefix() {
        val parsed = LocalPersianSmsParser.parse(
            id = 8L,
            senderAddress = "98981234567",
            senderName = "Bulk",
            body = "بسته اینترنت ویژه شما",
            timestamp = ts
        )
        assertEquals(SmsCategory.SPAM, parsed.categoryEnum)
    }

    @Test
    fun persianFormatters_isolateLtrWrapsOtp() {
        val spaced = PersianFormatters.formatOtpSpaced("649281")
        assertTrue(spaced.startsWith("\u2066"))
        assertTrue(spaced.endsWith("\u2069"))
    }

    @Test
    fun persianFormatters_amountThousands() {
        assertEquals("1,234,567", PersianFormatters.formatAmountFa(1_234_567L))
    }

    @Test
    fun persianFormatters_jalaliDate() {
        val label = PersianFormatters.formatJalaliDate(ts, isRtl = true, usePersianDigits = false)
        assertTrue(label.contains(" "))
    }
}