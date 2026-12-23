package com.homemadefood.app

import com.homemadefood.app.ui.order.formatRequestedDeliveryAtTurkeyTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OrderDeliveryTimeFormatterTest {
    @Test fun utcMidnightBoundaryInTurkey() {
        assertEquals("24 Aralık 2026, 00:00", formatRequestedDeliveryAtTurkeyTime("2026-12-23T21:00:00Z"))
        assertEquals("23 Aralık 2026, 23:59", formatRequestedDeliveryAtTurkeyTime("2026-12-23T20:59:59Z"))
    }

    @Test fun mysqlAndOffsetInputsAgree() {
        val expected = "24 Aralık 2026, 00:15"
        assertEquals(expected, formatRequestedDeliveryAtTurkeyTime("2026-12-23T21:15:00.123456"))
        assertEquals(expected, formatRequestedDeliveryAtTurkeyTime("2026-12-24T00:15:00+03:00"))
    }

    @Test fun hidesMissingAndInvalidValues() {
        listOf(null, "", "   ", "unknown").forEach { assertNull(formatRequestedDeliveryAtTurkeyTime(it)) }
    }
}
