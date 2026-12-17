package com.homemadefood.app.data.remote

import com.homemadefood.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface CourierApiService {
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/ExternalDelivery/eligible-orders")
    suspend fun externalEligibleOrders(@Query("page") page: Int = 1): Response<ApiResponse<List<ExternalOrderOption>>>

    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/ExternalDelivery/demo/{id}/retry")
    suspend fun externalRetry(@Path("id") id: Long, @Body body: ExternalDeliveryRetry): Response<ApiResponse<ExternalDeliveryStatus>>

    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/ExternalDelivery/admin")
    suspend fun externalList(@Query("page") page: Int = 1): Response<ApiResponse<ExternalDeliveryPage>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/ExternalDelivery/demo/requests")
    suspend fun externalCreate(@Body body: ExternalDeliveryRequest): Response<ApiResponse<ExternalDeliveryStatus>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/ExternalDelivery/demo/{id}/events")
    suspend fun externalEvent(@Path("id") id: Long, @Body body: ExternalDeliveryEvent): Response<ApiResponse<ExternalDeliveryStatus>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/ExternalDelivery/orders/{id}")
    suspend fun externalOrder(@Path("id") id: Int): Response<ApiResponse<ExternalDeliveryStatus>>

    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Delivery/assignments/{id}/return")
    suspend fun startReturn(@Path("id") id: Long, @Body body: DeliveryException): Response<ApiResponse<DeliveryDetails>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Admin/deliveries/{id}/release")
    suspend fun release(@Path("id") id: Long, @Body body: DeliveryException): Response<ApiResponse<DeliveryDetails>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Admin/delivery-providers")
    suspend fun providers(@Query("page") page: Int): Response<ApiResponse<List<DeliveryProviderOption>>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Admin/service-areas")
    suspend fun areas(@Query("page") page: Int): Response<ApiResponse<List<ServiceAreaOption>>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Admin/couriers")
    suspend fun createCourier(@Body body: CourierCreate): Response<ApiResponse<CourierProfile>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Courier/my-availability")
    suspend fun availability(): Response<ApiResponse<CourierAvailability>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @PUT("api/Courier/my-availability")
    suspend fun setAvailability(@Body body: AvailabilityUpdate): Response<ApiResponse<CourierAvailability>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Courier/heartbeat")
    suspend fun heartbeat(): Response<ApiResponse<CourierAvailability>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Courier/my-assignments")
    suspend fun tasks(): Response<ApiResponse<List<CourierTask>>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Courier/assignments/{id}/{action}")
    suspend fun respond(@Path("id") id: Long, @Path("action") action: String): Response<ApiResponse<CourierTask>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Delivery/assignments/{id}")
    suspend fun task(@Path("id") id: Long): Response<ApiResponse<DeliveryDetails>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Delivery/assignments/{id}/{action}")
    suspend fun step(@Path("id") id: Long, @Path("action") action: String, @Body body: DeliveryStep): Response<ApiResponse<DeliveryDetails>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Delivery/orders/{id}")
    suspend fun delivery(@Path("id") id: Int): Response<ApiResponse<DeliveryDetails>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Delivery/orders/{id}/{purpose}-code")
    suspend fun code(@Path("id") id: Int, @Path("purpose") purpose: String): Response<ApiResponse<DeliveryCode>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Admin/couriers")
    suspend fun couriers(@Query("page") page: Int): Response<ApiResponse<List<CourierProfile>>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @PUT("api/Admin/couriers/{id}/approval")
    suspend fun review(@Path("id") id: Int, @Body body: CourierReview): Response<ApiResponse<CourierProfile>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Admin/deliveries")
    suspend fun deliveries(@Query("page") page: Int): Response<ApiResponse<List<DeliveryDispatch>>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Admin/deliveries")
    suspend fun create(@Body body: DeliveryCreate): Response<ApiResponse<DeliveryDispatch>>
    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Admin/deliveries/{id}/assignments")
    suspend fun offer(@Path("id") id: Long, @Body body: CourierOffer): Response<ApiResponse<CourierTask>>
}
