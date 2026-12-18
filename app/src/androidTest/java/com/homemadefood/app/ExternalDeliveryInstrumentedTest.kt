package com.homemadefood.app

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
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
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class ExternalDeliveryInstrumentedTest {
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
        compose.setContent { com.homemadefood.app.ui.theme.HomemadeFoodTheme {
            when (page.value) {
                "admin" -> ExternalDeliveryScreen(onBack = {})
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
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        val root = roots.filter { it.boundsInRoot.width > 1 && it.boundsInRoot.height > 1 }.maxByOrNull { it.boundsInRoot.width * it.boundsInRoot.height }
        if (root != null) {
            val bitmap = compose.onNode(SemanticsMatcher("active root") { it.id == root.id }, useUnmergedTree = true).captureToImage().asAndroidBitmap()
            File(context.getExternalFilesDir(null), "pixel7-$stage.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun a_demoDeliveryAcrossAdminProducerCustomer() {
        orderId = fixture.getInt("orderId")
        signIn("admin", "admin")
        waitText("Dış teslimat yönetimi")
        click("#$orderId · Demo teslimatı başlat")
        waitText("Demo: Kurye atandı"); click("Demo: Kurye atandı")
        waitText("Demo: Kurye üreticide"); click("Demo: Kurye üreticide")
        waitText("Demo: Kuryeye teslim edildi · Kurye yolda"); click("Demo: Kuryeye teslim edildi · Kurye yolda")
        signIn("producer", "producer")
        waitText("Kuryeye teslim edildi · Kurye yolda")
        waitText("DEMO · Gerçek kurye çağrılmadı.")
        compose.onNodeWithText("Teslim kodu oluştur").assertDoesNotExist()
        screenshot("external-producer")
        signIn("customer", "customer")
        waitText("Kuryeye teslim edildi · Kurye yolda")
        screenshot("external-customer")
        signIn("admin", "admin")
        waitText("Demo: Kurye teslimat noktasında"); click("Demo: Kurye teslimat noktasında")
        waitText("Demo: Teslim edildi"); click("Demo: Teslim edildi")
        signIn("customer", "customer"); waitText("Teslim edildi")
        screenshot("external-delivered")
    }
    @Test fun b_adminNavigationUsesExternalDelivery() {
        signIn("admin", "")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            waitText("Admin Paneli"); screenshot("theme-admin"); click("Teslimat Yönetimi")
            waitText("Dış teslimat yönetimi")
            compose.onNodeWithText("Onayla").assertDoesNotExist()
            screenshot("external-navigation")
        }
    }
    @Test fun c_customerHasNoInternalCourierMenu() {
        signIn("customer", "")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            waitText("Hesabım"); screenshot("theme-home"); click("Hesabım"); waitText("Profilim")
            compose.onNodeWithText("Kurye Görevlerim").assertDoesNotExist()
            screenshot("external-no-fleet")
        }
    }
    @Test fun d_producerSelfDeliveryFromNativeNavigation() {
        val id = fixture.getInt("incidentOrderId")
        signIn("producer", "")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            waitText("Hesabım"); click("Hesabım")
            waitText("Üretici Moduna Geç"); click("Üretici Moduna Geç")
            waitText("Üretici Paneli"); screenshot("theme-producer"); click("Siparişleri Gör")
            waitText("Gelen Siparişler")
            compose.waitUntil(20_000) { compose.onAllNodes(hasScrollToIndexAction(), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            compose.onNode(hasScrollToIndexAction(), useUnmergedTree = true).performScrollToNode(hasTestTag("producer-order-$id"))
            click("Teslimata Çıkar", "producer-order-$id")
            click("Teslim Edildi", "producer-order-$id")
            compose.waitUntil(20_000) {
                compose.onAllNodes(hasText("Sipariş süreci tamamlandı.") and hasAnyAncestor(hasTestTag("producer-order-$id")), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
            }
            screenshot("producer-self-delivered")
        }
    }
    @Test fun e_customerReviewDraftSurvivesRefreshAndSubmits() {
        val id = fixture.getInt("incidentOrderId")
        signIn("customer", "")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            waitText("Siparişler"); click("Siparişler")
            compose.waitUntil(20_000) { compose.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().isNotEmpty() }
            compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("customer-order-$id"))
            compose.onNodeWithTag("customer-order-$id").performClick()
            waitText("Sipariş Detayı")
            compose.onNodeWithText("Teslimat takibi").assertDoesNotExist()
            click("Değerlendir / Yorum Yap")
            val comment = compose.onNodeWithTag("review-comment")
            comment.performScrollTo(); comment.performTextInput("Pixel7 yorum taslağı korunuyor"); draftStartedAt = System.currentTimeMillis()
            compose.waitUntil(18_000) {
                // Keep the draft open beyond the 15-second order refresh interval.
                System.currentTimeMillis() - draftStartedAt >= 16_000
            }
            comment.assertTextContains("Pixel7 yorum taslağı korunuyor")
            compose.onNodeWithContentDescription("5 yıldız").performScrollTo().performClick()
            click("Değerlendirmeyi Gönder")
            compose.waitUntil(20_000) { compose.onAllNodesWithTag("review-comment").fetchSemanticsNodes().isEmpty() }
            waitText("Pixel7 yorum taslağı korunuyor")
            compose.onNodeWithTag("review-comment").assertDoesNotExist()
            screenshot("customer-review-saved")
        }
    }
    private var draftStartedAt = 0L
    @Test fun f_signInUsesSharedBrandTheme() {
        runBlocking { SessionManager(context).clearSession() }
        ActivityScenario.launch(MainActivity::class.java).use {
            waitText("Giriş Yap")
            screenshot("theme-login")
        }
    }
    @Test fun j_customerAccountPagesLoad() {
        signIn("customer", "")
        ActivityScenario.launch(MainActivity::class.java).use {
            waitText("Hesabım"); click("Hesabım"); click("Profilim")
            waitText("Profili Düzenle"); screenshot("customer-profile")
            click("←  Hesabıma Dön"); click("Adreslerim")
            waitText("Kayıtlı Adresler"); screenshot("customer-addresses")
            click("←  Hesabıma Dön"); click("Favorilerim")
            waitText("Favorilerim"); screenshot("customer-favorites")
        }
    }
    @Test fun k_producerFoodManagementLoads() {
        signIn("producer", "")
        ActivityScenario.launch(MainActivity::class.java).use {
            waitText("Hesabım"); click("Hesabım"); click("Üretici Moduna Geç")
            waitText("Üretici Paneli"); click("Yemeklerimi Yönet")
            waitText("Pixel7 Test Çorbası"); screenshot("producer-foods")
            click("← Üretici Paneline Dön"); waitText("Üretici Paneli")
            click("Profili Görüntüle"); waitText("Pixel7 Test Mutfağı")
            screenshot("producer-profile")
        }
    }
    @Test fun i_assistantGuidesFoodAndAddressSelection() {
        signIn("customer", "")
        ActivityScenario.launch(MainActivity::class.java).use {
            waitText("Hesabım")
            compose.onNodeWithContentDescription("Yapay Zeka Asistanı").performClick()
            waitText("Yapay Zeka Asistanı")
            compose.onNode(hasText("Aradığınız yemek") and hasSetTextAction()).performTextReplacement("Test")
            compose.onNode(hasText("Miktar") and hasSetTextAction()).performTextReplacement("2")
            click("Devam et · Teslimat adresi")
            waitText("Siz: 2 adet Test")
            screenshot("assistant-address-step")
            click("İsteğimi düzenle")
            waitText("Aradığınız yemek")
        }
    }
    @Test fun h_adminManagementScreensLoadFromNativeNavigation() {
        signIn("admin", "")
        ActivityScenario.launch(MainActivity::class.java).use {
            waitText("Admin Paneli")
            click("Başvuruları Gör"); waitText("Üretici Başvuruları")
            screenshot("admin-applications")
            click("← Admin Paneline Dön"); waitText("Admin Paneli")
            click("Kullanıcıları Gör"); waitText("Kullanıcı Yönetimi")
            screenshot("admin-users")
            click("← Admin Paneline Dön"); waitText("Admin Paneli")
            click("Siparişleri Gör"); waitText("Tüm Siparişler")
            screenshot("admin-orders")
        }
    }
    @Test fun g_cancelledTransportCanBeRequestedAgain() {
        val id = fixture.getInt("returnOrderId")
        signIn("admin", "admin")
        waitText("Dış teslimat yönetimi")
        click("#$id · Demo teslimatı başlat")
        waitText("Demo: Kurye atandı")
        compose.onNodeWithText("Sayfa 1").assertExists()
        compose.onNodeWithText("Önceki").assertIsNotEnabled()
        click("Demo: Teslimatı iptal et")
        waitText("Demo: Tekrar teslimat iste"); click("Demo: Tekrar teslimat iste")
        waitText("Demo: Kurye atandı")
        compose.onNodeWithText("Demo: Tekrar teslimat iste").assertDoesNotExist()
        screenshot("external-retry")
    }
    @After fun cleanup() {
        if (::fixture.isInitialized) runBlocking { SessionManager(context).clearSession() }
        store.clear()
    }
}
