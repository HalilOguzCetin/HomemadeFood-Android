package com.homemadefood.app

import com.homemadefood.app.ui.courier.deliveryInstant
import com.homemadefood.app.ui.courier.deliveryLocalTime
import com.homemadefood.app.ui.courier.deliverySecondsRemaining
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant

class DeliveryTimesTest {
    @Test fun mysqlAndIsoUtcTimestampsRepresentTheSameInstant() {
        assertEquals(deliveryInstant("2026-12-13T11:00:00.123456Z"), deliveryInstant("2026-12-13T11:00:00.123456"))
    }
    @Test fun localDisplayHandlesTurkeyMidnightRollover() {
        assertEquals("14.12.2026 01:15", deliveryLocalTime("2026-12-13T22:15:00Z"))
    }
    @Test fun expiryNeverShowsNegativeTimeOrAcceptsMalformedDates() {
        val now = Instant.parse("2026-12-13T11:00:00Z")
        assertEquals(120L, deliverySecondsRemaining("2026-12-13T11:02:00", now))
        assertEquals(0L, deliverySecondsRemaining("2026-12-13T10:59:00Z", now))
        assertEquals(0L, deliverySecondsRemaining("not-a-date", now))
        assertNull(deliveryInstant("not-a-date"))
    }
}
