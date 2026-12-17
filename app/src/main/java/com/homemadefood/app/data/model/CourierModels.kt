package com.homemadefood.app.data.model

data class CourierAvailability(val courierProfileId: Int, val isOnline: Boolean, val isAvailable: Boolean,
    val hasActiveAssignment: Boolean, val lastSeenAt: String?, val version: Int)
data class CourierTask(val id: Long, val deliveryId: Long, val courierProfileId: Int, val status: String,
    val offeredAt: String, val expiresAt: String, val acceptedAt: String?, val deliveryStatus: String? = null)
data class CourierProfile(val id: Int, val userId: Int, val deliveryProviderId: Int, val approvalStatus: String,
    val vehicleType: String, val vehiclePlate: String, val hasThermalBag: Boolean, val version: Int)
data class DeliveryDispatch(val id: Long, val orderId: Int, val deliveryProviderId: Int, val serviceAreaId: Int,
    val status: String, val orderStatus: String, val version: Int)
data class DeliveryDetails(val id: Long, val orderId: Int, val status: String, val orderStatus: String,
    val version: Int, val pickupAddress: String, val pickupLatitude: Double, val pickupLongitude: Double,
    val dropoffAddress: String, val dropoffLatitude: Double, val dropoffLongitude: Double,
    val pickedUpAt: String?, val deliveredAt: String?,
    val businessName: String? = null, val producerPhone: String? = null, val customerPhone: String? = null,
    val customerNote: String? = null, val paymentMethod: String? = null, val orderTotal: Double? = null,
    val items: List<DeliveryItem>? = null)
data class DeliveryItem(val name: String, val quantity: Int, val unitType: String)
data class DeliveryCode(val code: String, val expiresAt: String, val purpose: String)
data class AvailabilityUpdate(val isOnline: Boolean, val isAvailable: Boolean, val expectedVersion: Int)
data class DeliveryStep(val expectedVersion: Int, val code: String? = null)
data class DeliveryException(val expectedVersion: Int, val reason: String)
data class CourierOffer(val courierProfileId: Int, val expectedDeliveryVersion: Int, val offerSeconds: Int = 120)
data class CourierReview(val status: String, val reason: String, val expectedVersion: Int)
data class DeliveryCreate(val orderId: Int, val deliveryProviderId: Int, val serviceAreaId: Int, val deliveryFee: Double = 0.0)
data class DeliveryProviderOption(val id: Int, val name: String, val isActive: Boolean, val version: Int)
data class ServiceAreaOption(val id: Int, val name: String, val city: String, val isActive: Boolean, val version: Int)
data class CourierCreate(val userId: Int, val deliveryProviderId: Int, val serviceAreaIds: List<Int>,
    val vehicleType: String = "Motorcycle", val vehiclePlate: String, val hasThermalBag: Boolean)
