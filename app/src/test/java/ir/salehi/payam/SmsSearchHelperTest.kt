package ir.salehi.payam

import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.data.search.SmsSearchHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsSearchHelperTest {

  @Test
  fun matchesMultiTokenQueryAcrossFields() {
    val msg = ClassifiedSmsEntity(
      id = 1L,
      senderAddress = "3000",
      senderName = "Banking",
      body = "Withdrawal 120,000 Toman",
      timestamp = 1L,
      category = SmsCategory.BANKING.name,
      bankName = "BluBank"
    )
    assertTrue(SmsSearchHelper.matchesMessage(msg, "blu withdrawal"))
    assertFalse(SmsSearchHelper.matchesMessage(msg, "blu deposit"))
  }

  @Test
  fun highlightRangesMergeOverlapping() {
    val ranges = SmsSearchHelper.highlightRanges("hello hello", "hel")
    assertEquals(listOf(0 to 3, 6 to 9), ranges)
  }
}