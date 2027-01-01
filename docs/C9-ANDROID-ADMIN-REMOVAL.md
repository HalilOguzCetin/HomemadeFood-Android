# C9 — Android Admin kaldırma

- Android'deki Admin gezinme grafiği, ekranlar, ViewModel'ler ve yalnızca Admin'e ait API modelleri/istemcileri kaldırıldı. Backend ve Web Admin değişmedi.
- Admin rolü oturum açtığında yalnızca `account/management-notice` grafiğine yönlenir. Ekranda Web Yönetim Paneli bilgilendirmesi ve oturumu temizleyen **Çıkış yap** düğmesi bulunur. Admin rolü Customer veya Producer paneline yönlendirilmez.
- Customer ve Producer gezinme grafikleri, oturum yönetimi, sipariş modelleri ve API istemcileri korundu. Ortak `DeliveryTrackingCard`, `ExternalDeliveryStatus` ve `CourierApiService.externalOrder` korundu; demo teslimat takibi bu yolla çalışmaya devam eder.
- Eski Admin ekranlarını çağıran ve izole veriyle bile sipariş durumunu değiştiren iki cihaz testi kaldırıldı. Admin bilgilendirme metnini ve çıkış eylemini kontrol eden yeni cihaz testi eklendi. Üretici/müşteri rol yönlendirmesi JVM testinde kontrol edilir.
- Kontrol komutları: `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:lintDebug`.
- Bu checkpoint'te fiziksel cihaz ADB'de görünmedi. APK yükleme, ekranda çıkış ve Customer/Producer uçtan uca akışları fiziksel cihazda ayrıca kontrol edilmelidir. Test için gerçek sipariş durumu değiştirilmemelidir.
- GitHub feature dalı: `feature/c9-remove-android-admin`. `main` birleştirmesi ayrıca onay gerektirir. C10 kapsam dışıdır.
