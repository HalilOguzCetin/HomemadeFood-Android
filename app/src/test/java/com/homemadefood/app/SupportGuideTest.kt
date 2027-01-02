package com.homemadefood.app
import com.homemadefood.app.ui.support.*
import org.junit.Assert.*
import org.junit.Test
class SupportGuideTest {
    @Test fun routesDeliveryAddressToAddressesRatherThanOrders() {
        assertEquals(SupportTarget.ADDRESSES, SupportGuide.answer("Teslimat adresimi değiştirmek istiyorum").target)
    }
    @Test fun cancellationOnlyDirectsToOrdersWithoutClaimingAnAction() {
        val answer = SupportGuide.answer("Sipariş iptal")
        assertEquals(SupportTarget.ORDERS, answer.target)
        assertTrue(answer.text.contains("yapmadım"))
    }
    @Test fun unsupportedPaymentIsClearlyUnavailable() {
        val answer = SupportGuide.answer("online ödeme")
        assertEquals(SupportTarget.CART, answer.target)
        assertTrue(answer.text.contains("henüz bağlı değil"))
    }
    @Test fun unknownQuestionClarifiesRatherThanInventingSupportOrAi() {
        val answer = SupportGuide.answer("Merhaba")
        assertNull(answer.target)
        assertTrue(answer.text.contains("otomatik yardım rehberidir"))
    }
    @Test fun trackingUsesRecordedStatesWithoutGuessingOrClaimingCourier() {
        assertTrue(SupportOrderStatus.isTrackingQuestion("Yemeğim nerede?"))
        assertTrue(SupportOrderStatus.isTrackingQuestion("Siparişlerim ne durumda?"))
        assertFalse(SupportOrderStatus.isTrackingQuestion("Ödemem nerede?"))
        assertTrue(SupportOrderStatus.describe("Preparing").contains("hazırlanıyor"))
        assertTrue(SupportOrderStatus.describe("OutForDelivery").contains("yolda"))
        assertTrue(SupportOrderStatus.describe("Unexpected").contains("tanınamadı"))
    }
    @Test fun producerPaymentNeverClaimsTransferOrInventsContactNumber() {
        val answer = SupportGuide.answer("Ödemem gelmedi", producer = true)
        assertTrue(answer.text.contains("henüz bağlı değil"))
        assertTrue(answer.text.contains("iletişim bilgisi henüz eklenmedi"))
        assertEquals(SupportTarget.ORDERS, answer.target)
    }
    @Test fun assignedCourierIsNotPresentedAsHavingPickedUpFood() {
        assertTrue(SupportOrderStatus.delivery("Assigned").contains("henüz"))
        assertTrue(SupportOrderStatus.delivery("PickedUp").contains("kurye yolda"))
    }
}
