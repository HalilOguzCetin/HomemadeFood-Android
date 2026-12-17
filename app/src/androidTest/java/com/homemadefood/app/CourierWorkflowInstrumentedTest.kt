package com.homemadefood.app

import android.graphics.Bitmap
import android.app.Instrumentation
import android.app.Activity
import android.content.Intent
import android.view.WindowManager
import android.util.Base64
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.homemadefood.app.data.local.SessionManager
import com.homemadefood.app.data.model.LoginRequest
import com.homemadefood.app.data.model.LoginResponse
import com.homemadefood.app.data.remote.RetrofitClient
import com.homemadefood.app.ui.courier.*
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.*
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.io.File

/** Real Compose screens -> Retrofit -> isolated .NET API -> disposable MySQL.
 * Credentials arrive only as instrumentation arguments from DeviceFixture.
 * No production account, database or shipping/payment service is used. */
@Ignore("Retired internal fleet architecture; use ExternalDeliveryInstrumentedTest")
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class CourierWorkflowInstrumentedTest {
    companion object { private val testSessions = mutableMapOf<String, LoginResponse>() }
    @get:Rule val compose = createComposeRule()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private lateinit var fixture: JSONObject
    private val page = mutableStateOf("")
    private val store = ViewModelStore()
    private lateinit var admin: AdminDeliveryViewModel
    private lateinit var courier: CourierViewModel
    private var orderId = 0

    @Before fun prepare() {
        val encoded = InstrumentationRegistry.getArguments().getString("fixture")
        Assume.assumeTrue("Requires an isolated DeviceFixture host and emulator-only execution", !encoded.isNullOrBlank())
        fixture = JSONObject(String(Base64.decode(encoded, Base64.NO_WRAP), Charsets.UTF_8))
        RetrofitClient.initialize(context)
        admin = AdminDeliveryViewModel(); courier = CourierViewModel()
        store.put("admin", admin); store.put("courier", courier)
        compose.setContent { MaterialTheme {
            when (page.value) {
                "admin" -> AdminDeliveryScreen(onBack = {}, vm = admin)
                "courier" -> CourierScreen(onBack = {}, vm = courier)
                "producer" -> DeliveryTrackingCard(orderId, pickup = true)
                "customer" -> DeliveryTrackingCard(orderId, pickup = false)
            }
        } }
        instrumentation.runOnMainSync {
            ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).forEach {
                it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    private fun signIn(role: String, screen: String) {
        compose.runOnIdle { page.value = "" }
        runBlocking {
            val key = fixture.getString("password") + ":" + role
            val login = testSessions[key] ?: run {
                val response = RetrofitClient.authApiService.login(LoginRequest(fixture.getString(role + "Email"), fixture.getString("password")))
                Assert.assertTrue("Fixture login failed for $role", response.isSuccessful)
                (response.body()?.data ?: error("Missing fixture login")).also { testSessions[key] = it }
            }
            SessionManager(context).saveSession(login)
        }
        compose.runOnIdle { page.value = screen }
        compose.waitForIdle()
    }
    private fun click(text: String, ancestor: String? = null) {
        val matcher = hasText(text) and hasClickAction() and if (ancestor == null) isEnabled() else hasAnyAncestor(hasTestTag(ancestor)) and isEnabled()
        compose.waitUntil(20_000) { runCatching { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) }
        val node = compose.onNode(matcher)
        runCatching { node.performScrollTo() }
        node.performClick()
    }
    private fun enter(label: String, value: String) {
        val tag = when(label) {
            "İşlem gerekçesi" -> "courier-review-${fixture.getInt("courierId")}"
            "Teslim edilememe / iade gerekçesi" -> "delivery-return-reason"
            else -> "delivery-code"
        }
        if (label == "İşlem gerekçesi") {
            runCatching { compose.onNodeWithText("Kuryeler", useUnmergedTree = true).performScrollTo() }
        }
        try {
            compose.waitUntil(20_000) { runCatching { compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) }
        } catch (failure: Throwable) {
            screenshot("failure-input")
            compose.onRoot(useUnmergedTree = true).printToLog("PIXEL7-TREE")
            throw failure
        }
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { node.performScrollTo() }
        node.performTextClearance(); node.performTextInput(value)
    }
    private fun waitText(text: String) {
        compose.waitUntil(20_000) { runCatching { compose.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) }
    }
    private fun select(label: String, value: String, ancestor: String? = null) {
        click("$label seçin", ancestor)
        val matcher = hasText(value) and hasAnyAncestor(isPopup())
        compose.waitUntil(20_000) { compose.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(matcher, useUnmergedTree = true).performClick()
    }
    private fun screenshot(stage: String) {
        compose.waitForIdle()
        instrumentation.uiAutomation.takeScreenshot()?.let { bitmap ->
            File(context.getExternalFilesDir(null), "pixel7-$stage.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
        }
    }
    private fun ownerCode(role: String, expectedStatus: String): String {
        signIn(role, role)
        click("Teslimat durumunu kontrol et"); waitText(expectedStatus)
        click("Teslim kodu oluştur")
        compose.waitUntil(20_000) { compose.onAllNodesWithText("Teslim kodu:", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        val text = compose.onNodeWithText("Teslim kodu:", substring = true, useUnmergedTree = true)
            .fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text }
        return Regex("[0-9]{6}").find(text)?.value ?: error("No delivery code rendered")
    }

    private fun workflow(returning: Boolean) {
        orderId = fixture.getInt(if (returning) "returnOrderId" else "orderId")
        signIn("admin", "admin")
        compose.waitUntil(20_000) { !admin.state.value.busy && admin.state.value.couriers.isNotEmpty() }
        if (admin.state.value.couriers.single().approvalStatus == "Pending") {
            enter("İşlem gerekçesi", "Pixel 7 uçtan uca test onayı")
            click("Onayla")
            compose.waitUntil(20_000) { !admin.state.value.busy && admin.state.value.couriers.single().approvalStatus == "Approved" }
        }
        select("Sipariş", "#$orderId · Pixel7 Test Mutfağı · Pixel7 Müşteri")
        select("Teslimat sağlayıcısı", "Pixel7 Pilot Sağlayıcı")
        select("Hizmet bölgesi", "İstanbul · Pixel7 İstanbul Test Bölgesi")
        click("Teslimat oluştur")
        compose.waitUntil(20_000) { !admin.state.value.busy && admin.state.value.deliveries.any { it.orderId == orderId } }
        Assert.assertNull("Admin create error", admin.state.value.error)
        screenshot(if (returning) "return-created" else "admin-created")

        signIn("courier", "courier")
        compose.waitUntil(20_000) { !courier.state.value.busy && courier.state.value.availability != null }
        click("Müsaitim")
        compose.waitUntil(20_000) { !courier.state.value.busy && courier.state.value.availability?.isAvailable == true }
        screenshot("courier-online")

        signIn("admin", "admin")
        compose.waitUntil(20_000) { !admin.state.value.busy && admin.state.value.deliveries.any { it.orderId == orderId } }
        select("Kurye", "Pixel7 Kurye · PIXEL7", "dispatch-order-$orderId")
        click("Görev teklifi gönder", "dispatch-order-$orderId")
        compose.waitUntil(20_000) { !admin.state.value.busy && admin.state.value.deliveries.any { it.orderId == orderId && it.status == "Offered" } }
        signIn("courier", "courier")
        waitText("Kabul et"); click("Kabul et")
        waitText("Üreticiye ulaştım"); click("Üreticiye ulaştım")
        waitText("Siparişi teslim aldım")
        screenshot("courier-at-pickup")
        if (!returning) {
            val route = java.util.concurrent.atomic.AtomicReference<String?>(null)
            val monitor = object : Instrumentation.ActivityMonitor() {
                override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult? {
                    if (intent.action == Intent.ACTION_VIEW && intent.data?.scheme in listOf("geo", "https")) {
                        route.set(intent.data.toString())
                        return Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null)
                    }
                    return null
                }
            }
            instrumentation.addMonitor(monitor)
            try {
                click("Üreticiye yol tarifi")
                compose.waitUntil(10_000) { route.get() != null }
                Assert.assertTrue("Pickup navigation must use the assigned snapshot coordinates", route.get()!!.contains("41.02,29.04"))
            } finally { instrumentation.removeMonitor(monitor) }
        }
        val pickup = ownerCode("producer", "Kurye üreticide")
        signIn("courier", "courier"); waitText("Siparişi teslim aldım")
        if (!returning) {
            enter("Üreticinin teslim kodu", if (pickup == "000000") "000001" else "000000")
            click("Siparişi teslim aldım")
            waitText("Teslim kodu hatalı. Görevi yenileyerek tekrar deneyin.")
            screenshot("wrong-code-rejected")
        }
        enter("Üreticinin teslim kodu", pickup); click("Siparişi teslim aldım")
        waitText("Müşteriye ulaştım"); click("Müşteriye ulaştım")
        waitText("Teslimatı tamamla")
        if (returning) {
            enter("Teslim edilememe / iade gerekçesi", "Test müşterisine ulaşılamadı")
            click("Üreticiye iadeyi başlat")
            waitText("Üreticiye iadeyi tamamla")
            screenshot("return-started")
            val code = ownerCode("producer", "Üreticiye iade ediliyor")
            signIn("courier", "courier"); waitText("Üreticiye iadeyi tamamla")
            enter("Üreticinin teslim kodu", code); click("Üreticiye iadeyi tamamla")
            compose.waitUntil(20_000) { !courier.state.value.busy && courier.state.value.details.isEmpty() }
            waitText("Teslimat #${courier.state.value.tasks.first().deliveryId} · Üreticiye iade edildi")
            screenshot("return-completed")
        } else {
            val code = ownerCode("customer", "Kurye teslimat noktasında")
            signIn("courier", "courier"); waitText("Teslimatı tamamla")
            enter("Müşterinin teslim kodu", code); click("Teslimatı tamamla")
            compose.waitUntil(20_000) { !courier.state.value.busy && courier.state.value.details.isEmpty() }
            Assert.assertEquals("Completed", courier.state.value.tasks.first().status)
            Assert.assertFalse(courier.state.value.availability!!.hasActiveAssignment)
            screenshot("delivered")
        }
        signIn("customer", "customer")
        click("Teslimat durumunu kontrol et")
        waitText(if (returning) "Üreticiye iade edildi" else "Teslim edildi")
        compose.onNodeWithText("Teslim kodu oluştur").assertDoesNotExist()
        screenshot(if (returning) "customer-returned" else "customer-delivered")
    }

    @Test fun a_deliveryAcrossAllFourRoles() = workflow(returning = false)
    @Test fun b_failedDeliveryReturnsWithProducerCode() = workflow(returning = true)
    @Test fun c_customerCannotUseCourierScreen() {
        signIn("customer", "courier")
        waitText("Aktif ve onaylı kurye profili gereklidir.")
        compose.onNodeWithText("Müsaitim").assertDoesNotExist()
        screenshot("non-courier-blocked")
    }
    @Test fun d_adminNavigationOpensDeliveryManagement() {
        signIn("admin", "")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            waitText("Admin Paneli")
            click("Teslimat Yönetimi")
            waitText("Kurye ve teslimat yönetimi")
            screenshot("admin-navigation")
            click("Yönetici paneline dön")
            waitText("Admin Paneli")
        }
    }
    @Test fun e_customerAccountOpensCourierTasks() {
        signIn("courier", "")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            waitText("Hesabım")
            click("Hesabım")
            waitText("Kurye Görevlerim")
            click("Kurye Görevlerim")
            waitText("Kurye görevlerim")
            screenshot("courier-navigation")
        }
    }
    @Test fun f_regularCustomerAccountHidesCourierTasks() {
        signIn("customer", "")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            waitText("Hesabım"); click("Hesabım")
            waitText("Profilim")
            compose.onNodeWithText("Kurye Görevlerim").assertDoesNotExist()
            screenshot("customer-account")
        }
    }
    @After fun cleanup() {
        if (::fixture.isInitialized) runBlocking { SessionManager(context).clearSession() }
        store.clear()
    }
}
