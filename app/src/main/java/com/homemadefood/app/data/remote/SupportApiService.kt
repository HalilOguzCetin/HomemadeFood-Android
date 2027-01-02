package com.homemadefood.app.data.remote
import com.homemadefood.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface SupportApiService {
 @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Support/tickets")
 suspend fun mine(@Query("page") page:Int=1,@Query("status") status:String?=null,@Query("context") context:String?=null):Response<ApiResponse<SupportPage>>
 @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Admin/support-tickets")
 suspend fun all(@Query("page") page:Int=1,@Query("status") status:String?=null):Response<ApiResponse<SupportPage>>
 @Headers("X-HomemadeFood-Requires-Auth: true") @GET("api/Support/tickets/{id}")
 suspend fun detail(@Path("id") id:Int,@Query("beforeMessageId") before:Int?=null):Response<ApiResponse<SupportTicketDetail>>
 @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Support/tickets")
 suspend fun create(@Body request:CreateSupportTicketRequest):Response<ApiResponse<SupportTicketDetail>>
 @Headers("X-HomemadeFood-Requires-Auth: true") @POST("api/Support/tickets/{id}/messages")
 suspend fun reply(@Path("id") id:Int,@Body request:ReplySupportRequest):Response<ApiResponse<SupportTicketDetail>>
 @Headers("X-HomemadeFood-Requires-Auth: true") @PUT("api/Admin/support-tickets/{id}/status")
 suspend fun status(@Path("id") id:Int,@Body request:ChangeSupportStatusRequest):Response<ApiResponse<SupportTicketDetail>>
}
