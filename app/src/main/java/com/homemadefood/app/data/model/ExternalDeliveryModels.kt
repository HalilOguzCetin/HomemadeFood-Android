package com.homemadefood.app.data.model

data class ExternalDeliveryStatus(val id: Long, val orderId: Int, val status: String, val orderStatus: String,
    val version: Int, val isDemo: Boolean, val providerName: String, val externalReference: String?)
