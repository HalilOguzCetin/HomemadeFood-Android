package com.homemadefood.app.ui.support

import java.util.Locale

enum class SupportTarget { ORDERS, ADDRESSES, PROFILE, CART, RECOMMENDATION }
data class SupportAnswer(val text: String, val target: SupportTarget?, val action: String? = null)
object SupportGuide {
    fun answer(message: String, producer: Boolean = false): SupportAnswer {
        val q = message.lowercase(Locale.forLanguageTag("tr-TR"))
        return when {
            listOf("şifre", "sifre", "giriş", "giris", "hesap", "telefon", "e-posta").any(q::contains) ->
                SupportAnswer("Hesap ve iletişim bilgilerini Profilim ekranından kontrol edebilirsin. Şifreni unuttuysan giriş ekranındaki Şifremi Unuttum adımını kullan. Şifreni veya doğrulama kodunu buraya yazma.", SupportTarget.PROFILE, "Profilime git")
            listOf("adres", "harita", "konum").any(q::contains) ->
                SupportAnswer("Adreslerim ekranında teslimat noktanı ve il/ilçe bilgilerini kontrol et. Harita açılmıyorsa internet ve uygulamanın konum iznini kontrol edebilirsin.", SupportTarget.ADDRESSES, "Adreslerimi aç")
            listOf("iptal", "iade", "sipariş", "siparis", "kurye", "teslim", "gecik").any(q::contains) ->
                SupportAnswer("İlgili siparişi Siparişlerim ekranından açıp güncel durumunu kontrol et. İptal seçeneği yalnız uygun siparişlerde görünür. Buradan iptal veya para iadesi yapmadım; iade ve insan destek bağlantısı henüz etkin değil.", SupportTarget.ORDERS, "Siparişlerimi aç")
            producer && listOf("ödeme", "odeme", "para", "hakediş", "kazanç").any(q::contains) ->
                SupportAnswer("Üretici hakediş ve banka aktarımı henüz bağlı değil; ödeme yapıldığını veya ne zaman geleceğini doğrulayamıyorum. Destek iletişim bilgisi henüz eklenmedi. Sipariş tutarlarını sipariş ekranından inceleyebilirsin.", SupportTarget.ORDERS, "Siparişlerimi aç")
            listOf("ödeme", "odeme", "kart", "nakit", "sepet", "ücret").any(q::contains) ->
                SupportAnswer("Şu anda kapıda nakit ödeme kullanılabilir. Online ödeme henüz bağlı değil. Sepette ürün, miktar ve tutarı kontrol edebilirsin; burada ödeme veya sipariş oluşturmadım.", SupportTarget.CART, "Sepetimi aç")
            producer && listOf("yemek", "ürün", "menu", "menü").any(q::contains) ->
                SupportAnswer("Yemeklerimi Yönet ekranında ürünün satış durumunu ve bilgilerini kontrol edebilirsin. Bu rehber ürününü veya kapasiteni değiştirmez.", SupportTarget.RECOMMENDATION, "Yemeklerime git")
            listOf("yemek", "öner", "oner", "menü", "menu").any(q::contains) ->
                SupportAnswer("Yemek öneri asistanında yemek adını, miktarı ve teslimat adresini seçerek seçenekleri karşılaştırabilirsin.", SupportTarget.RECOMMENDATION, "Yemek önerisi al")
            else -> SupportAnswer("Hangi konuda yardıma ihtiyacın var: sipariş/teslimat, adres/harita, ödeme/sepet veya hesap? Bu ekran şu an uygulama içi rehberdir; destek iletişim bilgisi henüz eklenmedi; bu ekran otomatik yardım rehberidir.", null)
        }
    }
}

object SupportOrderStatus {
    fun delivery(status: String): String = when (status) {
        "AwaitingAssignment" -> "Teslimat talebi açıldı; kurye atanması bekleniyor."
        "Assigned" -> "Kurye atandı; henüz yemek teslim alınmadı."
        "AtPickup" -> "Kurye üreticide; henüz yemek teslim alınmadı."
        "PickedUp" -> "Yemek kuryeye teslim edildi, kurye yolda."
        "AtDropoff" -> "Kurye teslimat noktasında."
        "Delivered" -> "Teslimat tamamlandı olarak kayıtlı."
        "Cancelled" -> "Taşıma iptal edildi; yemek siparişinin ayrıntılarını kontrol et."
        "Returning" -> "Sipariş üreticiye geri götürülüyor."
        "Returned" -> "Sipariş üreticiye geri döndü olarak kayıtlı."
        else -> "Teslimat durumu tanınamadı; sipariş detayını kontrol et."
    }

    fun describe(status: String): String = when (status) {
        "Pending" -> "İşletmenin onayı bekleniyor."
        "Accepted" -> "İşletme kabul etti; hazırlamaya başlanması bekleniyor."
        "Preparing" -> "Yemeğiniz hazırlanıyor."
        "Ready" -> "Yemek hazır; teslimata çıkması bekleniyor."
        "OutForDelivery" -> "Siparişiniz teslimata çıktı, yolda."
        "Delivered" -> "Sipariş teslim edildi olarak kayıtlı."
        "Rejected" -> "Sipariş işletme tarafından reddedildi."
        "Cancelled" -> "Sipariş iptal edildi olarak kayıtlı."
        else -> "Durum tanınamadı; sipariş detayını kontrol edin."
    }
    fun isTrackingQuestion(message: String): Boolean {
        val q = message.lowercase(Locale.forLanguageTag("tr-TR"))
        return listOf("nerede", "nerde", "ne durumda", "hazırlan", "kuryede", "yolda").any(q::contains) &&
            listOf("yeme", "sipariş", "siparis", "kurye").any(q::contains)
    }
}
