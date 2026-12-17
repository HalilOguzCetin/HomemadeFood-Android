package com.homemadefood.app.ui.courier

import com.homemadefood.app.ui.components.AppCard as Card
import com.homemadefood.app.ui.components.AppOutlinedButton as OutlinedButton
import com.homemadefood.app.ui.components.AppButton as Button
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homemadefood.app.data.model.*
import com.homemadefood.app.data.remote.RetrofitClient
import com.homemadefood.app.data.repository.CourierRepository
import com.homemadefood.app.ui.components.VisibleRefreshEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.Response

private fun <T> Response<ApiResponse<T>>.externalValue(): T =
    if (isSuccessful && body()?.success == true) body()?.data ?: error("Yanıt boş.")
    else {
        val details = com.homemadefood.app.data.remote.ApiErrorParser.parse(errorBody()?.string())
        throw com.homemadefood.app.data.repository.CourierApiException(code(), details.code, details.message ?: "İşlem tamamlanamadı (HTTP ${code()}). Listeyi yenileyin.")
    }

@Composable
fun ExternalDeliveryScreen(onBack: () -> Unit) {
    val api = RetrofitClient.courierApiService
    val scope = rememberCoroutineScope()
    var pageIndex by remember { mutableIntStateOf(1) }
    var page by remember { mutableStateOf<ExternalDeliveryPage?>(null) }
    var orders by remember { mutableStateOf<List<ExternalOrderOption>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    suspend fun load(targetPage: Int) {
        val next = api.externalList(targetPage).externalValue()
        val eligible = api.externalEligibleOrders(targetPage).externalValue()
        page = next; orders = eligible; pageIndex = targetPage
    }
    fun run(targetPage: Int = pageIndex, action: suspend () -> Unit = {}) {
        if (busy) return
        busy = true
        scope.launch {
            try { action(); load(targetPage); error = null }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                if (e is com.homemadefood.app.data.repository.CourierApiException && e.status in listOf(401,403)) {
                    page = null; orders = emptyList()
                } else if (e is com.homemadefood.app.data.repository.CourierApiException && e.status == 409) {
                    try { load(targetPage) } catch (cancel: CancellationException) { throw cancel } catch (_: Exception) { }
                }
                error = e.message ?: "Bağlantı kurulamadı."
            }
            finally { busy = false }
        }
    }
    VisibleRefreshEffect { run() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("Yönetici paneline dön") }
        Text("Dış teslimat yönetimi", style = MaterialTheme.typography.headlineMedium)
        Text("Gerçek sağlayıcı henüz bağlı değil. Bu ekrandan gerçek kurye çağrılmaz.")
        page?.let { if (it.demoEnabled) Text("SUNUM MODU · Aşağıdaki olaylar teslimat simülasyonudur.") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedButton(onClick = { run() }, enabled = !busy) { Text("Yenile") }
        if (page?.demoEnabled == true) {
            Text("Sunum teslimatı başlatılabilecek siparişler")
            orders.filter { o -> page?.deliveries?.none { it.orderId == o.orderId } == true }.forEach { o ->
                OutlinedButton(onClick = { run(1) { api.externalCreate(ExternalDeliveryRequest(o.orderId)).externalValue() } }, enabled = !busy) {
                    Text("#${o.orderId} · Demo teslimatı başlat")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { run(pageIndex - 1) }, enabled = !busy && pageIndex > 1) { Text("Önceki") }
            Text("Sayfa $pageIndex")
            OutlinedButton(onClick = { run(pageIndex + 1) }, enabled = !busy && pageIndex < 10000 && (page?.deliveries?.size == 50 || orders.size == 50)) { Text("Sonraki") }
        }
        page?.deliveries.orEmpty().forEach { d ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sipariş #${d.orderId}")
                Text(if (d.isDemo) "DEMO · Gerçek kurye çağrılmadı" else d.providerName)
                Text(deliveryLabel(d.status))
                if (d.isDemo && page?.demoEnabled == true && d.status == "Cancelled" && d.orderStatus in listOf("Accepted","Preparing","Ready")) {
                    OutlinedButton(onClick = { run { api.externalRetry(d.id, ExternalDeliveryRetry(d.version)).externalValue() } }, enabled = !busy) { Text("Demo: Tekrar teslimat iste") }
                }
                val next = when(d.status) { "AwaitingAssignment" -> "Assigned"; "Assigned" -> "AtPickup"; "AtPickup" -> "PickedUp";
                    "PickedUp" -> "AtDropoff"; "AtDropoff" -> "Delivered"; "Returning" -> "Returned"; else -> null }
                if (d.isDemo && page?.demoEnabled == true && next != null) {
                    Button(onClick = { run { api.externalEvent(d.id, ExternalDeliveryEvent(d.version, next)).externalValue() } }, enabled = !busy) {
                        Text("Demo: ${deliveryLabel(next)}")
                    }
                    if (d.status in listOf("PickedUp","AtDropoff")) OutlinedButton(onClick = { run { api.externalEvent(d.id, ExternalDeliveryEvent(d.version,"Returning")).externalValue() } },enabled=!busy) { Text("Demo: Üreticiye iade") }
                    if (d.status in listOf("AwaitingAssignment","Assigned","AtPickup")) OutlinedButton(onClick = { run { api.externalEvent(d.id, ExternalDeliveryEvent(d.version,"Cancelled")).externalValue() } },enabled=!busy) { Text("Demo: Teslimatı iptal et") }
                }
            } }
        }
    }
}
