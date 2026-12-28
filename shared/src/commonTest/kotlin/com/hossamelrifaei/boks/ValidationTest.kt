package com.hossamelrifaei.boks

import com.hossamelrifaei.boks.ui.cleanPhone
import com.hossamelrifaei.boks.ui.emailError
import com.hossamelrifaei.boks.ui.phoneError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ValidationTest {
    @Test
    fun phoneIsOptionalAndIgnoresSpacing() {
        assertNull(phoneError(""))
        assertNull(phoneError("+62 812-3456-789"))
        assertEquals("+628123456789", cleanPhone("+62 812-3456-789"))
        assertNull(cleanPhone("  "))
        assertNotNull(phoneError("08123456789"))
    }

    @Test
    fun emailAllowsSurroundingSpaces() {
        assertNull(emailError(" a@b.co "))
        assertNotNull(emailError("a@b"))
    }
}
