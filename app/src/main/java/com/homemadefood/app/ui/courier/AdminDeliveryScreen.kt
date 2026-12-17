package com.homemadefood.app.ui.courier

import com.homemadefood.app.ui.components.AppOutlinedTextField as OutlinedTextField
import com.homemadefood.app.ui.components.AppCard as Card
import com.homemadefood.app.ui.components.AppOutlinedButton as OutlinedButton
import com.homemadefood.app.ui.components.AppButton as Button
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AdminDeliveryScreen(onBack: () -> Unit, vm: AdminDeliveryViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.refresh() }
    var order by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var newCourier by remember { mutableStateOf<Int?>(null) }
    var plate by remember { mutableStateOf("") }
    var vehicle by remember { mutableStateOf(1) }
    var thermalBag by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("Yönetici paneline dön") }
        Text("Kurye ve teslimat yönetimi", style = MaterialTheme.typography.headlineMedium)
        if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.message?.let { Text(it) }
        OutlinedButton(onClick = { vm.refresh() }, enabled = !state.busy) { Text("Yenile") }
        Text("Yeni teslimat", style = MaterialTheme.typography.titleLarge)
        Text("Kabul edilmiş ve hizmet alanı içindeki sipariş için teslimat oluşturun. Kurye bedeli bu ekranda 0 TL kaydedilir; sipariş toplamı değişmez.")
        DeliverySelection("Sipariş", state.orders.map { it.orderId to "#${it.orderId} · ${it.businessName} · ${it.customerFullName}" }, order.toIntOrNull(), !state.busy) { order = it.toString() }
        DeliverySelection("Teslimat sağlayıcısı", state.providers.map { it.id to it.name }, provider.toIntOrNull(), !state.busy) { provider = it.toString() }
        DeliverySelection("Hizmet bölgesi", state.areas.map { it.id to "${it.city} · ${it.name}" }, area.toIntOrNull(), !state.busy) { area = it.toString() }
        Button(onClick = { vm.create(order.toInt(), provider.toInt(), area.toInt()) }, enabled = !state.busy && listOf(order, provider, area).all { (it.toIntOrNull() ?: 0) > 0 }) { Text("Teslimat oluştur") }
        Text("Kurye profili oluştur", style = MaterialTheme.typography.titleLarge)
        Text("Yukarıda seçilen sağlayıcı ve hizmet bölgesi kullanılır. Hesap sahibinin e-posta doğrulaması ve kurye onayı ayrıca tamamlanmalıdır.")
        DeliverySelection("Kullanıcı hesabı", state.users.map { it.userId to "${it.fullName} · ${it.email}" }, newCourier, !state.busy) { newCourier = it }
        DeliverySelection("Araç türü", listOf(1 to "Motosiklet", 2 to "Otomobil", 3 to "Bisiklet"), vehicle, !state.busy) { vehicle = it }
        OutlinedTextField(value = plate, onValueChange = { plate = it.take(20) }, label = { Text("Plaka / araç bilgisi") })
        Row { Checkbox(checked = thermalBag, onCheckedChange = { thermalBag = it }); Text("Termal çantası var") }
        Button(onClick = { vm.createCourier(newCourier!!, provider.toInt(), area.toInt(), plate.trim(), when(vehicle) { 2 -> "Car"; 3 -> "Bicycle"; else -> "Motorcycle" }, thermalBag) },
            enabled = !state.busy && newCourier != null && (provider.toIntOrNull() ?: 0) > 0 && (area.toIntOrNull() ?: 0) > 0 && plate.trim().length >= 2) { Text("Kurye profili oluştur") }
        Text("Kuryeler", style = MaterialTheme.typography.titleLarge)
        if (state.couriers.isEmpty()) Text("Bu sayfada kurye bulunmuyor.")
        state.couriers.forEach { courier -> key(courier.id) {
            var reason by remember { mutableStateOf("") }
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${state.users.firstOrNull { it.userId == courier.userId }?.fullName ?: "Kurye #${courier.id}"} · ${courier.vehiclePlate}")
                Text("Durum: ${courier.approvalStatus} · Sağlayıcı #${courier.deliveryProviderId}")
                OutlinedTextField(value = reason, onValueChange = { reason = it.take(500) }, label = { Text("İşlem gerekçesi") }, modifier = Modifier.testTag("courier-review-${courier.id}"))
                if (courier.approvalStatus != "Approved") Button(onClick = { vm.review(courier, "Approved", reason) }, enabled = !state.busy && reason.trim().length >= 3) { Text("Onayla") }
                if (courier.approvalStatus == "Approved") OutlinedButton(onClick = { vm.review(courier, "Suspended", reason) }, enabled = !state.busy && reason.trim().length >= 3) { Text("Askıya al") }
                if (courier.approvalStatus == "Pending") OutlinedButton(onClick = { vm.review(courier, "Rejected", reason) }, enabled = !state.busy && reason.trim().length >= 3) { Text("Reddet") }
            } }
        } }
        Text("Teslimatlar", style = MaterialTheme.typography.titleLarge)
        if (state.deliveries.isEmpty()) Text("Bu sayfada teslimat bulunmuyor.")
        state.deliveries.forEach { delivery -> key(delivery.id) {
            var courierId by remember { mutableStateOf("") }
            var releaseReason by remember { mutableStateOf("") }
            Card(Modifier.fillMaxWidth().testTag("dispatch-order-${delivery.orderId}")) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Teslimat #${delivery.id} · Sipariş #${delivery.orderId}")
                Text(deliveryLabel(delivery.status))
                if (delivery.status == "AwaitingAssignment") {
                    DeliverySelection("Kurye", state.couriers.filter { it.approvalStatus == "Approved" && it.deliveryProviderId == delivery.deliveryProviderId }.map { it.id to "${state.users.firstOrNull { u -> u.userId == it.userId }?.fullName ?: "Kurye #${it.id}"} · ${it.vehiclePlate}" }, courierId.toIntOrNull(), !state.busy) { courierId = it.toString() }
                    Button(onClick = { vm.assign(delivery, courierId.toInt()) }, enabled = !state.busy && (courierId.toIntOrNull() ?: 0) > 0) { Text("Görev teklifi gönder") }
                }
                if (delivery.status in listOf("Offered", "Assigned", "AtPickup")) {
                    OutlinedTextField(value = releaseReason, onValueChange = { releaseReason = it.take(500) }, label = { Text("Atama kaldırma gerekçesi") })
                    OutlinedButton(onClick = { vm.release(delivery, releaseReason.trim()) }, enabled = !state.busy && releaseReason.trim().length >= 3) { Text("Atamayı kaldır ve yeniden aç") }
                }
            } }
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { vm.refresh(state.page - 1) }, enabled = !state.busy && state.page > 1) { Text("Önceki") }
            Text("Sayfa ${state.page}")
            OutlinedButton(onClick = { vm.refresh(state.page + 1) }, enabled = !state.busy && state.page < 10000 && (state.couriers.size == 50 || state.deliveries.size == 50)) { Text("Sonraki") }
        }
    }
}

@Composable
private fun DeliverySelection(label: String, options: List<Pair<Int, String>>, selected: Int?, enabled: Boolean, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, enabled = enabled && options.isNotEmpty()) {
            Text(options.firstOrNull { it.first == selected }?.second ?: if (options.isEmpty()) "$label: kayıt yok" else "$label seçin")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option.second) }, onClick = { expanded = false; onSelect(option.first) }) }
        }
    }
}
