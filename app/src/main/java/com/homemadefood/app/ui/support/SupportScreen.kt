package com.homemadefood.app.ui.support

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.homemadefood.app.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.unit.dp
import com.homemadefood.app.ui.components.AppCard
import com.homemadefood.app.ui.components.AppButton
import com.homemadefood.app.ui.components.AppOutlinedButton
import com.homemadefood.app.ui.components.AppOutlinedTextField
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class HelpMessage(
    val user: Boolean,
    val text: String,
    val answer: SupportAnswer? = null,
    val tracking: Boolean = false,
    val checkedAt: String? = null
)

private fun supportCheckTime(): String = ZonedDateTime.now(ZoneId.of("Europe/Istanbul"))
    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss", Locale.forLanguageTag("tr-TR")))
private data class SupportOrder(val id: Int, val status: String, val created: String, val courier: Boolean)

@Composable
fun SupportScreen(onBack: () -> Unit, onNavigate: (SupportTarget) -> Unit, producer: Boolean = false) {
    var input by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf<HelpMessage>() }
    val scroll = androidx.compose.foundation.lazy.rememberLazyListState()
    fun send(text: String) {
        val value = text.trim().take(500)
        if (value.length < 2 || busy) return
        messages.add(HelpMessage(true, value))
        input = ""
        if (SupportOrderStatus.isTrackingQuestion(value)) {
            busy = true
            scope.launch {
                try {
                    val orders = if (producer) {
                        val response = RetrofitClient.producerOrderApiService.getMyOrders()
                        if (response.code() == 401 || response.code() == 403) messages.clear()
                        check(response.isSuccessful && response.body()?.success == true && response.body()?.data != null)
                        response.body()!!.data!!.map { SupportOrder(it.orderId, it.status, it.createdAt, it.hasCourierDelivery) }
                    } else {
                        val response = RetrofitClient.orderApiService.getOrders()
                        if (response.code() == 401 || response.code() == 403) messages.clear()
                        check(response.isSuccessful && response.body()?.success == true && response.body()?.data != null)
                        response.body()!!.data!!.map { SupportOrder(it.orderId, it.status, it.createdAt, it.hasCourierDelivery) }
                    }
                    val latest = orders.sortedByDescending { it.created }.take(5)
                    val lines = latest.map { order ->
                        val base = "#${order.id}: ${SupportOrderStatus.describe(order.status)}"
                        if (!order.courier) base else {
                            try {
                                val response = RetrofitClient.courierApiService.externalOrder(order.id)
                                if (response.code() == 401 || response.code() == 403) {
                                    messages.clear()
                                    throw SecurityException("Session unavailable")
                                }
                                val delivery = response.body()?.data
                                if (response.isSuccessful && response.body()?.success == true && delivery != null) {
                                    "#${order.id}: " + (if (delivery.isDemo) "DEMO · " else "") + SupportOrderStatus.delivery(delivery.status)
                                } else "$base Dış teslimat ayrıntısı doğrulanamadı."
                            } catch (cancelled: CancellationException) { throw cancelled
                            } catch (failure: Exception) {
                                if (failure is SecurityException) throw failure
                                "$base Dış teslimat ayrıntısı alınamadı; tekrar kontrol et."
                            }
                        }
                    }
                    val summary = if (latest.isEmpty()) "Bu hesap için kayıtlı sipariş bulunamadı." else
                        "Son siparişlerinizin kayıtlı durumu:\n" + lines.joinToString("\n")
                    val answer = SupportAnswer(summary, SupportTarget.ORDERS, "Siparişlerimi aç")
                    messages.add(HelpMessage(false, summary, answer, tracking = true, checkedAt = supportCheckTime()))
                } catch (cancelled: CancellationException) { throw cancelled
                } catch (_: Exception) {
                    messages.add(HelpMessage(false, "Sipariş bilgisi alınamadı. Bağlantını ve oturumunu kontrol edip tekrar dene; sipariş durumunu tahmin etmiyorum.", SupportAnswer("", SupportTarget.ORDERS, "Siparişlerimi aç"), tracking = true))
                } finally { busy = false }
                while (messages.size > 12) messages.removeAt(0)
            }
        } else {
            val answer = SupportGuide.answer(value, producer)
            messages.add(HelpMessage(false, answer.text, answer))
            while (messages.size > 12) messages.removeAt(0)
        }
    }
    LaunchedEffect(messages.size, messages.lastOrNull()) {
        if (messages.isNotEmpty()) scroll.animateScrollToItem(messages.size)
    }
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TextButton(onClick = onBack) { Text("← Geri dön") }
        Text("Destek Merkezi", style = MaterialTheme.typography.headlineMedium)
        Text(if (producer) "Üretici destek robotu" else "Müşteri destek robotu", style = MaterialTheme.typography.bodySmall)
        Text("Destek iletişim bilgisi henüz eklenmedi.", style = MaterialTheme.typography.bodySmall)
        val questions = if (producer) listOf("Siparişlerim ne durumda?", "Ödemem gelmedi", "Yemeğim görünmüyor") else listOf("Yemeğim nerede?", "Ödeme sorunum var", "Adresimi değiştirmek istiyorum")
        LazyColumn(state = scroll, modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Hazır sorular", style = MaterialTheme.typography.labelLarge)
                    questions.forEach { question ->
                        AppOutlinedButton(onClick = { send(question) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(question) }
                    }
                }
            }
            if (messages.isEmpty()) item { Text("Merhaba! Yaşadığın sorunu kısaca yaz; ilgili ekrana yönlendireyim. Şifre, kart bilgisi veya doğrulama kodu paylaşma.") }
            items(messages.toList()) { message ->
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (message.user) "Siz" else "Yardım rehberi", style = MaterialTheme.typography.labelLarge)
                        message.checkedAt?.let { time ->
                            Text("Kontrol zamanı: $time (Türkiye saati)", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(message.text)
                        if (message.tracking && message === messages.lastOrNull { it.tracking }) {
                            AppOutlinedButton(
                                onClick = { send(if (producer) "Siparişlerim ne durumda?" else "Yemeğim nerede?") },
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (busy) "Kontrol ediliyor…" else "Sipariş durumunu yenile") }
                        }
                        message.answer?.let { answer ->
                            answer.target?.let { target ->
                                AppOutlinedButton(onClick = { onNavigate(target) }) { Text(answer.action.orEmpty()) }
                            }
                        }
                    }
                }
            }
        }
        AppOutlinedTextField(value = input, onValueChange = { input = it.take(500) }, label = { Text("Nasıl yardımcı olabilirim?") }, modifier = Modifier.fillMaxWidth(), minLines = 1, maxLines = 3)
        AppButton(onClick = { send(input) }, enabled = !busy && input.trim().length >= 2, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Kontrol ediliyor…" else "Gönder") }
    }
}
