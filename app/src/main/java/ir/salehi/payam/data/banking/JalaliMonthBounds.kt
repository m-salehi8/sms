package ir.salehi.payam.data.banking

import ir.salehi.payam.ui.util.PersianFormatters
import java.util.Calendar
import java.util.TimeZone

data class JalaliYearMonth(val year: Int, val month: Int) {
    fun label(isRtl: Boolean): String {
        val monthsFa = arrayOf(
            "", "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )
        val monthsEn = arrayOf(
            "", "Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar",
            "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand"
        )
        val monthName = if (isRtl) monthsFa[month] else monthsEn[month]
        return "$monthName $year"
    }

    fun previous(): JalaliYearMonth =
        if (month == 1) JalaliYearMonth(year - 1, 12) else JalaliYearMonth(year, month - 1)

    fun next(): JalaliYearMonth =
        if (month == 12) JalaliYearMonth(year + 1, 1) else JalaliYearMonth(year, month + 1)

    companion object {
        fun current(timeZone: TimeZone = TimeZone.getDefault()): JalaliYearMonth {
            val cal = Calendar.getInstance(timeZone)
            val j = PersianFormatters.gregorianToJalali(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            return JalaliYearMonth(j.year, j.month)
        }

        fun fromTimestamp(timestamp: Long, timeZone: TimeZone = TimeZone.getDefault()): JalaliYearMonth {
            val cal = Calendar.getInstance(timeZone).apply { timeInMillis = timestamp }
            val j = PersianFormatters.gregorianToJalali(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            return JalaliYearMonth(j.year, j.month)
        }
    }
}

object JalaliMonthBounds {
    private data class GDate(val year: Int, val month: Int, val day: Int)

    private fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): GDate {
        val jy1 = if (jy > 979) jy - 979 else jy - 0
        var days = 365 * jy1 + (jy1 / 33) * 8 + ((jy1 % 33 + 3) / 4) + 78 + jd +
            if (jm < 7) (jm - 1) * 31 else (jm - 7) * 30 + 186
        var gy = 1600 + 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val gdm = intArrayOf(
            0, 31,
            if (gy % 4 == 0 && (gy % 100 != 0 || gy % 400 == 0)) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31
        )
        var gm = 0
        while (gm < 13 && days >= gdm[gm]) {
            days -= gdm[gm]
            gm++
        }
        return GDate(gy, gm, days + 1)
    }

    fun monthStartMillis(
        yearMonth: JalaliYearMonth,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val g = jalaliToGregorian(yearMonth.year, yearMonth.month, 1)
        return Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, g.year)
            set(Calendar.MONTH, g.month - 1)
            set(Calendar.DAY_OF_MONTH, g.day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun monthEndMillisExclusive(
        yearMonth: JalaliYearMonth,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val next = yearMonth.next()
        return monthStartMillis(next, timeZone)
    }

    fun containsTimestamp(yearMonth: JalaliYearMonth, timestamp: Long, timeZone: TimeZone = TimeZone.getDefault()): Boolean {
        val start = monthStartMillis(yearMonth, timeZone)
        val end = monthEndMillisExclusive(yearMonth, timeZone)
        return timestamp in start until end
    }
}