package com.homemadefood.app.data.repository

import com.homemadefood.app.data.model.*
import com.homemadefood.app.data.remote.*
import retrofit2.Response

class CourierApiException(val status: Int, val code: String?, message: String) : IllegalStateException(message)

class CourierRepository(private val api: CourierApiService = RetrofitClient.courierApiService) {
    private fun <T> Response<ApiResponse<T>>.value(): T {
        if (!isSuccessful) {
            val error = ApiErrorParser.parse(errorBody()?.string())
            throw CourierApiException(code(), error.code, error.message ?: "İşlem tamamlanamadı. Bağlantınızı kontrol edip yenileyin.")
        }
        val result = body()
        if (result?.success != true) throw IllegalStateException(result?.message ?: "Sunucu yanıtı okunamadı.")
        return result.data ?: throw IllegalStateException("Sunucu verisi bulunamadı.")
    }
    suspend fun availability() = api.availability().value()
    suspend fun online(online: Boolean, available: Boolean, version: Int) = api.setAvailability(AvailabilityUpdate(online, available, version)).value()
    suspend fun heartbeat() = api.heartbeat().value()
    suspend fun tasks() = api.tasks().value()
    suspend fun task(id: Long) = api.task(id).value()
    suspend fun respond(id: Long, accept: Boolean) = api.respond(id, if (accept) "accept" else "decline").value()
    suspend fun step(id: Long, action: String, version: Int, code: String?) = api.step(id, action, DeliveryStep(version, code)).value()
    suspend fun delivery(id: Int) = api.delivery(id).value()
    suspend fun code(id: Int, pickup: Boolean, returning: Boolean = false) = api.code(id, if (returning) "return" else if (pickup) "pickup" else "dropoff").value()
    suspend fun startReturn(id: Long, version: Int, reason: String) = api.startReturn(id, DeliveryException(version, reason)).value()
}
