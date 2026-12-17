package com.homemadefood.app.ui.courier

import com.homemadefood.app.ui.components.AppOutlinedTextField as OutlinedTextField
import com.homemadefood.app.ui.components.AppCard as Card
import com.homemadefood.app.ui.components.AppOutlinedButton as OutlinedButton
import com.homemadefood.app.ui.components.AppButton as Button
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.homemadefood.app.data.model.DeliveryDetails
import kotlinx.coroutines.delay
import java.time.Instant
import java.util.Locale

fun deliveryLabel(status: String): String = when (status) {
    "AwaitingAssignment" -> "Kurye bekleniyor"
    "Offered" -> "Görev teklifi"
    "Assigned", "Accepted" -> "Kurye atandı"
    "AtPickup" -> "Kurye üreticide"
    "PickedUp" -> "Kuryeye teslim edildi · Kurye yolda"
    "AtDropoff" -> "Kurye teslimat noktasında"
    "Delivered", "Completed" -> "Teslim edildi"
    "Declined" -> "Teklif reddedildi"
    "Expired" -> "Teklifin süresi doldu"
    "Cancelled" -> "İptal edildi"
    "Returning" -> "Üreticiye iade ediliyor"
    "Returned" -> "Üreticiye iade edildi"
    else -> status
}

@Composable
fun CourierScreen(onBack: () -> Unit, vm: CourierViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(state.tasks.any { it.status == "Offered" }) {
        while (state.tasks.any { it.status == "Offered" }) { now = Instant.now(); delay(1_000) }
    }
    LaunchedEffect(owner) { owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
        vm.refresh(true)
        while (true) { delay(30_000); vm.refresh(true) }
    } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("Hesabıma dön") }
        Text("Kurye görevlerim", style = MaterialTheme.typography.headlineMedium)
        Text("Görev almak için bu ekranı açık tutun. Teklifler 30 saniyede bir yenilenir.")
        if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedButton(onClick = { vm.refresh() }, enabled = !state.busy) { Text("Yenile") }
        state.availability?.let { a ->
            Text(if (a.hasActiveAssignment) "Aktif teslimatınız var" else if (a.isOnline) (if (a.isAvailable) "Çevrimiçi · Müsait" else "Molada") else "Çevrimdışı")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.availability(true, true) }, enabled = !state.busy && !a.hasActiveAssignment) { Text("Müsaitim") }
                OutlinedButton(onClick = { vm.availability(true, false) }, enabled = !state.busy && !a.hasActiveAssignment) { Text("Mola") }
                OutlinedButton(onClick = { vm.availability(false, false) }, enabled = !state.busy && !a.hasActiveAssignment) { Text("Kapat") }
            }
        }
        if (!state.busy && state.availability != null && state.tasks.isEmpty()) Text("Henüz görev bulunmuyor.")
        state.tasks.forEach { task -> key(task.id) {
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Teslimat #${task.deliveryId} · ${deliveryLabel(if (task.status == "Completed") task.deliveryStatus ?: task.status else task.status)}")
                if (task.status == "Offered") {
                    val seconds = deliverySecondsRemaining(task.expiresAt, now)
                    Text(if (seconds > 0) "Teklif için kalan süre: $seconds sn" else "Teklifin süresi doldu. Liste yenileniyor.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.respond(task.id, true) }, enabled = !state.busy && seconds > 0) { Text("Kabul et") }
                        OutlinedButton(onClick = { vm.respond(task.id, false) }, enabled = !state.busy && seconds > 0) { Text("Reddet") }
                    }
                }
                state.details[task.id]?.let { details -> TaskDetails(details, state.busy,
                    onReturn = { vm.startReturn(task.id, it) }, onStep = { action, code -> vm.step(task.id, action, code) }) }
            } }
        } }
    }
}

@Composable
private fun TaskDetails(d: DeliveryDetails, busy: Boolean, onReturn: (String) -> Unit, onStep: (String, String?) -> Unit) {
    var code by remember(d.id, d.status) { mutableStateOf("") }
    var reason by remember(d.id) { mutableStateOf("") }
    var routeError by remember(d.id) { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val pickup = d.status in listOf("Assigned", "AtPickup", "Returning")
    Text("Sipariş #${d.orderId} · ${deliveryLabel(d.status)}")
    d.businessName?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
    Text("Üretici: ${d.pickupAddress}")
    Text("Teslimat: ${d.dropoffAddress}")
    d.customerNote?.takeIf { it.isNotBlank() }?.let { Text("Müşteri notu: $it") }
    d.items.orEmpty().forEach { Text("${it.quantity} × ${it.name}") }
    d.orderTotal?.let { Text("Sipariş tutarı: ${String.format(Locale.forLanguageTag("tr-TR"), "%.2f", it)} TL") }
    d.paymentMethod?.let { Text("Ödeme: " + when (it) { "CashOnDelivery" -> "Kapıda nakit"; "CardOnDelivery" -> "Kapıda kart (POS cihazı gerekli)"; else -> it }) }
    listOf("Üreticiyi ara" to d.producerPhone, "Müşteriyi ara" to d.customerPhone).forEach { (label, phone) ->
        val number = phone.orEmpty().filter { it.isDigit() || it == '+' }.take(25)
        if (number.count(Char::isDigit) >= 6) OutlinedButton(onClick = {
            try { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))) }
            catch (_: ActivityNotFoundException) { routeError = "Arama ekranı açılamadı." }
        }) { Text(label) }
    }
    OutlinedButton(onClick = {
        val lat = if (pickup) d.pickupLatitude else d.dropoffLatitude
        val lon = if (pickup) d.pickupLongitude else d.dropoffLongitude
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lon?q=$lat,$lon"))
        routeError = null
        // Package visibility can hide an installed maps app from resolveActivity.
        // Starting the user-requested intent directly also supports Android 11+.
        try { context.startActivity(intent) }
        catch (_: ActivityNotFoundException) {
            try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lon"))) }
            catch (_: ActivityNotFoundException) { routeError = "Yol tarifi için harita uygulaması veya tarayıcı bulunamadı." }
        }
    }) { Text(if (pickup) "Üreticiye yol tarifi" else "Müşteriye yol tarifi") }
    routeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    val action = when (d.status) { "Assigned" -> "at-pickup"; "AtPickup" -> "pickup"; "PickedUp" -> "at-dropoff"; "AtDropoff" -> "deliver"; "Returning" -> "returned"; else -> null }
    val needsCode = action in listOf("pickup", "deliver", "returned")
    if (needsCode) OutlinedTextField(value = code, onValueChange = { code = it.filter(Char::isDigit).take(6) }, label = { Text(if (pickup) "Üreticinin teslim kodu" else "Müşterinin teslim kodu") }, singleLine = true, modifier = Modifier.testTag("delivery-code"))
    action?.let {
        Button(onClick = { onStep(it, if (needsCode) code else null) }, enabled = !busy && (!needsCode || code.length == 6)) {
            Text(when (it) { "at-pickup" -> "Üreticiye ulaştım"; "pickup" -> "Siparişi teslim aldım"; "at-dropoff" -> "Müşteriye ulaştım"; "returned" -> "Üreticiye iadeyi tamamla"; else -> "Teslimatı tamamla" })
        }
    }
    if (d.status in listOf("PickedUp", "AtDropoff")) {
        OutlinedTextField(value = reason, onValueChange = { reason = it.take(500) }, label = { Text("Teslim edilememe / iade gerekçesi") }, modifier = Modifier.testTag("delivery-return-reason"))
        OutlinedButton(onClick = { onReturn(reason.trim()) }, enabled = !busy && reason.trim().length >= 3) { Text("Üreticiye iadeyi başlat") }
    }
}
