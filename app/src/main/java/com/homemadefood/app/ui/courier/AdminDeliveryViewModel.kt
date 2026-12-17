package com.homemadefood.app.ui.courier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homemadefood.app.data.model.*
import com.homemadefood.app.data.repository.CourierRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminDeliveryState(val busy: Boolean = false, val error: String? = null, val message: String? = null,
    val couriers: List<CourierProfile> = emptyList(), val deliveries: List<DeliveryDispatch> = emptyList(), val page: Int = 1,
    val providers: List<DeliveryProviderOption> = emptyList(), val areas: List<ServiceAreaOption> = emptyList(),
    val users: List<AdminUserListItemResponse> = emptyList(), val orders: List<AdminOrderListItemResponse> = emptyList())

class AdminDeliveryViewModel(private val repo: CourierRepository = CourierRepository()) : ViewModel() {
    private val mutable = MutableStateFlow(AdminDeliveryState())
    val state = mutable.asStateFlow()
    private fun run(success: String? = null, operation: suspend () -> Unit) {
        if (mutable.value.busy) return
        viewModelScope.launch {
            mutable.value = mutable.value.copy(busy = true, error = null, message = null)
            try { operation(); mutable.value = mutable.value.copy(message = success) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = mutable.value.copy(error = e.message ?: "İşlem tamamlanamadı. Yenileyin.") }
            finally { mutable.value = mutable.value.copy(busy = false) }
        }
    }
    private suspend fun load(page: Int = mutable.value.page) {
        val couriers = repo.couriers(page); val deliveries = repo.deliveries(page)
        // Configuration selectors are paged independently of delivery history.
        suspend fun <T> all(fetch: suspend (Int) -> List<T>): List<T> {
            val result = mutableListOf<T>()
            for (p in 1..10000) { val batch = fetch(p); result.addAll(batch); if (batch.size < 50) break }
            return result
        }
        val providers = all { repo.providers(it) }; val areas = all { repo.areas(it) }
        val users = repo.users(); val orders = repo.orders()
        mutable.value = mutable.value.copy(couriers = couriers, deliveries = deliveries, page = page,
            providers = providers.filter { it.isActive }, areas = areas.filter { it.isActive }, users = users, orders = orders)
    }
    fun refresh(page: Int = mutable.value.page) = run { load(page) }
    fun review(profile: CourierProfile, status: String, reason: String) = run("Kurye durumu güncellendi.") { repo.review(profile, status, reason); load() }
    fun assign(delivery: DeliveryDispatch, courier: Int) = run("Teklif kuryeye gönderildi.") { repo.offer(delivery, courier); load() }
    fun create(order: Int, provider: Int, area: Int) = run("Teslimat oluşturuldu.") { repo.create(order, provider, area); load() }
    fun release(delivery: DeliveryDispatch, reason: String) = run("Atama kaldırıldı. Teslimat yeniden atanabilir.") { repo.release(delivery, reason); load() }
    fun createCourier(user: Int, provider: Int, area: Int, plate: String, vehicle: String, bag: Boolean) = run("Kurye profili oluşturuldu; onay bekliyor.") {
        repo.createCourier(user, provider, area, plate, vehicle, bag); load()
    }
}
