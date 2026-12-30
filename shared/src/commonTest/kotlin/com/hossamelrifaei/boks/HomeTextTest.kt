package com.hossamelrifaei.boks

import com.hossamelrifaei.boks.ui.firstName
import com.hossamelrifaei.boks.ui.formatChange
import com.hossamelrifaei.boks.ui.initials
import com.hossamelrifaei.boks.ui.isDueSoon
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HomeTextTest {
    @Test
    fun makesInitials() {
        assertEquals("BM", initials("Badr Mohamed"))
        assertEquals("BE", initials(" badr al  elrifaei "))
        assertEquals("S", initials("Sam"))
        assertEquals("", initials(""))
    }

    @Test
    fun greetsByFirstName() {
        assertEquals("Badr", firstName(" Badr Mohamed"))
        assertEquals("test3", firstName("test3@example.com"))
    }

    @Test
    fun marksWhatIsDueWithinAWeek() {
        val today = LocalDate(2026, 12, 30)
        assertTrue(isDueSoon("2026-12-01", today))
        assertTrue(isDueSoon("2027-01-06", today))
        assertFalse(isDueSoon("2027-01-07", today))
        assertFalse(isDueSoon(null, today))
    }

    @Test
    fun showsTheDirectionOfAChange() {
        assertEquals("+AED 11,750,000", formatChange("AED", "11750000"))
        assertEquals("-AED 500", formatChange("AED", "-500"))
    }
}
