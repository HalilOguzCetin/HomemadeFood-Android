package com.homemadefood.app

import com.homemadefood.app.data.model.PaymentMethod
import com.homemadefood.app.data.model.PaymentMethods
import org.junit.Assert.*
import org.junit.Test

class PaymentPolicyTest {
    @Test fun onlyConfiguredCashCanBeSubmitted() {
        assertTrue(PaymentMethods.isSupported("CashOnDelivery"))
        assertFalse(PaymentMethods.isSupported("CardOnDelivery"))
        assertFalse(PaymentMethods.isSupported("Online"))
        assertFalse(PaymentMethods.isSupported(null))
    }
    @Test fun historicalDoorCardOrdersKeepTheirDisplayLabel() {
        assertEquals(PaymentMethod.CARD_ON_DELIVERY, PaymentMethod.fromBackendValue("CardOnDelivery"))
        assertEquals("Kapıda Kart", PaymentMethods.displayName("CardOnDelivery"))
    }
}
