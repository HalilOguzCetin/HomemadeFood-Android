package com.homemadefood.app.ui.courier

import com.homemadefood.app.ui.components.AppCard as Card
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homemadefood.app.data.model.ExternalDeliveryStatus
import com.homemadefood.app.data.remote.RetrofitClient
import com.homemadefood.app.ui.components.VisibleRefreshEffect
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun DeliveryTrackingCard(orderId: Int, pickup: Boolean) {
    val scope = rememberCoroutineScope()
    var status by remember(orderId) { mutableStateOf<ExternalDeliveryStatus?>(null) }
    var error by remember(orderId) { mutableStateOf<String?>(null) }
    var busy by remember(orderId) { mutableStateOf(false) }
    suspend fun refresh() {
        if (busy) return
        busy = true
        try {
            val response = RetrofitClient.courierApiService.externalOrder(orderId)
            if (response.isSuccessful && response.body()?.success == true) { status = response.body()?.data; error = null }
            else { if (response.code() in listOf(401,403,404)) status = null; error = "Teslimat bilgisi alınamadı." }
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = "Bağlantı kurulamadı. Tekrar denenecek." }
        finally { busy = false }
    }
    VisibleRefreshEffect { scope.launch { refresh() } }
    Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Teslimat takibi", style = MaterialTheme.typography.titleMedium)
            status?.let {
                if (it.isDemo) Text("DEMO · Gerçek kurye çağrılmadı.", color = MaterialTheme.colorScheme.error)
                Text(it.providerName)
                Text(deliveryLabel(it.status))
                Text(if (pickup) "Teslim alma ve teslim etme durumları sağlayıcıdan güncellenir." else "Teslimat durumu bu ekran açıkken yenilenir.")
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }
}
