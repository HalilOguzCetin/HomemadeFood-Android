package com.homemadefood.app

import com.homemadefood.app.data.model.OrderItemResponse
import com.homemadefood.app.ui.producer.formatProducerOrderQuantity
import org.junit.Assert.assertEquals
import org.junit.Test

class ProducerOrderQuantityTest {
    @Test fun usesTheStoredOrderUnit() {
        fun item(quantity: Int, unitType: String) = OrderItemResponse(
            orderItemId = 1,
            foodId = 2,
            foodName = "Test yemek",
            quantity = quantity,
            unitType = unitType,
            unitPrice = 1.0,
            totalPrice = quantity.toDouble()
        )

        assertEquals("7 Tepsi", formatProducerOrderQuantity(item(7, "Tray")))
        assertEquals("3 Porsiyon", formatProducerOrderQuantity(item(3, "Portion")))
    }
}
