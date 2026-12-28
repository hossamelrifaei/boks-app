package com.hossamelrifaei.boks

import com.hossamelrifaei.boks.ui.dateToMillis
import com.hossamelrifaei.boks.ui.formatGain
import com.hossamelrifaei.boks.ui.formatMoney
import com.hossamelrifaei.boks.ui.millisToDate
import com.hossamelrifaei.boks.ui.parseMoney
import com.hossamelrifaei.boks.ui.sqftToSqm
import com.hossamelrifaei.boks.ui.sqmToSqft
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NumbersTest {
    @Test
    fun readsAmountsPeopleType() {
        assertEquals("1250000", parseMoney("1,250,000"))
        assertEquals("1250000.50", parseMoney(" 1250000.50 "))
        assertEquals("1250000", parseMoney("١٬٢٥٠٬٠٠٠"))
        listOf("", "0", "0.00", "-5", "1,5", "12,50,000", "abc", "1.2345").forEach {
            assertNull(parseMoney(it), "accepted \"$it\"")
        }
    }

    @Test
    fun showsAmountsExactly() {
        assertEquals("AED 1,250,000", formatMoney("AED", "1250000"))
        assertEquals("AED 950.50", formatMoney("AED", "950.5"))
        assertEquals("KWD 999,999,999,999,999.125", formatMoney("KWD", "999999999999999.125"))
    }

    @Test
    fun showsGainAndLoss() {
        assertEquals("+AED 350,000 (+28.0%)", formatGain("AED", "1250000", "1600000"))
        assertEquals("-AED 0.50 (-0.5%)", formatGain("AED", "100", "99.5"))
        assertEquals("+AED 0 (+0.0%)", formatGain("AED", "100", "100"))
    }

    @Test
    fun sizeSurvivesTheTripToSquareMetresAndBack() {
        assertEquals("85.47", sqftToSqm("920"))
        for (sqft in 1L..20_000L) assertEquals(sqft, sqmToSqft(sqftToSqm("$sqft")!!))
        assertNull(sqftToSqm("0"))
        assertNull(sqftToSqm("920.5"))
    }

    @Test
    fun convertsDates() {
        assertEquals("2021-03-15", millisToDate(dateToMillis("2021-03-15")))
        assertEquals("1965-12-31", millisToDate(dateToMillis("1965-12-31")))
    }
}
