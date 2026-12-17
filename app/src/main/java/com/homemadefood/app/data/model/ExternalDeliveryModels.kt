package com.homemadefood.app.data.model

data class ExternalDeliveryStatus(val id: Long, val orderId: Int, val status: String, val orderStatus: String,
    val version: Int, val isDemo: Boolean, val providerName: String, val externalReference: String?)
data class ExternalDeliveryPage(val demoEnabled: Boolean, val liveProviderAvailable: Boolean, val deliveries: List<ExternalDeliveryStatus>)
data class ExternalDeliveryRequest(val orderId: Int)
data class ExternalDeliveryEvent(val expectedVersion: Int, val status: String)

data class ExternalDeliveryRetry(val expectedVersion: Int)

data class ExternalOrderOption(val orderId: Int, val businessName: String, val status: String)
