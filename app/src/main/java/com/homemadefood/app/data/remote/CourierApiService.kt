package com.homemadefood.app.data.remote

import com.homemadefood.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface CourierApiService {
    @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/ExternalDelivery/orders/{id}")
    suspend fun externalOrder(@Path("id") id: Int): Response<ApiResponse<ExternalDeliveryStatus>>

    @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Delivery/assignments/{id}/return")
    suspend fun startReturn(@Path("id") id: Long, @Body body: DeliveryException): Response<ApiResponse<DeliveryDetails>>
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
}
